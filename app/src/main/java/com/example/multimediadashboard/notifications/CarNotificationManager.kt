package com.pkg.multimediadashboard.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.pkg.multimediadashboard.MainActivity
import com.pkg.multimediadashboard.R
import com.pkg.multimediadashboard.data.model.Song

/**
 * Manages all Android system notifications for the Car app.
 *
 * Two notification channels are used:
 *  - [MUSIC_CHANNEL_ID]  : persistent media-style notification while playing
 *  - [ALERT_CHANNEL_ID]  : high-priority car alerts (low fuel, speed warning, etc.)
 *
 * Usage pattern:
 *  1. Call [createChannels] once at app startup (MainActivity.onCreate).
 *  2. Call [showMusicNotification] / [dismissMusicNotification] from the MVI effect handler.
 *  3. Call [showCarAlert] whenever a car event fires.
 */
class CarNotificationManager(private val context: Context) {

    companion object {
        const val MUSIC_CHANNEL_ID      = "car_music_channel"
        const val ALERT_CHANNEL_ID      = "car_alert_channel"
        const val MUSIC_NOTIFICATION_ID = 1001
        const val ALERT_NOTIFICATION_ID = 1002
    }

    private val manager: NotificationManagerCompat =
        NotificationManagerCompat.from(context)

    // ── Channel setup ─────────────────────────────────────────────────────────

    /**
     * Creates the notification channels.
     * Safe to call multiple times – Android no-ops if the channel already exists.
     */
    fun createChannels() {
        val musicChannel = NotificationChannel(
            MUSIC_CHANNEL_ID,
            "Music Playback",
            NotificationManager.IMPORTANCE_LOW          // silent, persistent
        ).apply {
            description = "Shows the currently playing track."
        }

        val alertChannel = NotificationChannel(
            ALERT_CHANNEL_ID,
            "Car Alerts",
            NotificationManager.IMPORTANCE_HIGH         // heads-up notification
        ).apply {
            description = "Critical car warnings and alerts."
        }

        manager.createNotificationChannel(musicChannel)
        manager.createNotificationChannel(alertChannel)
    }

    // ── Music notification ────────────────────────────────────────────────────

    /**
     * Shows (or updates) a persistent notification for the [song] currently playing.
     *
     * Demonstrates:
     * - [NotificationCompat.Builder] with a media-style content
     * - [PendingIntent] to re-open the app on tap
     */
    fun showMusicNotification(song: Song) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context, 0, tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, MUSIC_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(song.title)
            .setContentText("${song.artist} • ${song.album}")
            .setOngoing(true)               // can't be swiped away while playing
            .setContentIntent(tapPending)
            .setSilent(true)
            .build()

        manager.notify(MUSIC_NOTIFICATION_ID, notification)
    }

    /** Cancels the music playback notification. */
    fun dismissMusicNotification() {
        manager.cancel(MUSIC_NOTIFICATION_ID)
    }

    // ── Car alert notification ────────────────────────────────────────────────

    /**
     * Fires a high-priority heads-up notification for urgent car events.
     *
     * @param title   Short alert headline (e.g. "Low Fuel")
     * @param message Detailed description shown in the expanded view
     */
    fun showCarAlert(title: String, message: String) {
        val notification = NotificationCompat.Builder(context, ALERT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(ALERT_NOTIFICATION_ID, notification)
    }
}
