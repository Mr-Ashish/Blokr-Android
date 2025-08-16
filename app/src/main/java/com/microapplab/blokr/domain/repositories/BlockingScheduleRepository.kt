package com.microapplab.blokr.domain.repositories

import com.microapplab.blokr.domain.models.BlockingSchedule
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for blocking schedules management
 */
interface BlockingScheduleRepository {
    
    fun getAllSchedules(): Flow<List<BlockingSchedule>>
    
    fun getActiveSchedules(): Flow<List<BlockingSchedule>>
    
    suspend fun getScheduleById(scheduleId: Long): BlockingSchedule?
    
    suspend fun getActiveSchedulesForDay(dayOfWeek: Int): List<BlockingSchedule>
    
    suspend fun addSchedule(schedule: BlockingSchedule): Long
    
    suspend fun updateSchedule(schedule: BlockingSchedule)
    
    suspend fun updateScheduleStatus(scheduleId: Long, isActive: Boolean)
    
    suspend fun removeSchedule(scheduleId: Long)
    
    suspend fun clearAllSchedules()
    
    suspend fun getActiveSchedulesCount(): Int
}