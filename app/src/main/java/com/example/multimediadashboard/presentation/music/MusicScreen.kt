package com.pkg.multimediadashboard.presentation.music

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pkg.multimediadashboard.data.model.Song
import com.pkg.multimediadashboard.data.model.formattedDuration
import com.pkg.multimediadashboard.notifications.CarNotificationManager
import com.pkg.multimediadashboard.ui.theme.CarBackground
import com.pkg.multimediadashboard.ui.theme.CarCyan
import com.pkg.multimediadashboard.ui.theme.CarMuted
import com.pkg.multimediadashboard.ui.theme.CarOnBackground
import com.pkg.multimediadashboard.ui.theme.CarPurple
import com.pkg.multimediadashboard.ui.theme.CarSurface
import com.pkg.multimediadashboard.ui.theme.CarSurfaceVariant

// ── Screen ────────────────────────────────────────────────────────────────────

/**
 * Music Screen – MVI pattern.
 *
 * Compose features demonstrated:
 *  - LaunchedEffect to collect one-shot [MusicEffect] from a Channel
 *  - AnimatedVisibility / animateColorAsState for dynamic UI feedback
 *  - LazyColumn with itemsIndexed for the playlist
 *  - Slider for seek bar
 *  - @Stable data → skippable composables (no unnecessary recomposition)
 */
@Composable
fun MusicScreen(
    paddingValues: PaddingValues,
    vm: MusicViewModel = viewModel()
) {
    val state   by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val notifMgr = remember(context) { CarNotificationManager(context) }

    // ── Effect handler: one-shot side effects from ViewModel ─────────────────
    // LaunchedEffect with Unit key lives as long as the composable is in the tree.
    LaunchedEffect(Unit) {
        vm.effects.collect { effect ->
            when (effect) {
                is MusicEffect.ShowNotification  -> notifMgr.showMusicNotification(effect.song)
                is MusicEffect.DismissNotification -> notifMgr.dismissMusicNotification()
                is MusicEffect.ShowToast         ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(paddingValues)
    ) {
        // ── Now-Playing panel ─────────────────────────────────────────────
        NowPlayingPanel(
            state   = state,
            onIntent = vm::processIntent,
            modifier = Modifier.weight(0.55f)
        )

        // ── Playlist ──────────────────────────────────────────────────────
        Text(
            "PLAYLIST",
            color      = CarMuted,
            fontSize   = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier   = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        LazyColumn(
            modifier      = Modifier.weight(0.45f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // itemsIndexed gives us both index and item – useful for highlighting
            itemsIndexed(
                items = state.songs,
                key   = { _, song -> song.id }   // stable keys avoid item re-composition
            ) { index, song ->
                PlaylistItem(
                    song        = song,
                    isActive    = index == state.currentSongIndex,
                    isPlaying   = state.isPlaying && index == state.currentSongIndex,
                    onClick     = { vm.processIntent(MusicIntent.SelectSong(song.id)) }
                )
            }
        }
    }
}

// ── Now-Playing Panel ─────────────────────────────────────────────────────────

@Composable
private fun NowPlayingPanel(
    state: MusicUiState,
    onIntent: (MusicIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val song = state.currentSong

    Column(
        modifier            = modifier
            .fillMaxWidth()
            .background(CarSurface)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Album art placeholder (animated color based on track)
        val albumColor by animateColorAsState(
            targetValue   = Color(song?.albumColorHex ?: 0xFF00D4FF),
            animationSpec = tween(600),
            label         = "albumColor"
        )

        Box(
            modifier            = Modifier
                .size(130.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(albumColor),
            contentAlignment    = Alignment.Center
        ) {
            // Show play indicator icon only while playing
            if (state.isPlaying) {
                Icon(
                    imageVector        = Icons.Default.PlayArrow,
                    contentDescription = "Playing",
                    tint               = Color.White.copy(alpha = 0.7f),
                    modifier           = Modifier.size(48.dp)
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Song info
        Text(
            text       = song?.title ?: "No track",
            color      = CarOnBackground,
            fontSize   = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines   = 1,
            overflow   = TextOverflow.Ellipsis
        )
        Text(
            text     = song?.artist ?: "",
            color    = CarMuted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(12.dp))

        // Seek bar
        val progress by animateFloatAsState(
            targetValue   = if ((song?.durationMs ?: 0L) > 0L)
                state.currentPositionMs.toFloat() / song!!.durationMs.toFloat()
            else 0f,
            animationSpec = tween(900),
            label         = "seekProgress"
        )

        Slider(
            value         = progress,
            onValueChange = { fraction ->
                val seekMs = ((song?.durationMs ?: 0L) * fraction).toLong()
                onIntent(MusicIntent.SeekTo(seekMs))
            },
            colors        = SliderDefaults.colors(
                thumbColor       = CarCyan,
                activeTrackColor = CarCyan,
                inactiveTrackColor = CarMuted.copy(alpha = 0.3f)
            )
        )

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatMs(state.currentPositionMs), color = CarMuted, fontSize = 11.sp)
            Text(song?.formattedDuration() ?: "0:00",  color = CarMuted, fontSize = 11.sp)
        }

        Spacer(Modifier.height(8.dp))

        // Playback controls
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            // Shuffle
            IconButton(onClick = { onIntent(MusicIntent.ToggleShuffle) }) {
                Icon(
                    Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint               = if (state.isShuffleOn) CarCyan else CarMuted
                )
            }

            // Previous
            IconButton(onClick = { onIntent(MusicIntent.PreviousSong) }) {
                Icon(Icons.Default.SkipPrevious, "Previous", tint = CarOnBackground,
                    modifier = Modifier.size(32.dp))
            }

            // Play / Pause – large button
            Box(
                modifier         = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(CarCyan)
                    .clickable { onIntent(MusicIntent.PlayPause) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                    tint               = CarBackground,
                    modifier           = Modifier.size(36.dp)
                )
            }

            // Next
            IconButton(onClick = { onIntent(MusicIntent.NextSong) }) {
                Icon(Icons.Default.SkipNext, "Next", tint = CarOnBackground,
                    modifier = Modifier.size(32.dp))
            }

            // Repeat
            IconButton(onClick = { onIntent(MusicIntent.ToggleRepeat) }) {
                Icon(
                    imageVector        = when (state.repeatMode) {
                        RepeatMode.ONE -> Icons.Default.RepeatOne
                        else           -> Icons.Default.Repeat
                    },
                    contentDescription = "Repeat",
                    tint               = if (state.repeatMode != RepeatMode.OFF) CarCyan else CarMuted
                )
            }
        }
    }
}

// ── Playlist Item ─────────────────────────────────────────────────────────────

@Composable
private fun PlaylistItem(
    song: Song,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue   = if (isActive) CarSurfaceVariant else CarSurface,
        animationSpec = tween(300),
        label         = "playlistItemBg"
    )

    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Color dot (album art placeholder)
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(song.albumColorHex))
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                song.title,
                color      = if (isActive) CarCyan else CarOnBackground,
                fontSize   = 13.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis
            )
            Text(song.artist, color = CarMuted, fontSize = 11.sp, maxLines = 1)
        }

        Text(
            song.formattedDuration(),
            color    = CarMuted,
            fontSize = 11.sp
        )
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun formatMs(ms: Long): String {
    val totalSec = ms / 1000
    return "${totalSec / 60}:${(totalSec % 60).toString().padStart(2, '0')}"
}

