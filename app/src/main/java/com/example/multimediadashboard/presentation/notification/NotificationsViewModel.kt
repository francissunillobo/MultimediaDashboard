package com.pkg.multimediadashboard.presentation.notification

import androidx.lifecycle.ViewModel
import com.pkg.multimediadashboard.data.model.CarNotification
import com.pkg.multimediadashboard.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NotificationsUiState(
    val notifications: List<CarNotification> = emptyList(),
    val unreadCount: Int                     = 0
)

class NotificationsViewModel(
    private val repository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val items = repository.getNotifications()
        _uiState.update {
            it.copy(
                notifications = items,
                unreadCount   = items.count { n -> !n.isRead }
            )
        }
    }

    /** Marks a single notification as read. */
    fun markAsRead(id: Int) {
        _uiState.update { state ->
            val updated = state.notifications.map { n ->
                if (n.id == id) n.copy(isRead = true) else n
            }
            state.copy(
                notifications = updated,
                unreadCount   = updated.count { !it.isRead }
            )
        }
    }

    /** Marks all notifications as read. */
    fun markAllRead() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isRead = true) },
                unreadCount   = 0
            )
        }
    }
}
