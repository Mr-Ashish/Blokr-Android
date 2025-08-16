package com.microapplab.blokr.ui.screens.notifications

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

/**
 * ViewModel for the Notifications screen - Manages notification settings and reminders
 */
class NotificationsViewModel : ViewModel() {

    private val _notificationsState = mutableStateOf(NotificationsUiState())
    val notificationsState: State<NotificationsUiState> = _notificationsState

    fun toggleNotificationsEnabled(enabled: Boolean) {
        _notificationsState.value = _notificationsState.value.copy(
            notificationsEnabled = enabled
        )
    }

    fun updateReminderInterval(intervalMinutes: Int) {
        _notificationsState.value = _notificationsState.value.copy(
            reminderIntervalMinutes = intervalMinutes
        )
    }
}

/**
 * UI state for the Notifications screen
 */
data class NotificationsUiState(
    val notificationsEnabled: Boolean = true,
    val reminderIntervalMinutes: Int = 30,
    val focusRemindersEnabled: Boolean = true,
    val breakRemindersEnabled: Boolean = true,
    val motivationalNotificationsEnabled: Boolean = true
)