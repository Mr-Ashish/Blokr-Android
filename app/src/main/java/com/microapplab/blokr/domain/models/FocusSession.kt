package com.microapplab.blokr.domain.models

/**
 * Domain model representing a focus session
 */
data class FocusSession(
    val id: Long = 0,
    val startTime: Long,
    val plannedEndTime: Long,
    val actualEndTime: Long? = null,
    val appsBlocked: List<String>,
    val sessionType: SessionType,
    val isCompleted: Boolean = false,
    val completionRate: Float? = null, // 0.0 to 1.0
    val scheduleId: Long? = null,
    val interruptionCount: Int = 0,
    val notes: String? = null
) {
    /**
     * Get the planned duration in milliseconds
     */
    val plannedDuration: Long
        get() = plannedEndTime - startTime
    
    /**
     * Get the actual duration in milliseconds (null if not completed)
     */
    val actualDuration: Long?
        get() = actualEndTime?.let { it - startTime }
    
    /**
     * Check if the session is currently active
     */
    val isActive: Boolean
        get() = !isCompleted && actualEndTime == null
    
    /**
     * Calculate completion rate based on planned vs actual duration
     */
    fun calculateCompletionRate(): Float {
        return actualDuration?.let { actual ->
            (actual.toFloat() / plannedDuration.toFloat()).coerceIn(0f, 1f)
        } ?: 0f
    }
}

/**
 * Types of focus sessions
 */
enum class SessionType {
    QUICK_BLOCK,    // Timer-based quick blocking
    SCHEDULED,      // From a blocking schedule
    MANUAL          // Manually started session
}