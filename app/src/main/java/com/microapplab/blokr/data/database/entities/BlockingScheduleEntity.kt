package com.microapplab.blokr.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.microapplab.blokr.data.database.converters.ListConverters

/**
 * Room entity representing a blocking schedule
 */
@Entity(tableName = "blocking_schedules")
@TypeConverters(ListConverters::class)
data class BlockingScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "days_of_week")
    val daysOfWeek: List<Int>, // 0 = Sunday, 1 = Monday, etc.
    
    @ColumnInfo(name = "start_time")
    val startTime: String, // Format: "HH:mm"
    
    @ColumnInfo(name = "end_time")
    val endTime: String, // Format: "HH:mm"
    
    @ColumnInfo(name = "blocked_apps")
    val blockedApps: List<String>, // List of package names
    
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    
    @ColumnInfo(name = "created_timestamp")
    val createdTimestamp: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "description")
    val description: String? = null
)