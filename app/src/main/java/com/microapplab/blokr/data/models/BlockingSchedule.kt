package com.microapplab.blokr.data.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data model for blocking schedule configuration
 */
@Parcelize
data class BlockingSchedule(
    val id: String,
    val name: String,
    val isEnabled: Boolean = true,
    val startTime: String, // HH:MM format
    val endTime: String, // HH:MM format  
    val daysOfWeek: List<Int>, // 1=Monday, 7=Sunday
    val blockedApps: List<String>, // Package names
    val scheduleType: ScheduleType = ScheduleType.RECURRING,
    val createdAt: Long = System.currentTimeMillis(),
    val lastModified: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
enum class ScheduleType : Parcelable {
    RECURRING,  // Daily/weekly recurring schedule
    ONE_TIME,   // Single use schedule
    QUICK_BLOCK // Temporary quick block with timer
}

/**
 * Active blocking session data
 */
@Parcelize
data class ActiveBlockingSession(
    val sessionId: String,
    val scheduleId: String?,
    val scheduleName: String,
    val startTime: Long,
    val endTime: Long,
    val blockedApps: List<String>,
    val sessionType: SessionType
) : Parcelable

@Parcelize
enum class SessionType : Parcelable {
    SCHEDULED,   // From a recurring schedule
    QUICK_BLOCK, // From quick block mode
    MANUAL       // Manually started
}

/**
 * Quick block mode configuration
 */
@Parcelize
data class QuickBlockConfig(
    val durationMinutes: Int,
    val blockedApps: List<String>,
    val blockMessage: String = "Focus time! You've got this! 🎯"
) : Parcelable