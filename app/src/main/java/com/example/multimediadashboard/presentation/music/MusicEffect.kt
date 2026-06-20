package com.pkg.multimediadashboard.presentation.music

import com.pkg.multimediadashboard.data.model.Song

/**
 * MVI – Side Effect (one-shot events that must not be repeated on re-subscribe).
 *
 * Delivered via a [kotlinx.coroutines.channels.Channel] so each event is
 * consumed exactly once – ideal for system notifications, toasts, and navigation.
 */
sealed class MusicEffect {
    data class ShowNotification(val song: Song) : MusicEffect()
    data object DismissNotification             : MusicEffect()
    data class  ShowToast(val message: String)  : MusicEffect()
}
