package com.microapplab.blokr.data.database.dao

import androidx.room.*
import com.microapplab.blokr.data.database.entities.BlockingScheduleEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for BlockingScheduleEntity
 */
@Dao
interface BlockingScheduleDao {
    
    @Query("SELECT * FROM blocking_schedules ORDER BY name ASC")
    fun getAllSchedulesFlow(): Flow<List<BlockingScheduleEntity>>
    
    @Query("SELECT * FROM blocking_schedules WHERE is_active = 1 ORDER BY name ASC")
    fun getActiveSchedulesFlow(): Flow<List<BlockingScheduleEntity>>
    
    @Query("SELECT * FROM blocking_schedules WHERE id = :scheduleId")
    suspend fun getScheduleById(scheduleId: Long): BlockingScheduleEntity?
    
    @Query("SELECT * FROM blocking_schedules WHERE is_active = 1")
    suspend fun getActiveSchedules(): List<BlockingScheduleEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: BlockingScheduleEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedules(schedules: List<BlockingScheduleEntity>)
    
    @Update
    suspend fun updateSchedule(schedule: BlockingScheduleEntity)
    
    @Query("UPDATE blocking_schedules SET is_active = :isActive WHERE id = :scheduleId")
    suspend fun updateScheduleStatus(scheduleId: Long, isActive: Boolean)
    
    @Delete
    suspend fun deleteSchedule(schedule: BlockingScheduleEntity)
    
    @Query("DELETE FROM blocking_schedules WHERE id = :scheduleId")
    suspend fun deleteScheduleById(scheduleId: Long)
    
    @Query("DELETE FROM blocking_schedules")
    suspend fun deleteAllSchedules()
    
    @Query("SELECT COUNT(*) FROM blocking_schedules WHERE is_active = 1")
    suspend fun getActiveSchedulesCount(): Int
    
    /**
     * Get schedules that should be active for the given day of week and current time
     */
    @Query("""
        SELECT * FROM blocking_schedules 
        WHERE is_active = 1 
        AND days_of_week LIKE '%' || :dayOfWeek || '%'
        ORDER BY start_time ASC
    """)
    suspend fun getSchedulesForDay(dayOfWeek: Int): List<BlockingScheduleEntity>
}