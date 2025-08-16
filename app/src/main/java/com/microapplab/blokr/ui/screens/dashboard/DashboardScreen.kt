package com.microapplab.blokr.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.microapplab.blokr.core.engine.BlockingEngine
import com.microapplab.blokr.core.permissions.PermissionManager
import com.microapplab.blokr.core.refresh.DataRefreshManager
import com.microapplab.blokr.core.utils.UsageStatsCollector
import com.microapplab.blokr.data.database.BlokrDatabase
import com.microapplab.blokr.data.models.RefreshConfig
import com.microapplab.blokr.data.models.RefreshState
import com.microapplab.blokr.data.repository.DashboardRepository
import com.microapplab.blokr.ui.theme.BlokrTheme
import com.microapplab.blokr.ui.viewmodels.DashboardViewModel
import com.microapplab.blokr.ui.components.UsageStatsCard
import com.microapplab.blokr.ui.components.WeeklySummaryCard
import com.microapplab.blokr.ui.components.RefreshButton
import com.microapplab.blokr.ui.components.LastUpdatedIndicator
import com.microapplab.blokr.ui.components.RefreshStatusCard
import com.microapplab.blokr.ui.components.InitialLoadingOverlay
import com.microapplab.blokr.ui.components.UsageDataEmptyState
import com.microapplab.blokr.ui.components.ProblematicAppsEmptyState
import com.microapplab.blokr.data.models.UsageTrend
import com.microapplab.blokr.data.models.AppUsageInfo
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

/**
 * Dashboard screen showing current blocking status, statistics, and quick actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAppSelection: () -> Unit = {},
    onNavigateToSchedules: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {}
) {
    val context = LocalContext.current
    
    // Create ViewModel with proper dependencies
    val viewModel: DashboardViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val database = BlokrDatabase.getDatabase(context)
                val repository = DashboardRepository(database, context)
                val permissionManager = PermissionManager(context)
                val usageStatsCollector = UsageStatsCollector(context)
                val dataRefreshManager = DataRefreshManager(
                    context, permissionManager, usageStatsCollector, RefreshConfig()
                )
                return DashboardViewModel(repository, dataRefreshManager) as T
            }
        }
    )
    
    val uiState by viewModel.uiState.collectAsState()
    val refreshState by viewModel.refreshState.collectAsState()
    val lastUpdated by viewModel.lastUpdated.collectAsState()
    var showQuickBlockDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    
    // Show error dialog when there's an error
    LaunchedEffect(uiState.error) {
        showErrorDialog = uiState.error != null
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        item {
            // Header with refresh button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    LastUpdatedIndicator(
                        lastUpdated = lastUpdated,
                        refreshState = refreshState
                    )
                }
                
                RefreshButton(
                    refreshState = refreshState,
                    onRefresh = { viewModel.refreshData() }
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Stay focused and achieve your goals",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Refresh status card for errors
        item {
            RefreshStatusCard(
                refreshState = refreshState,
                onRetry = { viewModel.refreshData() },
                onDismiss = { viewModel.clearRefreshError() }
            )
        }
        
        item {
            // Current Session Card
            CurrentSessionCard(
                isBlocking = uiState.isBlockingActive,
                currentSession = uiState.currentSession,
                onStartQuickBlock = { showQuickBlockDialog = true },
                onStopBlocking = { viewModel.stopCurrentSession() }
            )
        }
        
        item {
            // Weekly Summary Card
            WeeklySummaryCard(
                totalFocusTime = uiState.statistics.focusTimeToday * 7, // Mock weekly data
                totalDistractionTime = 0L, // TODO: Implement distraction tracking
                sessionsCompleted = uiState.statistics.totalSessionsThisWeek,
                focusStreak = uiState.statistics.currentStreak
            )
        }
        
        item {
            // Section Header: Most Used Apps
            Text(
                text = "🚨 Most Problematic Apps",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
        }
        
        // Check if we have usage data to show
        if (uiState.mostUsedApps.isEmpty()) {
            item {
                val permissionManager = PermissionManager(context)
                val hasUsagePermission = permissionManager.hasUsageStatsPermission()
                
                if (hasUsagePermission) {
                    // Has permission but no data - show encouraging message
                    ProblematicAppsEmptyState(hasData = true)
                } else {
                    // No permission - show empty state with action to grant permission
                    UsageDataEmptyState(
                        hasPermission = false,
                        onGrantPermission = {
                            // TODO: Trigger permission dialog - need to pass activity context
                            viewModel.refreshData()
                        }
                    )
                }
            }
        } else {
            // Show actual usage data
            items(uiState.mostUsedApps) { appUsage ->
                UsageStatsCard(
                    appUsageInfo = appUsage.first,
                    trend = appUsage.second,
                    percentageChange = appUsage.third,
                    isProblematic = appUsage.first.isProblematic,
                    onAppClick = { 
                        // TODO: Navigate to app details or quick block
                    }
                )
            }
        }
        
        item {
            // Statistics Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Blocked Today
                StatsCard(
                    modifier = Modifier.weight(1f),
                    title = "Blocked Today",
                    value = "${uiState.statistics.blockedAttemptsToday}",
                    color = MaterialTheme.colorScheme.primary
                )
                
                // Focus Time
                StatsCard(
                    modifier = Modifier.weight(1f),
                    title = "Focus Time",
                    value = formatDuration(uiState.statistics.focusTimeToday),
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        
        item {
            // Current Streak Card
            StreakCard(
                currentStreak = uiState.statistics.currentStreak,
                onInfoClick = { /* Show streak details */ }
            )
        }
        
        item {
            // Quick Actions Section
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        items(getQuickActions(onNavigateToAppSelection, onNavigateToSchedules, onNavigateToHistory)) { action ->
            QuickActionCard(action = action)
        }
    }
    
        }
    
    // Initial loading overlay
    InitialLoadingOverlay(
        isVisible = refreshState is RefreshState.Loading && lastUpdated == 0L
    )
    
    // Quick Block Dialog
    if (showQuickBlockDialog) {
        QuickBlockDialog(
            onDismiss = { showQuickBlockDialog = false },
            onStartBlock = { durationMinutes ->
                viewModel.startQuickBlock(durationMinutes)
                showQuickBlockDialog = false
            }
        )
    }
    
    // Error Dialog
    if (showErrorDialog && uiState.error != null) {
        AlertDialog(
            onDismissRequest = { 
                showErrorDialog = false
                viewModel.clearError()
            },
            title = { Text("Unable to Start Blocking") },
            text = { Text(uiState.error!!) },
            confirmButton = {
                TextButton(
                    onClick = { 
                        showErrorDialog = false
                        viewModel.clearError()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun CurrentSessionCard(
    isBlocking: Boolean,
    currentSession: SessionInfo?,
    onStartQuickBlock: () -> Unit,
    onStopBlocking: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isBlocking) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isBlocking) Icons.Default.Close else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = if (isBlocking) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = if (isBlocking) "Blocking Active" else "Not Blocking",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            if (isBlocking && currentSession != null) {
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = currentSession.sessionName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Live countdown timer
                var timeRemaining by remember { mutableStateOf(currentSession.timeRemaining) }
                
                LaunchedEffect(isBlocking) {
                    while (isBlocking && timeRemaining > 0) {
                        delay(1000)
                        timeRemaining = maxOf(0, timeRemaining - 1000)
                    }
                }
                
                Text(
                    text = formatDuration(timeRemaining),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = if (isBlocking) onStopBlocking else onStartQuickBlock,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBlocking) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            ) {
                Text(
                    text = if (isBlocking) "Stop Blocking" else "Start Quick Block",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun StatsCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StreakCard(
    currentStreak: Int,
    onInfoClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.tertiary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Current Streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                
                Text(
                    text = "$currentStreak days",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            
            IconButton(onClick = onInfoClick) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Streak info"
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(action: QuickAction) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = action.onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                
                if (action.subtitle.isNotEmpty()) {
                    Text(
                        text = action.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickBlockDialog(
    onDismiss: () -> Unit,
    onStartBlock: (Int) -> Unit
) {
    var selectedDuration by remember { mutableStateOf(15) }
    val durationOptions = listOf(5, 15, 30, 60, 90, 120)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start Quick Block") },
        text = {
            Column {
                Text("How long would you like to block distracting apps?")
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    durationOptions.chunked(3).forEach { row ->
                        Column {
                            row.forEach { duration ->
                                FilterChip(
                                    onClick = { selectedDuration = duration },
                                    label = { Text("${duration}m") },
                                    selected = selectedDuration == duration,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onStartBlock(selectedDuration) }
            ) {
                Text("Start Blocking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Data class for quick actions
 */
private data class QuickAction(
    val title: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit
)


/**
 * Get list of quick actions
 */
private fun getQuickActions(
    onNavigateToAppSelection: () -> Unit,
    onNavigateToSchedules: () -> Unit,
    onNavigateToHistory: () -> Unit
): List<QuickAction> {
    return listOf(
        QuickAction(
            title = "Manage Blocked Apps",
            subtitle = "Add or remove apps from blocking list",
            icon = Icons.Default.Add,
            onClick = onNavigateToAppSelection
        ),
        QuickAction(
            title = "Blocking Schedules",
            subtitle = "Set up recurring focus times",
            icon = Icons.Default.Settings,
            onClick = onNavigateToSchedules
        ),
        QuickAction(
            title = "Focus History",
            subtitle = "View your focus sessions and stats",
            icon = Icons.Default.DateRange,
            onClick = onNavigateToHistory
        )
    )
}

/**
 * Format duration in milliseconds to human readable string
 */
private fun formatDuration(durationMs: Long): String {
    val seconds = (durationMs / 1000) % 60
    val minutes = (durationMs / (1000 * 60)) % 60
    val hours = (durationMs / (1000 * 60 * 60))
    
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "${seconds}s"
    }
}

/**
 * Session info for display
 */
data class SessionInfo(
    val sessionName: String,
    val timeRemaining: Long
)

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    BlokrTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DashboardScreen()
        }
    }
}