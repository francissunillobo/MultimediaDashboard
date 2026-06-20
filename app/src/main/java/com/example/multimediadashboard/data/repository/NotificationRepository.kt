package com.pkg.multimediadashboard.data.repository

import com.pkg.multimediadashboard.data.model.CarNotification
import com.pkg.multimediadashboard.data.model.NotificationSeverity

class NotificationRepository {

    fun getNotifications(): List<CarNotification> = listOf(
        CarNotification(
            id         = 1,
            title      = "Low Fuel",
            message    = "Fuel level below 15%. Find a station soon.",
            severity   = NotificationSeverity.WARNING,
            timestampMs = System.currentTimeMillis() - 300_000,
            isRead     = false
        ),
        CarNotification(
            id         = 2,
            title      = "Speed Limit Exceeded",
            message    = "You exceeded 120 km/h in a 100 km/h zone.",
            severity   = NotificationSeverity.DANGER,
            timestampMs = System.currentTimeMillis() - 600_000,
            isRead     = false
        ),
        CarNotification(
            id         = 3,
            title      = "Service Due",
            message    = "Engine oil change recommended in 500 km.",
            severity   = NotificationSeverity.INFO,
            timestampMs = System.currentTimeMillis() - 3_600_000,
            isRead     = true
        ),
        CarNotification(
            id         = 4,
            title      = "Door Ajar",
            message    = "Rear left door was not fully closed.",
            severity   = NotificationSeverity.WARNING,
            timestampMs = System.currentTimeMillis() - 7_200_000,
            isRead     = true
        ),
        CarNotification(
            id         = 5,
            title      = "Tyre Pressure Low",
            message    = "Front right tyre is at 28 PSI. Recommended: 35 PSI.",
            severity   = NotificationSeverity.WARNING,
            timestampMs = System.currentTimeMillis() - 86_400_000,
            isRead     = true
        ),
        CarNotification(
            id         = 6,
            title      = "Trip Completed",
            message    = "You drove 142 km today. Great efficiency!",
            severity   = NotificationSeverity.INFO,
            timestampMs = System.currentTimeMillis() - 172_800_000,
            isRead     = true
        ),
    )
}
