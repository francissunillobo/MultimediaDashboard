package com.pkg.multimediadashboard.presentation.music

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pkg.multimediadashboard.data.repository.MusicRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVI ViewModel for the Music screen.
 *
 * Contract:
 *  - UI sends [MusicIntent] via [processIntent].
 *  - ViewModel reduces the intent into a new [MusicUiState] (emitted through [state]).
 *  - One-shot side effects are sent through the [effects] Channel so the UI
 *    can react (show notification, toast, etc.) without those events re-firing
 *    on recomposition or configuration change.
 */
class MusicViewModel(
    private val repository: MusicRepository = MusicRepository()
) : ViewModel() {

    // ── State ─────────────────────────────────────────────────────────────────
    private val _state = MutableStateFlow(MusicUiState())
    val state: StateFlow<MusicUiState> = _state.asStateFlow()

    // ── Effects (one-shot) ────────────────────────────────────────────────────
    // Channel.BUFFERED keeps effects if the UI isn't collecting yet
    private val _effects = Channel<MusicEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    // Tracks the active playback simulation coroutine
    private var playbackJob: Job? = null

    init {
        val songs = repository.getSongs()
        _state.update { it.copy(songs = songs) }
    }

    // ── Intent processor (the MVI "reducer") ─────────────────────────────────

    fun processIntent(intent: MusicIntent) {
        when (intent) {
            is MusicIntent.PlayPause     -> togglePlayPause()
            is MusicIntent.NextSong      -> advance(forward = true)
            is MusicIntent.PreviousSong  -> advance(forward = false)
            is MusicIntent.ToggleShuffle -> _state.update { it.copy(isShuffleOn = !it.isShuffleOn) }
            is MusicIntent.ToggleRepeat  -> cycleRepeatMode()
            is MusicIntent.SelectSong    -> selectSong(intent.songId)
            is MusicIntent.SeekTo        -> _state.update { it.copy(currentPositionMs = intent.positionMs) }
        }
    }

    // ── Private reducers ──────────────────────────────────────────────────────

    private fun togglePlayPause() {
        val nowPlaying = !_state.value.isPlaying
        _state.update { it.copy(isPlaying = nowPlaying) }

        if (nowPlaying) {
            startPlaybackSimulation()
            _state.value.currentSong?.let { song ->
                sendEffect(MusicEffect.ShowNotification(song))
            }
        } else {
            playbackJob?.cancel()
            sendEffect(MusicEffect.DismissNotification)
        }
    }

    /**
     * Simulates playback by incrementing [MusicUiState.currentPositionMs] every second.
     * When the track ends it auto-advances according to [RepeatMode].
     */
    private fun startPlaybackSimulation() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (true) {
                delay(1_000)
                val s = _state.value
                if (!s.isPlaying) break

                val newPos = s.currentPositionMs + 1_000L
                val duration = s.currentSong?.durationMs ?: Long.MAX_VALUE

                if (newPos >= duration) {
                    handleTrackEnd()
                } else {
                    _state.update { it.copy(currentPositionMs = newPos) }
                }
            }
        }
    }

    private fun handleTrackEnd() {
        val s = _state.value
        when (s.repeatMode) {
            RepeatMode.ONE -> {
                _state.update { it.copy(currentPositionMs = 0L) }
            }
            RepeatMode.OFF -> {
                val nextIndex = s.currentSongIndex + 1
                if (nextIndex < s.songs.size) {
                    _state.update { it.copy(currentSongIndex = nextIndex, currentPositionMs = 0L) }
                    notifyNewSong()
                } else {
                    // Reached end of playlist
                    _state.update { it.copy(isPlaying = false, currentPositionMs = 0L) }
                    playbackJob?.cancel()
                    sendEffect(MusicEffect.DismissNotification)
                }
            }
            RepeatMode.ALL -> {
                val nextIndex = (s.currentSongIndex + 1) % s.songs.size
                _state.update { it.copy(currentSongIndex = nextIndex, currentPositionMs = 0L) }
                notifyNewSong()
            }
        }
    }

    private fun advance(forward: Boolean) {
        val s = _state.value
        val size = s.songs.size
        if (size == 0) return

        val nextIndex = if (s.isShuffleOn) {
            (0 until size).random()
        } else {
            val delta = if (forward) 1 else -1
            (s.currentSongIndex + delta + size) % size
        }
        _state.update { it.copy(currentSongIndex = nextIndex, currentPositionMs = 0L) }
        if (s.isPlaying) notifyNewSong()
    }

    private fun selectSong(songId: Int) {
        val index = _state.value.songs.indexOfFirst { it.id == songId }
        if (index == -1) return
        _state.update { it.copy(currentSongIndex = index, currentPositionMs = 0L, isPlaying = true) }
        startPlaybackSimulation()
        notifyNewSong()
    }

    private fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _state.update { it.copy(repeatMode = next) }
        sendEffect(MusicEffect.ShowToast("Repeat: $next"))
    }

    private fun notifyNewSong() {
        _state.value.currentSong?.let { song ->
            sendEffect(MusicEffect.ShowNotification(song))
        }
    }

    private fun sendEffect(effect: MusicEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
    }
}
