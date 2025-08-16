package com.microapplab.blokr.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.microapplab.blokr.data.database.converters.ListConverters

/**
 * Room entity representing a focus session (both scheduled and quick block sessions)
 */
@Entity(tableName = "focus_sessions")
@TypeConverters(ListConverters::class)
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "start_time")
    val startTime: Long,
    
    @ColumnInfo(name = "planned_end_time")
    val plannedEndTime: Long,
    
    @ColumnInfo(name = "actual_end_time")
    val actualEndTime: Long? = null,
    
    @ColumnInfo(name = "apps_blocked")
    val appsBlocked: List<String>, // List of package names
    
    @ColumnInfo(name = "session_type")
    val sessionType: SessionType,
    
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    
    @ColumnInfo(name = "completion_rate")
    val completionRate: Float? = null, // 0.0 to 1.0
    
    @ColumnInfo(name = "schedule_id")
    val scheduleId: Long? = null, // Reference to BlockingScheduleEntity if from schedule
    
    @ColumnInfo(name = "interruption_count")
    val interruptionCount: Int = 0,
    
    @ColumnInfo(name = "notes")
    val notes: String? = null
)

/**
 * Types of focus sessions
 */
enum class SessionType {
    QUICK_BLOCK,    // Timer-based quick blocking
    SCHEDULED,      // From a blocking schedule
    MANUAL          // Manually started session
}