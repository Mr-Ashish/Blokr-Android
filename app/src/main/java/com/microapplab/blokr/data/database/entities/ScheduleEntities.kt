package com.microapplab.blokr.data.database.entities

import androidx.room.TypeConverter
import com.microapplab.blokr.data.models.ScheduleType

/**
 * Room entity for blocking attempts
 */
@androidx.room.Entity(tableName = "blocking_attempts")
data class BlockingAttemptEntity(
    @androidx.room.PrimaryKey
    @androidx.room.ColumnInfo(name = "attempt_id")
    val attemptId: String,
    
    @androidx.room.ColumnInfo(name = "package_name")
    val packageName: String,
    
    @androidx.room.ColumnInfo(name = "app_name")
    val appName: String,
    
    @androidx.room.ColumnInfo(name = "attempt_time")
    val attemptTime: Long,
    
    @androidx.room.ColumnInfo(name = "session_id")
    val sessionId: String?,
    
    @androidx.room.ColumnInfo(name = "was_blocked")
    val wasBlocked: Boolean,
    
    @androidx.room.ColumnInfo(name = "block_duration")
    val blockDuration: Long?
)

/**
 * Type converters for complex data types
 */
class ScheduleTypeConverters {
    
    @TypeConverter
    fun fromScheduleType(type: ScheduleType): String {
        return type.name
    }
    
    @TypeConverter
    fun toScheduleType(typeString: String): ScheduleType {
        return ScheduleType.valueOf(typeString)
    }
    
}