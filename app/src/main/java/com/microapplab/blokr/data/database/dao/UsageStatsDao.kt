package com.microapplab.blokr.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.microapplab.blokr.data.database.entities.AppUsageStatsEntity
import com.microapplab.blokr.data.database.entities.UsageRecommendationEntity
import com.microapplab.blokr.data.database.entities.UsageSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for accessing usage statistics data
 */
@Dao
interface UsageStatsDao {
    
    // App Usage Stats
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageStats(stats: AppUsageStatsEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageStatsList(statsList: List<AppUsageStatsEntity>)
    
    @Query("""
        SELECT * FROM app_usage_stats 
        WHERE date = :date 
        ORDER BY total_time_ms DESC
    """)
    fun getUsageStatsForDate(date: String): Flow<List<AppUsageStatsEntity>>
    
    @Query("""
        SELECT * FROM app_usage_stats 
        WHERE date = :date 
        ORDER BY total_time_ms DESC 
        LIMIT :limit
    """)
    suspend fun getTopUsageStatsForDate(date: String, limit: Int): List<AppUsageStatsEntity>
    
    @Query("""
        SELECT * FROM app_usage_stats 
        WHERE package_name = :packageName 
        AND date BETWEEN :startDate AND :endDate
        ORDER BY date DESC
    """)
    suspend fun getUsageStatsForApp(
        packageName: String, 
        startDate: String, 
        endDate: String
    ): List<AppUsageStatsEntity>
    
    @Query("""
        SELECT * FROM app_usage_stats 
        WHERE date BETWEEN :startDate AND :endDate
        ORDER BY total_time_ms DESC
    """)
    suspend fun getUsageStatsInRange(
        startDate: String, 
        endDate: String
    ): List<AppUsageStatsEntity>
    
    @Query("""
        SELECT SUM(total_time_ms) FROM app_usage_stats 
        WHERE date = :date
    """)
    suspend fun getTotalUsageTimeForDate(date: String): Long?
    
    @Query("""
        SELECT SUM(total_time_ms) FROM app_usage_stats 
        WHERE date BETWEEN :startDate AND :endDate
    """)
    suspend fun getTotalUsageTimeInRange(startDate: String, endDate: String): Long?
    
    @Query("""
        SELECT package_name, app_name, SUM(total_time_ms) as total_time 
        FROM app_usage_stats 
        WHERE date BETWEEN :startDate AND :endDate
        GROUP BY package_name 
        ORDER BY total_time DESC 
        LIMIT :limit
    """)
    suspend fun getTopUsedAppsInRange(
        startDate: String, 
        endDate: String, 
        limit: Int
    ): List<TopUsedAppResult>
    
    // Usage Sessions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageSession(session: UsageSessionEntity)
    
    @Query("""
        SELECT * FROM usage_sessions 
        WHERE date = :date 
        ORDER BY start_time DESC
    """)
    suspend fun getUsageSessionsForDate(date: String): List<UsageSessionEntity>
    
    @Query("""
        SELECT * FROM usage_sessions 
        WHERE package_name = :packageName 
        AND date BETWEEN :startDate AND :endDate
        ORDER BY start_time DESC
    """)
    suspend fun getUsageSessionsForApp(
        packageName: String,
        startDate: String,
        endDate: String
    ): List<UsageSessionEntity>
    
    @Query("""
        SELECT day_period, AVG(duration_ms) as avg_duration
        FROM usage_sessions 
        WHERE package_name = :packageName
        AND date BETWEEN :startDate AND :endDate
        GROUP BY day_period
    """)
    suspend fun getUsagePatternsByPeriod(
        packageName: String,
        startDate: String,
        endDate: String
    ): List<UsagePatternResult>
    
    // Recommendations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendation(recommendation: UsageRecommendationEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<UsageRecommendationEntity>)
    
    @Query("""
        SELECT * FROM usage_recommendations 
        WHERE is_active = 1 
        ORDER BY 
            CASE priority 
                WHEN 'HIGH' THEN 1 
                WHEN 'MEDIUM' THEN 2 
                WHEN 'LOW' THEN 3 
                ELSE 4 
            END,
            created_timestamp DESC
    """)
    fun getActiveRecommendations(): Flow<List<UsageRecommendationEntity>>
    
    @Query("""
        UPDATE usage_recommendations 
        SET is_active = 0, dismissed_timestamp = :timestamp 
        WHERE id = :recommendationId
    """)
    suspend fun dismissRecommendation(recommendationId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("""
        DELETE FROM usage_recommendations 
        WHERE package_name = :packageName
    """)
    suspend fun deleteRecommendationsForApp(packageName: String)
    
    // Cleanup old data
    @Query("""
        DELETE FROM app_usage_stats 
        WHERE date < :cutoffDate
    """)
    suspend fun deleteOldUsageStats(cutoffDate: String)
    
    @Query("""
        DELETE FROM usage_sessions 
        WHERE date < :cutoffDate
    """)
    suspend fun deleteOldUsageSessions(cutoffDate: String)
    
    @Query("""
        DELETE FROM usage_recommendations 
        WHERE created_timestamp < :cutoffTimestamp
    """)
    suspend fun deleteOldRecommendations(cutoffTimestamp: Long)
}

/**
 * Result class for top used apps query
 */
data class TopUsedAppResult(
    val package_name: String,
    val app_name: String,
    val total_time: Long
)

/**
 * Result class for usage patterns query
 */
data class UsagePatternResult(
    val day_period: String,
    val avg_duration: Double
)