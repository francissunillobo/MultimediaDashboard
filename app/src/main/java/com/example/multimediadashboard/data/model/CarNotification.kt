package com.pkg.multimediadashboard.data.model

import androidx.compose.runtime.Immutable

enum class NotificationSeverity { INFO, WARNING, DANGER }

/**
 * An in-app alert card shown on the Notifications screen.
 * Separate from system (Android) notifications – see CarNotificationManager.
 */
@Immutable
data class CarNotification(
    val id: Int,
    val title: String,
    val message: String,
    val severity: NotificationSeverity,
    val timestampMs: Long,
    val isRead: Boolean = false
)
