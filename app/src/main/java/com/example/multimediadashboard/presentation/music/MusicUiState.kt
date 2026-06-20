package com.pkg.multimediadashboard.presentation.music

import com.pkg.multimediadashboard.data.model.Song

/**
 * MVI – State.
 *
 * A single immutable snapshot of everything the Music screen needs to render.
 * The ViewModel emits a new copy via [kotlinx.coroutines.flow.StateFlow]
 * whenever something changes.
 */
enum class RepeatMode { OFF, ONE, ALL }

data class MusicUiState(
    val songs: List<Song>          = emptyList(),
    val currentSongIndex: Int      = 0,
    val isPlaying: Boolean         = false,
    val currentPositionMs: Long    = 0L,
    val isShuffleOn: Boolean       = false,
    val repeatMode: RepeatMode     = RepeatMode.OFF,
    val isLoading: Boolean         = false
) {
    /** Convenience – never null after songs are loaded. */
    val currentSong: Song? get() = songs.getOrNull(currentSongIndex)
}
