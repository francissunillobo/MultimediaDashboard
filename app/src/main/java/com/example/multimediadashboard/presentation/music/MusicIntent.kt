package com.pkg.multimediadashboard.presentation.music

/**
 * MVI – Intent (also called Action / Event).
 *
 * Every user interaction with the Music screen is modelled as a sealed class.
 * The Screen never mutates state directly; it sends an Intent to the ViewModel.
 */
sealed class MusicIntent {
    data object PlayPause       : MusicIntent()
    data object NextSong        : MusicIntent()
    data object PreviousSong    : MusicIntent()
    data object ToggleShuffle   : MusicIntent()
    data object ToggleRepeat    : MusicIntent()
    data class  SelectSong(val songId: Int)      : MusicIntent()
    data class  SeekTo(val positionMs: Long)     : MusicIntent()
}
