package com.pkg.multimediadashboard.presentation.notification

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pkg.multimediadashboard.data.model.CarNotification
import com.pkg.multimediadashboard.data.model.NotificationSeverity
import com.pkg.multimediadashboard.ui.theme.CarBackground
import com.pkg.multimediadashboard.ui.theme.CarCyan
import com.pkg.multimediadashboard.ui.theme.CarGreen
import com.pkg.multimediadashboard.ui.theme.CarMuted
import com.pkg.multimediadashboard.ui.theme.CarOnBackground
import com.pkg.multimediadashboard.ui.theme.CarOrange
import com.pkg.multimediadashboard.ui.theme.CarRed
import com.pkg.multimediadashboard.ui.theme.CarSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ── Screen ────────────────────────────────────────────────────────────────────

/**
 * Notifications Screen – MVVM.
 *
 * Compose features demonstrated:
 *  - LazyColumn with `items(key = …)` – stable keys prevent item re-composition
 *  - AnimatedVisibility with exit animations (shrink + fade)
 *  - animateColorAsState – card background fades when marked as read
 *  - Derived severity color logic at the composable level
 */
@Composable
fun NotificationsScreen(
    paddingValues: PaddingValues,
    vm: NotificationsViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(paddingValues)
    ) {
        // Header row
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .background(CarSurface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text("CAR ALERTS", color = CarCyan,         fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${state.unreadCount} unread",
                    color    = CarOnBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (state.unreadCount > 0) {
                TextButton(onClick = vm::markAllRead) {
                    Text("Mark all read", color = CarCyan, fontSize = 12.sp)
                }
            }
        }

        // Notification list
        LazyColumn(
            modifier       = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = state.notifications,
                key   = { it.id }              // stable key → skippable recomposition
            ) { notification ->
                // AnimatedVisibility: the card shrinks out when dismissed in future
                AnimatedVisibility(
                    visible = true,
                    exit    = shrinkVertically(tween(300)) + fadeOut()
                ) {
                    NotificationCard(
                        notification = notification,
                        onClick      = { vm.markAsRead(notification.id) }
                    )
                }
            }
        }
    }
}

// ── Notification Card ─────────────────────────────────────────────────────────

@Composable
private fun NotificationCard(
    notification: CarNotification,
    onClick: () -> Unit
) {
    val severityColor = when (notification.severity) {
        NotificationSeverity.INFO    -> CarCyan
        NotificationSeverity.WARNING -> CarOrange
        NotificationSeverity.DANGER  -> CarRed
    }

    // Animate card background from surface → slightly brighter when unread
    val bgColor by animateColorAsState(
        targetValue   = if (notification.isRead) CarSurface else CarSurface.copy(alpha = 0.85f),
        animationSpec = tween(400),
        label         = "notifBg"
    )

    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment     = Alignment.Top
    ) {
        // Severity dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (notification.isRead) CarMuted else severityColor)
                .align(Alignment.CenterVertically)
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    notification.title,
                    color      = if (notification.isRead) CarMuted else CarOnBackground,
                    fontSize   = 13.sp,
                    fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold
                )
                Text(
                    formatTimestamp(notification.timestampMs),
                    color    = CarMuted,
                    fontSize = 10.sp
                )
            }
            Text(
                notification.message,
                color    = CarMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!notification.isRead) {
                Text(
                    notification.severity.name,
                    color      = severityColor,
                    fontSize   = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ── Helper ────────────────────────────────────────────────────────────────────

private fun formatTimestamp(ms: Long): String {
    val diff  = System.currentTimeMillis() - ms
    val mins  = diff / 60_000
    val hours = mins / 60
    val days  = hours / 24
    return when {
        mins  < 60  -> "${mins}m ago"
        hours < 24  -> "${hours}h ago"
        else        -> "${days}d ago"
    }
}
