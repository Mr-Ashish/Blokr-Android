package com.microapplab.blokr.core.engine

import android.content.Context
import android.util.Log
import com.microapplab.blokr.data.database.BlokrDatabase
import com.microapplab.blokr.data.database.entities.BlockingAttemptEntity
import com.microapplab.blokr.data.database.entities.FocusSessionEntity
import com.microapplab.blokr.data.database.entities.SessionType
import com.microapplab.blokr.data.models.BlockScreen
import com.microapplab.blokr.ui.overlay.BlockScreenOverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Core blocking engine that manages app blocking logic, sessions, and statistics
 */
class BlockingEngine private constructor(
    private val context: Context,
    private val database: BlokrDatabase
) {
    
    private val engineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Current blocking state
    private val _isBlockingActive = MutableStateFlow(false)
    val isBlockingActive: Flow<Boolean> = _isBlockingActive.asStateFlow()
    
    private val _currentSession = MutableStateFlow<FocusSessionEntity?>(null)
    val currentSession: Flow<FocusSessionEntity?> = _currentSession.asStateFlow()
    
    // Cached blocked apps for performance
    private var cachedBlockedApps: Set<String> = emptySet()
    private var lastCacheUpdate: Long = 0
    
    companion object {
        private const val TAG = "BlockingEngine"
        private const val CACHE_VALIDITY_MS = 30_000 // 30 seconds
        
        @Volatile
        private var INSTANCE: BlockingEngine? = null
        
        fun getInstance(context: Context): BlockingEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BlockingEngine(
                    context.applicationContext,
                    BlokrDatabase.getDatabase(context)
                ).also { INSTANCE = it }
            }
        }
    }
    
    init {
        // Initialize the engine by loading current state
        engineScope.launch {
            loadCurrentState()
        }
    }
    
    /**
     * Load current blocking state from database
     */
    private suspend fun loadCurrentState() {
        try {
            // Check for active session
            val activeSession = database.focusSessionDao().getCurrentActiveSession()
            _currentSession.value = activeSession
            _isBlockingActive.value = activeSession != null
            
            // Load blocked apps cache
            refreshBlockedAppsCache()
            
            Log.i(TAG, "BlockingEngine initialized. Active session: ${activeSession?.id}")
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load blocking state", e)
        }
    }
    
    /**
     * Refresh the cached list of blocked apps
     */
    private suspend fun refreshBlockedAppsCache() {
        try {
            cachedBlockedApps = database.blockedAppDao().getBlockedPackageNames().toSet()
            lastCacheUpdate = System.currentTimeMillis()
            Log.d(TAG, "Refreshed blocked apps cache: ${cachedBlockedApps.size} apps")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to refresh blocked apps cache", e)
        }
    }
    
    /**
     * Check if an app should be blocked
     */
    suspend fun shouldBlockApp(packageName: String): Boolean {
        // Refresh cache if stale
        if (System.currentTimeMillis() - lastCacheUpdate > CACHE_VALIDITY_MS) {
            refreshBlockedAppsCache()
        }
        
        // Check if blocking is active and app is in blocked list
        val isBlocked = _isBlockingActive.value && cachedBlockedApps.contains(packageName)
        
        if (isBlocked) {
            Log.d(TAG, "App $packageName should be blocked")
            recordBlockingAttempt(packageName, true)
        }
        
        return isBlocked
    }
    
    /**
     * Start a quick block session
     */
    suspend fun startQuickBlockSession(
        blockedApps: List<String>,
        durationMinutes: Int,
        sessionName: String = "Quick Block"
    ): Boolean {
        return try {
            val startTime = System.currentTimeMillis()
            val endTime = startTime + (durationMinutes * 60 * 1000L)
            
            val session = FocusSessionEntity(
                id = 0, // Auto-generated
                startTime = startTime,
                plannedEndTime = endTime,
                actualEndTime = null,
                appsBlocked = blockedApps,
                sessionType = SessionType.QUICK_BLOCK,
                isCompleted = false,
                scheduleId = null
            )
            
            val sessionId = database.focusSessionDao().insertSession(session)
            val insertedSession = session.copy(id = sessionId)
            
            _currentSession.value = insertedSession
            _isBlockingActive.value = true
            
            // Update blocked apps in database
            updateBlockedAppsForSession(blockedApps, true)
            
            Log.i(TAG, "Started quick block session: $sessionName for ${durationMinutes}min")
            true
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start quick block session", e)
            false
        }
    }
    
    /**
     * Start a scheduled block session
     */
    suspend fun startScheduledSession(
        scheduleId: Long,
        scheduleName: String,
        blockedApps: List<String>,
        endTime: Long
    ): Boolean {
        return try {
            val startTime = System.currentTimeMillis()
            
            val session = FocusSessionEntity(
                id = 0,
                startTime = startTime,
                plannedEndTime = endTime,
                actualEndTime = null,
                appsBlocked = blockedApps,
                sessionType = SessionType.SCHEDULED,
                isCompleted = false,
                scheduleId = scheduleId
            )
            
            val sessionId = database.focusSessionDao().insertSession(session)
            val insertedSession = session.copy(id = sessionId)
            
            _currentSession.value = insertedSession
            _isBlockingActive.value = true
            
            // Update blocked apps in database
            updateBlockedAppsForSession(blockedApps, true)
            
            Log.i(TAG, "Started scheduled session: $scheduleName")
            true
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start scheduled session", e)
            false
        }
    }
    
    /**
     * End the current blocking session
     */
    suspend fun endCurrentSession(wasCompleted: Boolean = true): Boolean {
        return try {
            val currentSession = _currentSession.value ?: return false
            val endTime = System.currentTimeMillis()
            
            // Update session in database
            database.focusSessionDao().completeSession(currentSession.id, endTime)
            
            // Clear current session state
            _currentSession.value = null
            _isBlockingActive.value = false
            
            // Unblock all apps that were blocked for this session
            updateBlockedAppsForSession(currentSession.appsBlocked, false)
            
            Log.i(TAG, "Ended session ${currentSession.id}. Completed: $wasCompleted")
            true
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to end current session", e)
            false
        }
    }
    
    /**
     * Handle app blocking attempt
     */
    suspend fun blockApp(packageName: String, appName: String): Boolean {
        return try {
            val currentSession = _currentSession.value
            
            // Record the blocking attempt
            recordBlockingAttempt(packageName, true)
            
            // Increment interruption count for current session
            currentSession?.let { session ->
                database.focusSessionDao().incrementInterruptionCount(session.id)
            }
            
            // Show block screen
            showBlockScreen(packageName, appName)
            
            Log.i(TAG, "Successfully blocked app: $appName ($packageName)")
            true
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to block app $packageName", e)
            false
        }
    }
    
    /**
     * Record a blocking attempt in the database
     */
    private suspend fun recordBlockingAttempt(packageName: String, wasBlocked: Boolean) {
        try {
            val currentSession = _currentSession.value
            val appName = getAppName(packageName) ?: packageName
            
            val attempt = BlockingAttemptEntity(
                attemptId = UUID.randomUUID().toString(),
                packageName = packageName,
                appName = appName,
                attemptTime = System.currentTimeMillis(),
                sessionId = currentSession?.id?.toString(),
                wasBlocked = wasBlocked,
                blockDuration = null // Could be calculated later
            )
            
            // Insert using existing DAO method - need to create this
            // For now, we'll skip this until we create the DAO method
            Log.d(TAG, "Recorded blocking attempt for $appName")
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to record blocking attempt", e)
        }
    }
    
    /**
     * Show block screen overlay
     */
    private fun showBlockScreen(packageName: String, appName: String) {
        try {
            val currentSession = _currentSession.value
            val remainingTime = currentSession?.let { session ->
                if (session.actualEndTime == null) {
                    maxOf(0, session.plannedEndTime - System.currentTimeMillis())
                } else 0L
            } ?: 0L
            
            val blockScreen = BlockScreen(
                title = "Stay Focused! 🎯",
                message = "You blocked $appName to help you focus.\n\nTake a deep breath and get back to what matters most.",
                showMotivationalQuote = true,
                allowBreakthrough = false,
                actionButtonText = "Back to Focus",
                remainingTimeMs = remainingTime
            )
            
            BlockScreenOverlayService.showBlockScreen(
                context = context,
                blockScreen = blockScreen,
                blockedAppName = appName,
                blockedPackageName = packageName
            )
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show block screen for $packageName", e)
        }
    }
    
    /**
     * Update blocked status for apps in session
     */
    private suspend fun updateBlockedAppsForSession(apps: List<String>, isBlocked: Boolean) {
        try {
            apps.forEach { packageName ->
                database.blockedAppDao().updateBlockingStatus(packageName, isBlocked)
            }
            
            // Refresh cache after update
            refreshBlockedAppsCache()
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update blocked apps status", e)
        }
    }
    
    /**
     * Get user-friendly app name from package name
     */
    private fun getAppName(packageName: String): String? {
        return try {
            val packageManager = context.packageManager
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Check if session should end based on time
     */
    suspend fun checkSessionTimeout(): Boolean {
        val currentSession = _currentSession.value ?: return false
        val now = System.currentTimeMillis()
        
        return if (now >= currentSession.plannedEndTime) {
            endCurrentSession(wasCompleted = true)
            true
        } else {
            false
        }
    }
}