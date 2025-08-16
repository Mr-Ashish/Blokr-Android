package com.microapplab.blokr.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data models for focus and blocking statistics
 */

@Parcelize
data class FocusSession(
    val sessionId: String,
    val startTime: Long,
    val endTime: Long?,
    val plannedDuration: Long, // In milliseconds
    val actualDuration: Long?, // In milliseconds
    val scheduleId: String?,
    val scheduleName: String,
    val blockedApps: List<String>,
    val blockAttempts: Int = 0,
    val sessionType: SessionType,
    val wasCompleted: Boolean,
    val interruptionReason: String? = null
) : Parcelable

@Parcelize
data class BlockingAttempt(
    val attemptId: String,
    val packageName: String,
    val appName: String,
    val attemptTime: Long,
    val sessionId: String?,
    val wasBlocked: Boolean,
    val blockDuration: Long? = null // How long the block screen was shown
) : Parcelable

@Parcelize
data class DailyStats(
    val date: String, // YYYY-MM-DD format
    val totalFocusTime: Long, // In milliseconds
    val completedSessions: Int,
    val totalSessions: Int,
    val blockAttempts: Int,
    val successfulBlocks: Int,
    val mostBlockedApp: String?,
    val longestFocusSession: Long,
    val focusScore: Float // 0.0 to 1.0 based on completion rate and block success
) : Parcelable

@Parcelize
data class WeeklyStats(
    val weekStart: String, // YYYY-MM-DD format (Monday)
    val totalFocusTime: Long,
    val averageDailyFocus: Long,
    val bestDay: String?,
    val completionRate: Float,
    val blockSuccessRate: Float,
    val dailyStats: List<DailyStats>
) : Parcelable

@Parcelize
data class AppBlockingStats(
    val packageName: String,
    val appName: String,
    val totalBlockAttempts: Int,
    val successfulBlocks: Int,
    val totalBlockedTime: Long, // Time spent showing block screens
    val averageAttemptTime: Long, // Average time of day when blocked
    val blockSuccessRate: Float
) : Parcelable

/**
 * Overall user statistics and insights
 */
@Parcelize
data class UserFocusInsights(
    val totalFocusSessions: Int,
    val totalFocusTime: Long,
    val averageSessionLength: Long,
    val currentStreak: Int, // Days with successful focus sessions
    val longestStreak: Int,
    val focusTimeThisWeek: Long,
    val focusTimeLastWeek: Long,
    val improvementPercentage: Float, // Week over week improvement
    val topDistractingApps: List<AppBlockingStats>,
    val bestFocusTimeOfDay: String, // "Morning", "Afternoon", "Evening"
    val focusGoalProgress: Float // Progress towards weekly focus goal (0.0 to 1.0)
) : Parcelable