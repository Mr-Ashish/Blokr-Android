package com.microapplab.blokr.ui.screens.dashboard

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

/**
 * ViewModel for the Dashboard screen - Manages statistics and blocking status
 */
class DashboardViewModel : ViewModel() {

    private val _dashboardState = mutableStateOf(DashboardUiState())
    val dashboardState: State<DashboardUiState> = _dashboardState

    fun refreshStats() {
        // TODO: Implement statistics refresh logic
        _dashboardState.value = _dashboardState.value.copy(
            isLoading = false
        )
    }
}

/**
 * UI state for the Dashboard screen
 */
data class DashboardUiState(
    val isLoading: Boolean = false,
    val focusTimeToday: Long = 0L,
    val appsBlocked: Int = 0,
    val sessionsCompleted: Int = 0,
    val currentStreak: Int = 0,
    val isBlockingActive: Boolean = false
)