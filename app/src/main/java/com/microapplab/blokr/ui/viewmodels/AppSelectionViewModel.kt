package com.microapplab.blokr.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.microapplab.blokr.data.models.InstalledApp
import com.microapplab.blokr.data.repository.AppSelectionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * ViewModel for managing app selection screen state and operations
 */
class AppSelectionViewModel(
    private val repository: AppSelectionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppSelectionUiState())
    val uiState: StateFlow<AppSelectionUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadApps()
    }

    /**
     * Load all installed apps with blocked status
     */
    private fun loadApps() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                combine(
                    repository.getInstalledAppsWithBlockedStatus(),
                    _searchQuery
                ) { apps, query ->
                    if (query.trim().isEmpty()) {
                        apps
                    } else {
                        apps.filter { app ->
                            app.appName.contains(query.trim(), ignoreCase = true) ||
                            app.packageName.contains(query.trim(), ignoreCase = true)
                        }
                    }
                }
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load apps: ${exception.message}"
                    )
                }
                .collect { filteredApps ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        apps = filteredApps,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load apps: ${e.message}"
                )
            }
        }
    }

    /**
     * Toggle blocked status for an app
     */
    fun toggleAppBlocked(app: InstalledApp) {
        viewModelScope.launch {
            try {
                val newBlockedStatus = !app.isBlocked
                repository.toggleAppBlocked(
                    packageName = app.packageName,
                    appName = app.appName,
                    isBlocked = newBlockedStatus
                )
                
                // Update local state immediately for better UX
                val updatedApps = _uiState.value.apps.map { currentApp ->
                    if (currentApp.packageName == app.packageName) {
                        currentApp.copy(isBlocked = newBlockedStatus)
                    } else {
                        currentApp
                    }
                }
                
                _uiState.value = _uiState.value.copy(apps = updatedApps)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update app: ${e.message}"
                )
            }
        }
    }

    /**
     * Update search query
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /**
     * Clear search query
     */
    fun clearSearch() {
        _searchQuery.value = ""
    }

    /**
     * Block multiple selected apps
     */
    fun blockSelectedApps(apps: List<InstalledApp>) {
        viewModelScope.launch {
            try {
                repository.blockApps(apps.filter { !it.isBlocked })
                
                // Update local state
                val updatedApps = _uiState.value.apps.map { currentApp ->
                    if (apps.any { it.packageName == currentApp.packageName }) {
                        currentApp.copy(isBlocked = true)
                    } else {
                        currentApp
                    }
                }
                
                _uiState.value = _uiState.value.copy(apps = updatedApps)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to block apps: ${e.message}"
                )
            }
        }
    }

    /**
     * Unblock multiple selected apps
     */
    fun unblockSelectedApps(apps: List<InstalledApp>) {
        viewModelScope.launch {
            try {
                val packageNames = apps.filter { it.isBlocked }.map { it.packageName }
                repository.unblockApps(packageNames)
                
                // Update local state
                val updatedApps = _uiState.value.apps.map { currentApp ->
                    if (packageNames.contains(currentApp.packageName)) {
                        currentApp.copy(isBlocked = false)
                    } else {
                        currentApp
                    }
                }
                
                _uiState.value = _uiState.value.copy(apps = updatedApps)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to unblock apps: ${e.message}"
                )
            }
        }
    }

    /**
     * Clear any error messages
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Refresh apps list
     */
    fun refreshApps() {
        loadApps()
    }
}

/**
 * UI state for app selection screen
 */
data class AppSelectionUiState(
    val isLoading: Boolean = false,
    val apps: List<InstalledApp> = emptyList(),
    val error: String? = null
) {
    val blockedAppsCount: Int = apps.count { it.isBlocked }
    val totalAppsCount: Int = apps.size
}