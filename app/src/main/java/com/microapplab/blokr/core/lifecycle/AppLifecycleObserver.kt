package com.microapplab.blokr.core.lifecycle

import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.microapplab.blokr.core.refresh.DataRefreshManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Observes app lifecycle events and triggers appropriate refresh actions
 */
@Singleton
class AppLifecycleObserver @Inject constructor(
    private val dataRefreshManager: DataRefreshManager
) : DefaultLifecycleObserver {
    
    companion object {
        private const val TAG = "AppLifecycleObserver"
        private const val BACKGROUND_THRESHOLD = 30 * 1000L // 30 seconds
    }
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var backgroundTime: Long = 0
    private var isAppInForeground = false
    
    init {
        // Note: ProcessLifecycleOwner would be used in real implementation
        // For now, we'll handle lifecycle in MainActivity
    }
    
    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        Log.d(TAG, "App moved to foreground")
        
        val wasInBackground = !isAppInForeground
        isAppInForeground = true
        
        if (wasInBackground) {
            val timeInBackground = System.currentTimeMillis() - backgroundTime
            Log.d(TAG, "App was in background for ${timeInBackground}ms")
            
            // Trigger refresh if app was in background for significant time
            if (backgroundTime > 0 && timeInBackground > BACKGROUND_THRESHOLD) {
                scope.launch {
                    dataRefreshManager.refreshOnAppResume()
                }
            }
            
            // Start periodic refresh when app comes to foreground
            dataRefreshManager.schedulePeriodicRefresh()
        }
    }
    
    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        Log.d(TAG, "App moved to background")
        
        isAppInForeground = false
        backgroundTime = System.currentTimeMillis()
        
        // Stop periodic refresh when app goes to background
        dataRefreshManager.stopPeriodicRefresh()
    }
    
    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        Log.d(TAG, "App process created")
        
        // Trigger initial data load
        scope.launch {
            dataRefreshManager.refreshOnAppLaunch()
        }
    }
    
    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        Log.d(TAG, "App process destroyed")
        
        // Cleanup resources
        dataRefreshManager.cleanup()
    }
    
    /**
     * Manually trigger app resume refresh (useful for testing)
     */
    fun triggerResumeRefresh() {
        scope.launch {
            dataRefreshManager.refreshOnAppResume()
        }
    }
    
    /**
     * Check if app is currently in foreground
     */
    fun isInForeground(): Boolean = isAppInForeground
    
    /**
     * Get time app has been in background
     */
    fun getBackgroundDuration(): Long {
        return if (isAppInForeground) 0L else System.currentTimeMillis() - backgroundTime
    }
}