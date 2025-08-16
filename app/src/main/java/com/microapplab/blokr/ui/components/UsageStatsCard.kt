package com.microapplab.blokr.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.microapplab.blokr.data.models.AppUsageInfo
import com.microapplab.blokr.data.models.UsageTrend
import com.microapplab.blokr.ui.theme.BlokrTheme
import java.util.concurrent.TimeUnit

/**
 * Card component showing app usage statistics
 */
@Composable
fun UsageStatsCard(
    appUsageInfo: AppUsageInfo,
    trend: UsageTrend = UsageTrend.STABLE,
    percentageChange: Int = 0,
    isProblematic: Boolean = false,
    onAppClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isProblematic -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // App name and warning icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isProblematic) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "High Usage Warning",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    Text(
                        text = appUsageInfo.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isProblematic) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                
                // Trend indicator - TODO: Fix icon imports
                // TrendIndicator(
                //     trend = trend,
                //     percentageChange = percentageChange
                // )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Usage time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = formatUsageTime(appUsageInfo.totalTimeInForeground),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isProblematic) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    Text(
                        text = "screen time today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                if (isProblematic) {
                    Surface(
                        color = MaterialTheme.colorScheme.error,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "HIGH USAGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            if (percentageChange != 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${if (percentageChange > 0) "+" else ""}$percentageChange% vs yesterday",
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        percentageChange > 20 -> MaterialTheme.colorScheme.error
                        percentageChange > 0 -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            }
        }
    }
}

/**
 * Trend indicator component showing usage direction - TODO: Fix icon imports
 */
/*
@Composable
private fun TrendIndicator(
    trend: UsageTrend,
    percentageChange: Int,
    modifier: Modifier = Modifier
) {
    // Temporarily disabled due to icon import issues
    Text(
        text = "${if (percentageChange > 0) "+" else ""}$percentageChange%",
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
    )
}
*/

/**
 * Weekly summary card component
 */
@Composable
fun WeeklySummaryCard(
    totalFocusTime: Long,
    totalDistractionTime: Long,
    sessionsCompleted: Int,
    focusStreak: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "This Week",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = formatUsageTime(totalFocusTime),
                    label = "Focused",
                    color = MaterialTheme.colorScheme.primary
                )
                
                StatItem(
                    value = sessionsCompleted.toString(),
                    label = "Sessions",
                    color = MaterialTheme.colorScheme.secondary
                )
                
                StatItem(
                    value = "$focusStreak days",
                    label = "Streak",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            
            if (totalDistractionTime > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                
                // Focus vs Distraction ratio
                val totalTime = totalFocusTime + totalDistractionTime
                val focusPercentage = if (totalTime > 0) {
                    (totalFocusTime * 100 / totalTime).toInt()
                } else 0
                
                LinearProgressIndicator(
                    progress = focusPercentage / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.errorContainer
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "$focusPercentage% focused time",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

/**
 * Individual stat item component
 */
@Composable
private fun StatItem(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

/**
 * Format usage time from milliseconds to human-readable string
 */
private fun formatUsageTime(milliseconds: Long): String {
    val hours = TimeUnit.MILLISECONDS.toHours(milliseconds)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60
    
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "< 1m"
    }
}

@Preview(showBackground = true)
@Composable
fun UsageStatsCardPreview() {
    BlokrTheme {
        UsageStatsCard(
            appUsageInfo = AppUsageInfo(
                packageName = "com.instagram.android",
                appName = "Instagram",
                totalTimeInForeground = TimeUnit.HOURS.toMillis(2) + TimeUnit.MINUTES.toMillis(34),
                lastTimeUsed = System.currentTimeMillis(),
                firstTimeStamp = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(8),
                lastTimeStamp = System.currentTimeMillis(),
                isProblematic = true
            ),
            trend = UsageTrend.INCREASED,
            percentageChange = 23,
            isProblematic = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WeeklySummaryCardPreview() {
    BlokrTheme {
        WeeklySummaryCard(
            totalFocusTime = TimeUnit.HOURS.toMillis(15) + TimeUnit.MINUTES.toMillis(30),
            totalDistractionTime = TimeUnit.HOURS.toMillis(8) + TimeUnit.MINUTES.toMillis(45),
            sessionsCompleted = 12,
            focusStreak = 5
        )
    }
}