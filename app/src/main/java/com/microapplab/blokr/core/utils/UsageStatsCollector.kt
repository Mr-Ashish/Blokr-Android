package com.microapplab.blokr.core.utils

import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import com.microapplab.blokr.core.permissions.PermissionManager
import com.microapplab.blokr.data.models.AppUsageInfo
import com.microapplab.blokr.data.models.UsageTrend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Collects app usage statistics using Android's UsageStatsManager
 * Requires USAGE_STATS permission to be granted by user
 */
@Singleton
class UsageStatsCollector @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "UsageStatsCollector"
    }
    
    private val usageStatsManager: UsageStatsManager? by lazy {
        context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
    }
    
    private val packageManager: PackageManager by lazy {
        context.packageManager
    }
    
    private val permissionManager: PermissionManager by lazy {
        PermissionManager(context)
    }
    
    /**
     * Get app usage statistics for today
     */
    suspend fun getTodayUsageStats(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()
        
        val realStats = getUsageStats(startTime, endTime)
        
        // Only return real data if permission is granted
        return@withContext if (permissionManager.hasUsageStatsPermission()) {
            realStats.map { appUsage ->
                appUsage.copy(isProblematic = determineIfProblematic(appUsage.totalTimeInForeground))
            }
        } else {
            emptyList() // No data when permission not granted
        }
    }
    
    /**
     * Get app usage statistics for the past week
     */
    suspend fun getWeeklyUsageStats(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.DAYS.toMillis(7)
        
        val realStats = getUsageStats(startTime, endTime)
        
        return@withContext if (permissionManager.hasUsageStatsPermission()) {
            realStats.map { appUsage ->
                appUsage.copy(isProblematic = determineIfProblematic(appUsage.totalTimeInForeground))
            }
        } else {
            emptyList() // No data when permission not granted
        }
    }
    
    /**
     * Get usage statistics for a specific time range
     */
    private fun getUsageStats(startTime: Long, endTime: Long): List<AppUsageInfo> {
        if (usageStatsManager == null) {
            Log.w(TAG, "UsageStatsManager not available")
            return emptyList()
        }
        
        try {
            val usageStats = usageStatsManager!!.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startTime,
                endTime
            )
            
            return usageStats
                .filter { it.totalTimeInForeground > 0 }
                .mapNotNull { usageStats ->
                    try {
                        val appName = getAppName(usageStats.packageName)
                        if (appName != null && !isSystemApp(usageStats.packageName)) {
                            AppUsageInfo(
                                packageName = usageStats.packageName,
                                appName = appName,
                                totalTimeInForeground = usageStats.totalTimeInForeground,
                                lastTimeUsed = usageStats.lastTimeUsed,
                                firstTimeStamp = usageStats.firstTimeStamp,
                                lastTimeStamp = usageStats.lastTimeStamp
                            )
                        } else null
                    } catch (e: Exception) {
                        Log.w(TAG, "Error processing usage stats for ${usageStats.packageName}", e)
                        null
                    }
                }
                .sortedByDescending { it.totalTimeInForeground }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting usage stats", e)
            return emptyList()
        }
    }
    
    /**
     * Get the most used apps over a time period
     */
    suspend fun getMostUsedApps(count: Int = 5): List<AppUsageInfo> {
        return getTodayUsageStats().take(count)
    }
    
    /**
     * Get usage trend for a specific app (comparing today vs yesterday)
     */
    suspend fun getUsageTrend(packageName: String): UsageTrend = withContext(Dispatchers.IO) {
        val todayStats = getTodayUsageStats().find { it.packageName == packageName }
        val yesterdayStats = getYesterdayUsageStats().find { it.packageName == packageName }
        
        val todayTime = todayStats?.totalTimeInForeground ?: 0L
        val yesterdayTime = yesterdayStats?.totalTimeInForeground ?: 0L
        
        return@withContext when {
            yesterdayTime == 0L && todayTime > 0L -> UsageTrend.INCREASED
            todayTime > yesterdayTime * 1.2 -> UsageTrend.SIGNIFICANTLY_INCREASED
            todayTime > yesterdayTime -> UsageTrend.INCREASED
            todayTime < yesterdayTime * 0.8 -> UsageTrend.DECREASED
            todayTime < yesterdayTime -> UsageTrend.SLIGHTLY_DECREASED
            else -> UsageTrend.STABLE
        }
    }
    
    /**
     * Get yesterday's usage statistics for comparison
     */
    private suspend fun getYesterdayUsageStats(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endTime = calendar.timeInMillis
        
        val realStats = getUsageStats(startTime, endTime)
        
        return@withContext if (permissionManager.hasUsageStatsPermission()) {
            realStats.map { appUsage ->
                appUsage.copy(isProblematic = determineIfProblematic(appUsage.totalTimeInForeground))
            }
        } else {
            emptyList() // No data when permission not granted
        }
    }
    
    /**
     * Check if usage stats permission is granted
     */
    fun isUsageStatsPermissionGranted(): Boolean {
        if (usageStatsManager == null) return false
        
        val endTime = System.currentTimeMillis()
        val startTime = endTime - TimeUnit.MINUTES.toMillis(1)
        
        val usageStats = usageStatsManager!!.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            startTime,
            endTime
        )
        
        return usageStats.isNotEmpty()
    }
    
    /**
     * Get user-friendly app name from package name
     */
    private fun getAppName(packageName: String): String? {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }
    
    /**
     * Check if the app is a system app that should be filtered out
     */
    private fun isSystemApp(packageName: String): Boolean {
        return packageName.startsWith("com.android.") ||
                packageName.startsWith("android.") ||
                packageName == "com.google.android.googlequicksearchbox" ||
                packageName.contains("launcher") ||
                packageName.contains("systemui") ||
                packageName == context.packageName // Exclude our own app
    }
    
    /**
     * Get formatted usage time string
     */
    fun formatUsageTime(milliseconds: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(milliseconds)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60
        
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "< 1m"
        }
    }
    
    /**
     * Calculate percentage change between two values
     */
    fun calculatePercentageChange(current: Long, previous: Long): Int {
        if (previous == 0L) return if (current > 0) 100 else 0
        return (((current - previous).toDouble() / previous) * 100).toInt()
    }
    
    /**
     * Determine if an app usage is problematic based on time spent
     */
    private fun determineIfProblematic(totalTimeMs: Long): Boolean {
        val hours = TimeUnit.MILLISECONDS.toHours(totalTimeMs)
        // Consider problematic if more than 2 hours per day
        return hours >= 2
    }
    
    /**
     * Get most used apps with their trends for dashboard display
     */
    suspend fun getMostUsedAppsWithTrends(limit: Int = 5): List<Triple<AppUsageInfo, UsageTrend, Int>> = 
        withContext(Dispatchers.IO) {
            val todayUsage = getTodayUsageStats()
            
            return@withContext todayUsage
                .take(limit)
                .map { appUsage ->
                    val trend = getUsageTrend(appUsage.packageName)
                    val yesterdayUsage = getYesterdayUsageStats().find { it.packageName == appUsage.packageName }
                    val percentageChange = calculatePercentageChange(
                        appUsage.totalTimeInForeground,
                        yesterdayUsage?.totalTimeInForeground ?: 0L
                    )
                    Triple(appUsage, trend, percentageChange)
                }
        }
    
}