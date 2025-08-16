package com.microapplab.blokr.data.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity for storing daily app usage statistics
 */
@Entity(
    tableName = "app_usage_stats",
    indices = [
        Index(value = ["package_name", "date"], unique = true),
        Index(value = ["date"]),
        Index(value = ["total_time_ms"])
    ]
)
data class AppUsageStatsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "package_name")
    val packageName: String,
    
    @ColumnInfo(name = "app_name")
    val appName: String,
    
    @ColumnInfo(name = "date")
    val date: String, // YYYY-MM-DD format
    
    @ColumnInfo(name = "total_time_ms")
    val totalTimeMs: Long,
    
    @ColumnInfo(name = "launch_count")
    val launchCount: Int = 0,
    
    @ColumnInfo(name = "last_used_timestamp")
    val lastUsedTimestamp: Long,
    
    @ColumnInfo(name = "created_timestamp")
    val createdTimestamp: Long = System.currentTimeMillis()
)

/**
 * Entity for storing detailed usage sessions
 */
@Entity(
    tableName = "usage_sessions",
    indices = [
        Index(value = ["package_name"]),
        Index(value = ["start_time"]),
        Index(value = ["day_period"])
    ]
)
data class UsageSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "package_name")
    val packageName: String,
    
    @ColumnInfo(name = "app_name")
    val appName: String,
    
    @ColumnInfo(name = "start_time")
    val startTime: Long,
    
    @ColumnInfo(name = "end_time")
    val endTime: Long,
    
    @ColumnInfo(name = "duration_ms")
    val durationMs: Long,
    
    @ColumnInfo(name = "day_period")
    val dayPeriod: String, // 'morning', 'afternoon', 'evening', 'night'
    
    @ColumnInfo(name = "date")
    val date: String // YYYY-MM-DD format
)

/**
 * Entity for storing usage-based recommendations
 */
@Entity(
    tableName = "usage_recommendations",
    indices = [
        Index(value = ["package_name"]),
        Index(value = ["priority"]),
        Index(value = ["created_timestamp"])
    ]
)
data class UsageRecommendationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "package_name")
    val packageName: String,
    
    @ColumnInfo(name = "app_name")
    val appName: String,
    
    @ColumnInfo(name = "recommendation")
    val recommendation: String,
    
    @ColumnInfo(name = "reason")
    val reason: String,
    
    @ColumnInfo(name = "priority")
    val priority: String, // HIGH, MEDIUM, LOW
    
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    
    @ColumnInfo(name = "created_timestamp")
    val createdTimestamp: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "dismissed_timestamp")
    val dismissedTimestamp: Long? = null
)