package com.microapplab.blokr.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.microapplab.blokr.core.refresh.DataRefreshManager
import com.microapplab.blokr.data.repository.DashboardRepository
import com.microapplab.blokr.data.models.AppUsageInfo
import com.microapplab.blokr.data.models.RefreshSource
import com.microapplab.blokr.data.models.RefreshState
import com.microapplab.blokr.data.models.UsageTrend
import com.microapplab.blokr.ui.screens.dashboard.SessionInfo
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel for Dashboard screen
 */
class DashboardViewModel(
    private val repository: DashboardRepository,
    private val dataRefreshManager: DataRefreshManager
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    // Refresh state from DataRefreshManager
    val refreshState: StateFlow<RefreshState> = dataRefreshManager.refreshState
    val lastUpdated: StateFlow<Long> = dataRefreshManager.lastUpdated
    
    init {
        observeBlockingState()
        loadStatistics()
        observeUsageData()
    }
    
    /**
     * Observe blocking state and current session
     */
    private fun observeBlockingState() {
        viewModelScope.launch {
            combine(
                repository.isBlockingActive(),
                repository.getCurrentSession()
            ) { isBlocking, session ->
                _uiState.value = _uiState.value.copy(
                    isBlockingActive = isBlocking,
                    currentSession = session?.let { 
                        SessionInfo(
                            sessionName = getSessionDisplayName(it),
                            timeRemaining = maxOf(0, it.plannedEndTime - System.currentTimeMillis())
                        )
                    }
                )
            }.collect { /* Combined updates handled above */ }
        }
    }
    
    /**
     * Load dashboard statistics
     */
    private fun loadStatistics() {
        viewModelScope.launch {
            try {
                val stats = repository.getDashboardStatistics()
                _uiState.value = _uiState.value.copy(statistics = stats)
            } catch (e: Exception) {
                // Handle error - could add error state to UI
            }
        }
    }
    
    /**
     * Observe usage data from DataRefreshManager
     */
    private fun observeUsageData() {
        viewModelScope.launch {
            dataRefreshManager.usageData.collect { usageData ->
                _uiState.value = _uiState.value.copy(mostUsedApps = usageData)
            }
        }
    }
    
    /**
     * Manually refresh data
     */
    fun refreshData() {
        viewModelScope.launch {
            dataRefreshManager.refreshData(RefreshSource.MANUAL)
        }
    }
    
    /**
     * Force refresh data (ignores timing constraints)
     */
    fun forceRefresh() {
        viewModelScope.launch {
            dataRefreshManager.forceRefresh(RefreshSource.MANUAL)
        }
    }
    
    /**
     * Get formatted last updated time
     */
    fun getLastUpdatedFormatted(): String {
        return dataRefreshManager.getLastUpdatedFormatted()
    }
    
    /**
     * Check if data is stale
     */
    fun isDataStale(): Boolean {
        return dataRefreshManager.isDataStale()
    }
    
    /**
     * Clear refresh error state
     */
    fun clearRefreshError() {
        dataRefreshManager.clearError()
    }
    
    /**
     * Start a quick block session
     */
    fun startQuickBlock(durationMinutes: Int) {
        viewModelScope.launch {
            try {
                val success = repository.startQuickBlockSession(durationMinutes)
                if (!success) {
                    // Handle error - show user-friendly message
                    _uiState.value = _uiState.value.copy(
                        error = "No apps selected for blocking. Please select apps first."
                    )
                } else {
                    // Clear any previous errors
                    _uiState.value = _uiState.value.copy(error = null)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to start blocking session: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Stop the current blocking session
     */
    fun stopCurrentSession() {
        viewModelScope.launch {
            try {
                repository.stopCurrentSession()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    /**
     * Refresh statistics
     */
    fun refreshStatistics() {
        loadStatistics()
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Get display name for a session
     */
    private fun getSessionDisplayName(session: com.microapplab.blokr.data.database.entities.FocusSessionEntity): String {
        return when (session.sessionType) {
            com.microapplab.blokr.data.database.entities.SessionType.QUICK_BLOCK -> "Quick Block"
            com.microapplab.blokr.data.database.entities.SessionType.SCHEDULED -> "Scheduled Focus"
            com.microapplab.blokr.data.database.entities.SessionType.MANUAL -> "Manual Session"
        }
    }
}

/**
 * UI state for Dashboard screen
 */
data class DashboardUiState(
    val isBlockingActive: Boolean = false,
    val currentSession: SessionInfo? = null,
    val statistics: DashboardStatistics = DashboardStatistics(),
    val mostUsedApps: List<Triple<AppUsageInfo, UsageTrend, Int>> = emptyList(),
    val error: String? = null
)

/**
 * Dashboard statistics data
 */
data class DashboardStatistics(
    val blockedAttemptsToday: Int = 0,
    val focusTimeToday: Long = 0L, // in milliseconds
    val currentStreak: Int = 0,
    val totalSessionsThisWeek: Int = 0,
    val averageSessionDuration: Long = 0L
)