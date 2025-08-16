package com.microapplab.blokr.core.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.microapplab.blokr.core.engine.BlockingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * AccessibilityService that monitors app launches and blocks access to specified apps
 * This is the core of the Blokr blocking functionality
 */
class AccessibilityBlockingService : AccessibilityService() {

    private var blockingEngine: BlockingEngine? = null
    private var isServiceReady = false
    
    // Coroutine scope for background operations
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    companion object {
        private const val TAG = "AccessibilityBlocking"
        
        // Static reference to track service state
        @Volatile
        var isServiceRunning = false
            private set
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        
        try {
            // Initialize blocking engine
            blockingEngine = BlockingEngine.getInstance(this)
            isServiceReady = true
            isServiceRunning = true
            
            // Configure accessibility service info
            val info = AccessibilityServiceInfo().apply {
                eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
                flags = AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
                notificationTimeout = 100
            }
            
            serviceInfo = info
            
            Log.i(TAG, "AccessibilityBlockingService connected and ready")
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize AccessibilityService", e)
            isServiceReady = false
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isServiceReady || event == null) return
        
        // Only handle window state changes (app launches)
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        
        val packageName = event.packageName?.toString()
        
        // Skip if no package name or it's our own app
        if (packageName.isNullOrEmpty() || packageName == this.packageName) return
        
        // Skip system UI and launcher apps
        if (isSystemPackage(packageName)) return
        
        Log.d(TAG, "App launched: $packageName")
        
        // Check if this app should be blocked
        checkAndBlockApp(packageName)
    }
    
    /**
     * Check if the launched app should be blocked and take action
     */
    private fun checkAndBlockApp(packageName: String) {
        blockingEngine?.let { engine ->
            // Use service coroutine scope for background operations
            serviceScope.launch {
                try {
                    if (engine.shouldBlockApp(packageName)) {
                        Log.i(TAG, "Blocking app: $packageName")
                        
                        // Perform immediate blocking action
                        val homeBlocked = performGlobalAction(GLOBAL_ACTION_HOME)
                        
                        if (homeBlocked) {
                            Log.i(TAG, "Successfully redirected $packageName to home")
                        } else {
                            Log.w(TAG, "Failed to redirect $packageName to home")
                        }
                        
                        // Let blocking engine handle the rest (overlay, logging, etc.)
                        val appName = getAppName(packageName) ?: packageName
                        engine.blockApp(packageName, appName)
                    }
                    
                } catch (e: Exception) {
                    Log.e(TAG, "Error checking blocked apps", e)
                }
            }
        }
    }
    
    
    /**
     * Get user-friendly app name from package name
     */
    private fun getAppName(packageName: String): String? {
        return try {
            val packageManager = this.packageManager
            val appInfo = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            Log.w(TAG, "Failed to get app name for $packageName", e)
            null
        }
    }
    
    /**
     * Check if package is a system package that should not be blocked
     */
    private fun isSystemPackage(packageName: String): Boolean {
        return when {
            packageName.startsWith("com.android.") -> true
            packageName.startsWith("android.") -> true
            packageName == "com.google.android.googlequicksearchbox" -> true // Google app
            packageName.contains("launcher") -> true
            packageName.contains("systemui") -> true
            else -> false
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "AccessibilityService interrupted")
        isServiceReady = false
    }
    
    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        isServiceReady = false
        serviceScope.cancel() // Cancel all coroutines
        blockingEngine = null
        Log.i(TAG, "AccessibilityBlockingService destroyed")
    }
    
    override fun onUnbind(intent: Intent?): Boolean {
        isServiceRunning = false
        isServiceReady = false
        Log.i(TAG, "AccessibilityBlockingService unbound")
        return super.onUnbind(intent)
    }
}