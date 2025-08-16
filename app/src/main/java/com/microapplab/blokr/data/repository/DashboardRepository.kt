package com.microapplab.blokr.data.repository

import android.content.Context
import com.microapplab.blokr.core.engine.BlockingEngine
import com.microapplab.blokr.core.utils.UsageStatsCollector
import com.microapplab.blokr.data.database.BlokrDatabase
import com.microapplab.blokr.data.database.entities.FocusSessionEntity
import com.microapplab.blokr.data.models.AppUsageInfo
import com.microapplab.blokr.data.models.UsageTrend
import com.microapplab.blokr.ui.viewmodels.DashboardStatistics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

/**
 * Repository for Dashboard data operations
 */
class DashboardRepository(
    private val database: BlokrDatabase,
    private val context: Context
) {
    
    private val usageStatsCollector by lazy {
        UsageStatsCollector(context)
    }
    
    /**
     * Check if blocking is currently active
     */
    fun isBlockingActive(): Flow<Boolean> {
        return BlockingEngine.getInstance(context).isBlockingActive
    }
    
    /**
     * Get current blocking session
     */
    fun getCurrentSession(): Flow<FocusSessionEntity?> {
        return BlockingEngine.getInstance(context).currentSession
    }
    
    /**
     * Get dashboard statistics
     */
    suspend fun getDashboardStatistics(): DashboardStatistics {
        val todayStart = getTodayStartTimestamp()
        val weekStart = getWeekStartTimestamp()
        
        // Get statistics from database
        val blockedAttemptsToday = getBlockedAttemptsToday(todayStart)
        val focusTimeToday = getFocusTimeToday(todayStart)
        val currentStreak = getCurrentStreak()
        val totalSessionsThisWeek = getTotalSessionsThisWeek(weekStart)
        val averageSessionDuration = getAverageSessionDuration(weekStart)
        
        return DashboardStatistics(
            blockedAttemptsToday = blockedAttemptsToday,
            focusTimeToday = focusTimeToday,
            currentStreak = currentStreak,
            totalSessionsThisWeek = totalSessionsThisWeek,
            averageSessionDuration = averageSessionDuration
        )
    }
    
    /**
     * Start a quick block session with default blocked apps
     */
    suspend fun startQuickBlockSession(durationMinutes: Int): Boolean {
        // Get currently blocked apps
        val blockedApps = database.blockedAppDao().getBlockedPackageNames()
        
        // If no apps are selected, provide common social media apps as fallback for demo
        val appsToBlock = if (blockedApps.isEmpty()) {
            listOf(
                "com.instagram.android",
                "com.twitter.android", 
                "com.tiktok",
                "com.facebook.katana",
                "com.snapchat.android"
            )
        } else {
            blockedApps
        }
        
        return BlockingEngine.getInstance(context).startQuickBlockSession(
            blockedApps = appsToBlock,
            durationMinutes = durationMinutes,
            sessionName = "Quick Block ($durationMinutes min)"
        )
    }
    
    /**
     * Stop the current blocking session
     */
    suspend fun stopCurrentSession(): Boolean {
        return BlockingEngine.getInstance(context).endCurrentSession(wasCompleted = false)
    }
    
    /**
     * Get most used apps with their usage trends
     */
    suspend fun getMostUsedAppsWithTrends(limit: Int = 5): List<Triple<AppUsageInfo, UsageTrend, Int>> {
        return try {
            usageStatsCollector.getMostUsedAppsWithTrends(limit)
        } catch (e: Exception) {
            // Return empty list if there's an error
            emptyList()
        }
    }
    
    /**
     * Get blocked attempts count for today
     */
    private suspend fun getBlockedAttemptsToday(todayStart: Long): Int {
        return try {
            // For now, return a placeholder value
            // This would be implemented with the BlockingAttemptEntity once we add that DAO method
            0
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Get total focus time for today
     */
    private suspend fun getFocusTimeToday(todayStart: Long): Long {
        return try {
            val now = System.currentTimeMillis()
            database.focusSessionDao().getTotalFocusTimeSince(todayStart) ?: 0L
        } catch (e: Exception) {
            0L
        }
    }
    
    /**
     * Get current streak of consecutive days with focus sessions
     */
    private suspend fun getCurrentStreak(): Int {
        return try {
            // This would require a more complex query to calculate consecutive days
            // For now, return a placeholder
            val recentSessions = database.focusSessionDao().getCompletedSessionsCount()
            if (recentSessions > 0) 1 else 0
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Get total sessions count for this week
     */
    private suspend fun getTotalSessionsThisWeek(weekStart: Long): Int {
        return try {
            database.focusSessionDao().getCompletedSessionsCountSince(weekStart)
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * Get average session duration for this week
     */
    private suspend fun getAverageSessionDuration(weekStart: Long): Long {
        return try {
            val totalTime = database.focusSessionDao().getTotalFocusTimeSince(weekStart) ?: 0L
            val sessionCount = database.focusSessionDao().getCompletedSessionsCountSince(weekStart)
            
            if (sessionCount > 0) totalTime / sessionCount else 0L
        } catch (e: Exception) {
            0L
        }
    }
    
    /**
     * Get timestamp for start of today (00:00:00)
     */
    private fun getTodayStartTimestamp(): Long {
        val now = System.currentTimeMillis()
        val todayStart = now - (now % TimeUnit.DAYS.toMillis(1))
        return todayStart
    }
    
    /**
     * Get timestamp for start of this week (Monday 00:00:00)
     */
    private fun getWeekStartTimestamp(): Long {
        val now = System.currentTimeMillis()
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = now
        
        // Set to Monday of current week
        calendar.set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        
        return calendar.timeInMillis
    }
}