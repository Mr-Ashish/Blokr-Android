package com.microapplab.blokr.domain.models

/**
 * Domain model representing a blocking schedule
 */
data class BlockingSchedule(
    val id: Long = 0,
    val name: String,
    val daysOfWeek: List<Int>, // 0 = Sunday, 1 = Monday, etc.
    val startTime: String, // Format: "HH:mm"
    val endTime: String, // Format: "HH:mm"
    val blockedApps: List<String>, // List of package names
    val isActive: Boolean = true,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val description: String? = null
) {
    /**
     * Check if this schedule should be active for the given day and time
     */
    fun isActiveForTime(dayOfWeek: Int, currentTime: String): Boolean {
        if (!isActive || !daysOfWeek.contains(dayOfWeek)) {
            return false
        }
        
        return isTimeInRange(currentTime, startTime, endTime)
    }
    
    /**
     * Check if current time is within the schedule range
     */
    private fun isTimeInRange(current: String, start: String, end: String): Boolean {
        val currentMinutes = timeToMinutes(current)
        val startMinutes = timeToMinutes(start)
        val endMinutes = timeToMinutes(end)
        
        return if (startMinutes <= endMinutes) {
            // Same day range (e.g., 09:00 to 17:00)
            currentMinutes in startMinutes..endMinutes
        } else {
            // Overnight range (e.g., 22:00 to 06:00)
            currentMinutes >= startMinutes || currentMinutes <= endMinutes
        }
    }
    
    /**
     * Convert time string "HH:mm" to minutes since midnight
     */
    private fun timeToMinutes(time: String): Int {
        val parts = time.split(":")
        return parts[0].toInt() * 60 + parts[1].toInt()
    }
}