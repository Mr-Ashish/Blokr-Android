package com.microapplab.blokr.data.models

/**
 * Data class representing app usage information
 */
data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val totalTimeInForeground: Long, // in milliseconds
    val lastTimeUsed: Long, // timestamp
    val firstTimeStamp: Long, // timestamp
    val lastTimeStamp: Long, // timestamp
    val isProblematic: Boolean = false // determined by usage patterns
)

/**
 * Enum representing usage trends
 */
enum class UsageTrend {
    SIGNIFICANTLY_INCREASED,
    INCREASED,
    STABLE,
    SLIGHTLY_DECREASED,
    DECREASED
}

/**
 * Data class for usage recommendations
 */
data class UsageRecommendation(
    val packageName: String,
    val appName: String,
    val recommendation: String,
    val reason: String,
    val priority: RecommendationPriority
)

enum class RecommendationPriority {
    HIGH,
    MEDIUM,
    LOW
}

/**
 * Data class for daily usage statistics
 */
data class DailyUsageStats(
    val date: String, // YYYY-MM-DD format
    val totalFocusTime: Long, // time spent in focus sessions
    val totalDistractionTime: Long, // time spent in blocked apps
    val mostUsedApp: AppUsageInfo?,
    val sessionsCompleted: Int,
    val blockedAttempts: Int
)

/**
 * Data class for weekly usage summary
 */
data class WeeklyUsageStats(
    val weekStartDate: String,
    val totalFocusTime: Long,
    val totalDistractionTime: Long,
    val dailyStats: List<DailyUsageStats>,
    val topDistractingApps: List<AppUsageInfo>,
    val focusStreak: Int,
    val averageSessionDuration: Long
)