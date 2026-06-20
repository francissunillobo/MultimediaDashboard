package com.pkg.multimediadashboard.data.model

import androidx.compose.runtime.Immutable

/**
 * Represents a single track in the music library.
 * [albumColorHex] is used to tint the album art placeholder.
 */
@Immutable
data class Song(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val albumColorHex: Long = 0xFF00D4FF  // default: cyan
)

/** Formats [durationMs] as "m:ss". */
fun Song.formattedDuration(): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
