package com.microapplab.blokr.domain.repositories

import com.microapplab.blokr.domain.models.FocusSession
import com.microapplab.blokr.domain.models.SessionType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for focus sessions management
 */
interface FocusSessionRepository {
    
    fun getAllSessions(): Flow<List<FocusSession>>
    
    fun getSessionsSince(startTime: Long): Flow<List<FocusSession>>
    
    suspend fun getSessionById(sessionId: Long): FocusSession?
    
    suspend fun getCurrentActiveSession(): FocusSession?
    
    suspend fun getSessionsByType(sessionType: SessionType): List<FocusSession>
    
    suspend fun startSession(session: FocusSession): Long
    
    suspend fun updateSession(session: FocusSession)
    
    suspend fun completeSession(sessionId: Long, endTime: Long)
    
    suspend fun incrementInterruptionCount(sessionId: Long)
    
    suspend fun removeSession(sessionId: Long)
    
    suspend fun removeOldSessions(beforeTime: Long)
    
    suspend fun clearAllSessions()
    
    suspend fun getCompletedSessionsCount(): Int
    
    suspend fun getCompletedSessionsCountSince(startTime: Long): Int
    
    suspend fun getTotalFocusTimeSince(startTime: Long): Long
}