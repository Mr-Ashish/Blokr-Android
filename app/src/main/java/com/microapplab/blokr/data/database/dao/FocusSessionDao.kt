package com.microapplab.blokr.data.database.dao

import androidx.room.*
import com.microapplab.blokr.data.database.entities.FocusSessionEntity
import com.microapplab.blokr.data.database.entities.SessionType
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for FocusSessionEntity
 */
@Dao
interface FocusSessionDao {
    
    @Query("SELECT * FROM focus_sessions ORDER BY start_time DESC")
    fun getAllSessionsFlow(): Flow<List<FocusSessionEntity>>
    
    @Query("SELECT * FROM focus_sessions WHERE start_time >= :startTime ORDER BY start_time DESC")
    fun getSessionsSinceFlow(startTime: Long): Flow<List<FocusSessionEntity>>
    
    @Query("SELECT * FROM focus_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): FocusSessionEntity?
    
    @Query("SELECT * FROM focus_sessions WHERE is_completed = 0 ORDER BY start_time DESC LIMIT 1")
    suspend fun getCurrentActiveSession(): FocusSessionEntity?
    
    @Query("SELECT * FROM focus_sessions WHERE session_type = :sessionType ORDER BY start_time DESC")
    suspend fun getSessionsByType(sessionType: SessionType): List<FocusSessionEntity>
    
    @Query("SELECT * FROM focus_sessions WHERE schedule_id = :scheduleId ORDER BY start_time DESC")
    suspend fun getSessionsByScheduleId(scheduleId: Long): List<FocusSessionEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<FocusSessionEntity>)
    
    @Update
    suspend fun updateSession(session: FocusSessionEntity)
    
    @Query("UPDATE focus_sessions SET is_completed = 1, actual_end_time = :endTime WHERE id = :sessionId")
    suspend fun completeSession(sessionId: Long, endTime: Long)
    
    @Query("UPDATE focus_sessions SET interruption_count = interruption_count + 1 WHERE id = :sessionId")
    suspend fun incrementInterruptionCount(sessionId: Long)
    
    @Delete
    suspend fun deleteSession(session: FocusSessionEntity)
    
    @Query("DELETE FROM focus_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: Long)
    
    @Query("DELETE FROM focus_sessions WHERE start_time < :beforeTime")
    suspend fun deleteSessionsOlderThan(beforeTime: Long)
    
    @Query("DELETE FROM focus_sessions")
    suspend fun deleteAllSessions()
    
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE is_completed = 1")
    suspend fun getCompletedSessionsCount(): Int
    
    @Query("SELECT COUNT(*) FROM focus_sessions WHERE start_time >= :startTime AND is_completed = 1")
    suspend fun getCompletedSessionsCountSince(startTime: Long): Int
    
    @Query("SELECT SUM(actual_end_time - start_time) FROM focus_sessions WHERE is_completed = 1 AND start_time >= :startTime")
    suspend fun getTotalFocusTimeSince(startTime: Long): Long?
}