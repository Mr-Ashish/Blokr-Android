package com.microapplab.blokr.core.refresh

import android.content.Context
import android.util.Log
import com.microapplab.blokr.core.permissions.PermissionManager
import com.microapplab.blokr.core.utils.UsageStatsCollector
import com.microapplab.blokr.data.models.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages all data refresh operations with permission checking and smart timing
 */
@Singleton
class DataRefreshManager @Inject constructor(
    private val context: Context,
    private val permissionManager: PermissionManager,
    private val usageStatsCollector: UsageStatsCollector,
    private val config: RefreshConfig = RefreshConfig()
) {
    companion object {
        private const val TAG = "DataRefreshManager"
    }
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private val _refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    val refreshState: StateFlow<RefreshState> = _refreshState.asStateFlow()
    
    private val _lastUpdated = MutableStateFlow(0L)
    val lastUpdated: StateFlow<Long> = _lastUpdated.asStateFlow()
    
    private val _usageData = MutableStateFlow<List<Triple<AppUsageInfo, UsageTrend, Int>>>(emptyList())
    val usageData: StateFlow<List<Triple<AppUsageInfo, UsageTrend, Int>>> = _usageData.asStateFlow()
    
    private var periodicRefreshJob: Job? = null
    private var retryCount = 0
    
    init {
        // Monitor permission changes and refresh accordingly
        scope.launch {
            permissionManager.permissionStatus.collect { status ->
                if (status.hasUsageStats && _usageData.value.isEmpty()) {
                    // Permissions just granted, refresh data
                    refreshData(RefreshSource.PERMISSION)
                }
            }
        }
    }
    
    /**
     * Refresh data from the specified source
     */
    suspend fun refreshData(source: RefreshSource = RefreshSource.MANUAL): RefreshResult {
        return withContext(Dispatchers.IO) {
            Log.d(TAG, "Refreshing data from source: $source")
            
            // Check if we should actually refresh
            if (!shouldRefresh(source)) {
                Log.d(TAG, "Skipping refresh - too soon since last refresh")
                return@withContext RefreshResult.Success(
                    timestamp = _lastUpdated.value,
                    dataUpdated = false,
                    source = source
                )
            }
            
            _refreshState.value = RefreshState.Loading(source)
            
            try {
                // Always check permissions first
                permissionManager.updatePermissionStatus()
                val permissionStatus = permissionManager.permissionStatus.value
                
                if (!permissionStatus.hasUsageStats) {
                    Log.w(TAG, "Usage stats permission not granted")
                    _refreshState.value = RefreshState.PermissionRequired
                    return@withContext RefreshResult.PermissionRequired(
                        missingPermissions = permissionStatus.missingPermissions
                    )
                }
                
                // Fetch usage data with trends
                val newData = usageStatsCollector.getMostUsedAppsWithTrends(10)
                val timestamp = System.currentTimeMillis()
                
                // Check if data actually changed
                val dataChanged = hasDataChanged(newData)
                
                // Update state
                _usageData.value = newData
                _lastUpdated.value = timestamp
                _refreshState.value = RefreshState.Success(timestamp, source)
                
                // Reset retry count on success
                retryCount = 0
                
                // Schedule next periodic refresh if enabled
                if (config.enableBackgroundRefresh) {
                    schedulePeriodicRefresh()
                }
                
                Log.d(TAG, "Refresh successful - data changed: $dataChanged")
                return@withContext RefreshResult.Success(
                    timestamp = timestamp,
                    dataUpdated = dataChanged,
                    source = source
                )
                
            } catch (e: Exception) {
                Log.e(TAG, "Refresh failed", e)
                
                val error = when (e) {
                    is SecurityException -> RefreshError.PermissionDenied
                    is IllegalStateException -> RefreshError.ServiceUnavailable
                    else -> RefreshError.DataError(e)
                }
                
                _refreshState.value = RefreshState.Error(
                    message = e.message ?: "Unknown error",
                    error = error,
                    source = source
                )
                
                // Retry logic for certain errors
                if (shouldRetry(error) && retryCount < config.maxRetryAttempts) {
                    retryCount++
                    Log.d(TAG, "Retrying refresh in ${config.retryDelay}ms (attempt $retryCount)")
                    delay(config.retryDelay)
                    return@withContext refreshData(source)
                }
                
                return@withContext RefreshResult.Failure(error, source)
            }
        }
    }
    
    /**
     * Refresh data triggered by app launch
     */
    suspend fun refreshOnAppLaunch() {
        Log.d(TAG, "App launched - refreshing data")
        refreshData(RefreshSource.APP_LAUNCH)
    }
    
    /**
     * Refresh data triggered by app resume
     */
    suspend fun refreshOnAppResume() {
        if (!config.enableAutoRefreshOnResume) return
        
        val timeSinceLastUpdate = System.currentTimeMillis() - _lastUpdated.value
        if (timeSinceLastUpdate > config.minRefreshInterval) {
            Log.d(TAG, "App resumed - refreshing data")
            refreshData(RefreshSource.APP_RESUME)
        }
    }
    
    /**
     * Force refresh regardless of timing constraints
     */
    suspend fun forceRefresh(source: RefreshSource = RefreshSource.MANUAL) {
        Log.d(TAG, "Force refresh triggered")
        _lastUpdated.value = 0 // Reset to force refresh
        refreshData(source)
    }
    
    /**
     * Schedule periodic refresh while app is active
     */
    fun schedulePeriodicRefresh() {
        periodicRefreshJob?.cancel()
        periodicRefreshJob = scope.launch {
            while (true) {
                delay(config.periodicRefreshInterval)
                if (_refreshState.value !is RefreshState.Loading) {
                    refreshData(RefreshSource.AUTOMATIC)
                }
            }
        }
    }
    
    /**
     * Stop periodic refresh
     */
    fun stopPeriodicRefresh() {
        periodicRefreshJob?.cancel()
        periodicRefreshJob = null
    }
    
    /**
     * Get current usage data immediately (cached)
     */
    fun getCurrentUsageData(): List<Triple<AppUsageInfo, UsageTrend, Int>> {
        return _usageData.value
    }
    
    /**
     * Get formatted last updated time
     */
    fun getLastUpdatedFormatted(): String {
        val lastUpdate = _lastUpdated.value
        if (lastUpdate == 0L) return "Never updated"
        
        val now = System.currentTimeMillis()
        val diff = now - lastUpdate
        
        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "Just now"
            diff < TimeUnit.HOURS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toMinutes(diff)} minutes ago"
            diff < TimeUnit.DAYS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toHours(diff)} hours ago"
            else -> "${TimeUnit.MILLISECONDS.toDays(diff)} days ago"
        }
    }
    
    /**
     * Check if data is stale and needs refresh
     */
    fun isDataStale(): Boolean {
        val lastUpdate = _lastUpdated.value
        if (lastUpdate == 0L) return true
        
        val now = System.currentTimeMillis()
        return (now - lastUpdate) > config.forceRefreshInterval
    }
    
    /**
     * Clear error state
     */
    fun clearError() {
        if (_refreshState.value is RefreshState.Error) {
            _refreshState.value = RefreshState.Idle
        }
    }
    
    /**
     * Determine if we should refresh based on timing and source
     */
    private fun shouldRefresh(source: RefreshSource): Boolean {
        val lastUpdate = _lastUpdated.value
        if (lastUpdate == 0L) return true // Never refreshed
        
        val now = System.currentTimeMillis()
        val timeSinceRefresh = now - lastUpdate
        
        return when (source) {
            RefreshSource.MANUAL -> true // Always allow manual refresh
            RefreshSource.PERMISSION -> true // Always refresh after permission grant
            RefreshSource.APP_LAUNCH -> timeSinceRefresh > config.minRefreshInterval
            RefreshSource.APP_RESUME -> timeSinceRefresh > config.minRefreshInterval
            RefreshSource.AUTOMATIC -> timeSinceRefresh > config.periodicRefreshInterval
        }
    }
    
    /**
     * Check if the fetched data is different from current data
     */
    private fun hasDataChanged(newData: List<Triple<AppUsageInfo, UsageTrend, Int>>): Boolean {
        val currentData = _usageData.value
        
        if (currentData.size != newData.size) return true
        
        return currentData.zip(newData).any { (current, new) ->
            current.first.totalTimeInForeground != new.first.totalTimeInForeground ||
            current.second != new.second ||
            current.third != new.third
        }
    }
    
    /**
     * Determine if we should retry after an error
     */
    private fun shouldRetry(error: RefreshError): Boolean {
        return when (error) {
            RefreshError.PermissionDenied -> false // Don't retry permission errors
            RefreshError.NetworkError -> true
            RefreshError.ServiceUnavailable -> true
            is RefreshError.DataError -> true
        }
    }
    
    /**
     * Cleanup when manager is destroyed
     */
    fun cleanup() {
        scope.cancel()
        periodicRefreshJob?.cancel()
    }
}