package com.microapplab.blokr.data.models

/**
 * Represents the current state of data refresh operations
 */
sealed class RefreshState {
    object Idle : RefreshState()
    data class Loading(val source: RefreshSource) : RefreshState()
    data class Success(val timestamp: Long, val source: RefreshSource) : RefreshState()
    data class Error(val message: String, val error: RefreshError, val source: RefreshSource) : RefreshState()
    object PermissionRequired : RefreshState()
}

/**
 * Source that triggered the refresh operation
 */
enum class RefreshSource {
    MANUAL,         // User triggered (button/pull-to-refresh)
    AUTOMATIC,      // Periodic/app resume
    PERMISSION,     // After permission granted
    APP_LAUNCH,     // Initial app launch
    APP_RESUME      // App resumed from background
}

/**
 * Types of errors that can occur during refresh
 */
sealed class RefreshError {
    object PermissionDenied : RefreshError()
    object NetworkError : RefreshError()
    data class DataError(val cause: Throwable) : RefreshError()
    object ServiceUnavailable : RefreshError()
}

/**
 * Result of a refresh operation
 */
sealed class RefreshResult {
    data class Success(
        val timestamp: Long,
        val dataUpdated: Boolean,
        val source: RefreshSource
    ) : RefreshResult()
    
    data class Failure(
        val error: RefreshError,
        val source: RefreshSource
    ) : RefreshResult()
    
    data class PermissionRequired(
        val missingPermissions: List<com.microapplab.blokr.core.permissions.PermissionType>
    ) : RefreshResult()
}

/**
 * Configuration for refresh behavior
 */
data class RefreshConfig(
    val minRefreshInterval: Long = 2 * 60 * 1000L,      // 2 minutes
    val forceRefreshInterval: Long = 10 * 60 * 1000L,   // 10 minutes
    val periodicRefreshInterval: Long = 5 * 60 * 1000L,  // 5 minutes
    val backgroundRefreshInterval: Long = 15 * 60 * 1000L, // 15 minutes
    val maxRetryAttempts: Int = 3,
    val retryDelay: Long = 5 * 1000L,                   // 5 seconds
    val enableBackgroundRefresh: Boolean = true,
    val enableAutoRefreshOnResume: Boolean = true
)

/**
 * Incremental update information
 */
data class UsageUpdate(
    val newStats: List<AppUsageInfo>,
    val trendChanges: Map<String, UsageTrend>,
    val timestamp: Long,
    val hasSignificantChanges: Boolean
)