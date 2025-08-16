# API Documentation

## 📋 Overview

This document provides comprehensive API documentation for Blokr's internal components, including repository interfaces, services, ViewModels, and core engine APIs. These APIs form the foundation of the app's functionality and are designed for internal use within the application architecture.

## 🗄️ Repository APIs

### BlockedAppsRepository

Core repository interface for managing blocked applications.

#### Interface Definition
```kotlin
interface BlockedAppsRepository {
    fun getAllApps(): Flow<List<BlockedApp>>
    fun getBlockedApps(): Flow<List<BlockedApp>>
    suspend fun getAppByPackageName(packageName: String): BlockedApp?
    suspend fun getBlockedPackageNames(): List<String>
    suspend fun addApp(app: BlockedApp)
    suspend fun addApps(apps: List<BlockedApp>)
    suspend fun updateApp(app: BlockedApp)
    suspend fun updateBlockingStatus(packageName: String, isBlocked: Boolean)
    suspend fun removeApp(packageName: String)
    suspend fun clearAllApps()
    suspend fun getBlockedAppsCount(): Int
}
```

#### Methods

##### `getAllApps(): Flow<List<BlockedApp>>`
**Purpose**: Retrieve all apps (blocked and unblocked) as a reactive stream.

**Returns**: Flow emitting list of all `BlockedApp` objects
**Usage Example**:
```kotlin
blockedAppsRepository.getAllApps().collect { apps ->
    // Handle all apps list update
    updateUI(apps)
}
```

##### `getBlockedApps(): Flow<List<BlockedApp>>`
**Purpose**: Retrieve only currently blocked apps as a reactive stream.

**Returns**: Flow emitting list of blocked `BlockedApp` objects
**Usage Example**:
```kotlin
blockedAppsRepository.getBlockedApps().collect { blockedApps ->
    // Update blocking engine cache
    blockingEngine.updateBlockedApps(blockedApps)
}
```

##### `updateBlockingStatus(packageName: String, isBlocked: Boolean)`
**Purpose**: Toggle blocking status for a specific app.

**Parameters**:
- `packageName: String` - Unique package identifier for the app
- `isBlocked: Boolean` - New blocking status

**Usage Example**:
```kotlin
// Block Instagram
blockedAppsRepository.updateBlockingStatus("com.instagram.android", true)

// Unblock Calculator
blockedAppsRepository.updateBlockingStatus("com.calculator.android", false)
```

##### `getBlockedPackageNames(): List<String>`
**Purpose**: Get list of package names for currently blocked apps (for performance-critical operations).

**Returns**: List of package name strings
**Usage Example**:
```kotlin
val blockedPackages = blockedAppsRepository.getBlockedPackageNames()
if (blockedPackages.contains(targetPackage)) {
    // Handle blocked app launch
}
```

### FocusSessionRepository

Manages focus sessions and user productivity statistics.

#### Interface Definition
```kotlin
interface FocusSessionRepository {
    fun getActiveSessions(): Flow<List<FocusSession>>
    fun getTodayStatistics(): Flow<FocusStatistics>
    suspend fun startFocusSession(apps: List<String>, duration: Long): Result<FocusSession>
    suspend fun endFocusSession(sessionId: Long): Result<Unit>
    suspend fun getCurrentActiveSession(): FocusSession?
}
```

#### Methods

##### `startFocusSession(apps: List<String>, duration: Long): Result<FocusSession>`
**Purpose**: Start a new focus session with specified apps and duration.

**Parameters**:
- `apps: List<String>` - Package names of apps to block during session
- `duration: Long` - Session duration in milliseconds

**Returns**: `Result<FocusSession>` - Success with session object or failure with error
**Usage Example**:
```kotlin
val apps = listOf("com.instagram.android", "com.tiktok")
val duration = 30 * 60 * 1000L // 30 minutes

focusSessionRepository.startFocusSession(apps, duration)
    .onSuccess { session ->
        // Session started successfully
        logger.i("Started session ${session.id}")
    }
    .onFailure { error ->
        // Handle error
        logger.e("Failed to start session", error)
    }
```

### BlockingScheduleRepository

Manages scheduled blocking sessions and recurring focus periods.

#### Interface Definition
```kotlin
interface BlockingScheduleRepository {
    fun getAllSchedules(): Flow<List<BlockingSchedule>>
    suspend fun createSchedule(schedule: BlockingSchedule): Result<Long>
    suspend fun updateSchedule(schedule: BlockingSchedule): Result<Unit>
    suspend fun deleteSchedule(scheduleId: Long): Result<Unit>
    suspend fun getActiveScheduleForTime(time: Long): BlockingSchedule?
}
```

## ⚙️ Core Engine APIs

### BlockingEngine

The central engine that coordinates app blocking functionality.

#### Key Methods

##### `getInstance(context: Context): BlockingEngine`
**Purpose**: Get singleton instance of the blocking engine.

**Parameters**:
- `context: Context` - Application context

**Returns**: `BlockingEngine` singleton instance
**Usage Example**:
```kotlin
val blockingEngine = BlockingEngine.getInstance(applicationContext)
```

##### `shouldBlockApp(packageName: String): Boolean`
**Purpose**: Check if a specific app should be blocked based on current blocking state.

**Parameters**:
- `packageName: String` - Package name to check

**Returns**: `Boolean` - true if app should be blocked
**Thread Safety**: Suspend function, safe for concurrent access
**Usage Example**:
```kotlin
// In AccessibilityService
override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    event?.packageName?.toString()?.let { pkg ->
        lifecycleScope.launch {
            if (blockingEngine.shouldBlockApp(pkg)) {
                blockApp(pkg)
            }
        }
    }
}
```

##### `startQuickBlockSession(blockedApps: List<String>, durationMinutes: Int, sessionName: String): Boolean`
**Purpose**: Start immediate blocking session for specified duration.

**Parameters**:
- `blockedApps: List<String>` - Apps to block during session
- `durationMinutes: Int` - Session duration in minutes
- `sessionName: String` - Optional name for the session (default: "Quick Block")

**Returns**: `Boolean` - true if session started successfully
**Usage Example**:
```kotlin
val socialMediaApps = listOf("com.instagram.android", "com.tiktok", "com.snapchat.android")
val success = blockingEngine.startQuickBlockSession(
    blockedApps = socialMediaApps,
    durationMinutes = 25, // Pomodoro timer
    sessionName = "Focus Work Session"
)

if (success) {
    showNotification("Focus session started! 🎯")
}
```

##### `endCurrentSession(wasCompleted: Boolean): Boolean`
**Purpose**: End the currently active blocking session.

**Parameters**:
- `wasCompleted: Boolean` - Whether session completed naturally (true) or was manually ended (false)

**Returns**: `Boolean` - true if session ended successfully
**Usage Example**:
```kotlin
// End session when user manually stops
val ended = blockingEngine.endCurrentSession(wasCompleted = false)

// End session when timer expires
val completed = blockingEngine.endCurrentSession(wasCompleted = true)
```

#### State Properties

##### `isBlockingActive: Flow<Boolean>`
**Purpose**: Reactive stream indicating whether blocking is currently active.

**Usage Example**:
```kotlin
blockingEngine.isBlockingActive.collect { isActive ->
    updateUI(blockingActive = isActive)
}
```

##### `currentSession: Flow<FocusSessionEntity?>`
**Purpose**: Reactive stream providing current active session details.

**Usage Example**:
```kotlin
blockingEngine.currentSession.collect { session ->
    session?.let {
        val remainingTime = it.plannedEndTime - System.currentTimeMillis()
        updateSessionTimer(remainingTime)
    }
}
```

## 🎨 ViewModel APIs

### DashboardViewModel

Manages dashboard screen state and user interactions.

#### State Management

##### `DashboardUiState`
```kotlin
data class DashboardUiState(
    val isLoading: Boolean = false,
    val focusTimeToday: Long = 0L,
    val appsBlocked: Int = 0,
    val sessionsCompleted: Int = 0,
    val currentStreak: Int = 0,
    val isBlockingActive: Boolean = false
)
```

**Properties**:
- `isLoading: Boolean` - Loading state for async operations
- `focusTimeToday: Long` - Total focus time in milliseconds for current day
- `appsBlocked: Int` - Number of apps currently blocked
- `sessionsCompleted: Int` - Number of focus sessions completed today
- `currentStreak: Int` - Current consecutive days with focus sessions
- `isBlockingActive: Boolean` - Whether blocking is currently active

##### `dashboardState: State<DashboardUiState>`
**Purpose**: Compose-observable state for the dashboard screen.

**Usage Example**:
```kotlin
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val state by viewModel.dashboardState
    
    if (state.isBlockingActive) {
        ActiveSessionCard(
            focusTime = state.focusTimeToday,
            blockedApps = state.appsBlocked
        )
    }
}
```

#### Methods

##### `refreshStats()`
**Purpose**: Trigger refresh of dashboard statistics.

**Usage Example**:
```kotlin
// Refresh when screen becomes visible
LaunchedEffect(Unit) {
    viewModel.refreshStats()
}
```

### AppSelectionViewModel

Manages app selection screen for choosing apps to block.

#### Common Usage Patterns

```kotlin
@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val blockedAppsRepository: BlockedAppsRepository,
    private val packageManagerUtils: PackageManagerUtils
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AppSelectionUiState())
    val uiState = _uiState.asStateFlow()
    
    fun loadInstalledApps() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                
                val installedApps = packageManagerUtils.getInstalledApps()
                val blockedApps = blockedAppsRepository.getBlockedApps().first()
                
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        installedApps = installedApps,
                        blockedApps = blockedApps.map { app -> app.packageName }.toSet()
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to load apps: ${e.message}"
                    )
                }
            }
        }
    }
    
    fun toggleAppBlocking(packageName: String) {
        viewModelScope.launch {
            try {
                val currentlyBlocked = _uiState.value.blockedApps.contains(packageName)
                blockedAppsRepository.updateBlockingStatus(packageName, !currentlyBlocked)
                
                _uiState.update { state ->
                    val updatedBlocked = if (currentlyBlocked) {
                        state.blockedApps - packageName
                    } else {
                        state.blockedApps + packageName
                    }
                    state.copy(blockedApps = updatedBlocked)
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(errorMessage = "Failed to update app: ${e.message}")
                }
            }
        }
    }
}
```

## 🔧 Service APIs

### AccessibilityBlockingService

Core accessibility service that detects app launches and triggers blocking.

#### Key Methods

##### `onAccessibilityEvent(event: AccessibilityEvent?)`
**Purpose**: Handle accessibility events, primarily app launch detection.

**Parameters**:
- `event: AccessibilityEvent?` - Accessibility event from system

**Usage Notes**:
- Automatically called by Android system
- Filters for `TYPE_WINDOW_STATE_CHANGED` events
- Checks package name against blocked apps list
- Triggers blocking mechanism when blocked app is detected

##### Service Configuration
```xml
<!-- res/xml/accessibility_service_config.xml -->
<accessibility-service
    android:description="@string/accessibility_service_description"
    android:packageNames="com.instagram.android,com.tiktok,com.snapchat.android"
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFlags="flagDefault"
    android:accessibilityFeedbackType="feedbackSpoken"
    android:notificationTimeout="100"
    android:canRetrieveWindowContent="false" />
```

### BlockScreenOverlayService

Manages overlay display when blocked apps are accessed.

#### Key Methods

##### `showBlockScreen(context: Context, blockScreen: BlockScreen, blockedAppName: String, blockedPackageName: String)`
**Purpose**: Display blocking overlay with motivational message.

**Parameters**:
- `context: Context` - Application context
- `blockScreen: BlockScreen` - Configuration for block screen appearance
- `blockedAppName: String` - User-friendly name of blocked app
- `blockedPackageName: String` - Package name of blocked app

**Usage Example**:
```kotlin
val blockScreen = BlockScreen(
    title = "Stay Focused! 🎯",
    message = "You blocked $appName to help you focus.\n\nTake a deep breath and get back to what matters most.",
    showMotivationalQuote = true,
    allowBreakthrough = false,
    actionButtonText = "Back to Focus",
    remainingTimeMs = remainingTime
)

BlockScreenOverlayService.showBlockScreen(
    context = context,
    blockScreen = blockScreen,
    blockedAppName = appName,
    blockedPackageName = packageName
)
```

## 📊 Data Models

### Domain Models

#### BlockedApp
```kotlin
data class BlockedApp(
    val packageName: String,
    val displayName: String,
    val isBlocked: Boolean,
    val blockType: BlockType = BlockType.MANUAL,
    val iconUri: String? = null,
    val lastUsed: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class BlockType {
    MANUAL,     // Manually selected by user
    SCHEDULED,  // Part of scheduled blocking
    SESSION     // Part of focus session
}
```

#### FocusSession
```kotlin
data class FocusSession(
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val blockedApps: List<String>,
    val targetDuration: Long?,
    val actualDuration: Long?,
    val isActive: Boolean,
    val interruptionCount: Int = 0,
    val statistics: FocusStatistics
)
```

#### FocusStatistics
```kotlin
data class FocusStatistics(
    val focusTimeToday: Long = 0L,
    val sessionsCompletedToday: Int = 0,
    val currentStreak: Int = 0,
    val totalFocusTime: Long = 0L,
    val averageSessionDuration: Long = 0L,
    val mostBlockedApp: String? = null,
    val lastUpdated: Long = System.currentTimeMillis()
)
```

#### BlockingSchedule
```kotlin
data class BlockingSchedule(
    val id: Long = 0,
    val name: String,
    val startTime: String, // HH:mm format
    val endTime: String,   // HH:mm format
    val daysOfWeek: List<DayOfWeek>,
    val blockedApps: List<String>,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
```

### UI State Models

#### DashboardUiState
```kotlin
data class DashboardUiState(
    val isLoading: Boolean = false,
    val focusTimeToday: Long = 0L,
    val appsBlocked: Int = 0,
    val sessionsCompleted: Int = 0,
    val currentStreak: Int = 0,
    val isBlockingActive: Boolean = false,
    val currentSession: FocusSession? = null,
    val errorMessage: String? = null
)
```

#### AppSelectionUiState
```kotlin
data class AppSelectionUiState(
    val isLoading: Boolean = false,
    val installedApps: List<InstalledApp> = emptyList(),
    val blockedApps: Set<String> = emptySet(),
    val searchQuery: String = "",
    val filterType: AppFilterType = AppFilterType.ALL,
    val errorMessage: String? = null
)

enum class AppFilterType {
    ALL,
    BLOCKED,
    UNBLOCKED,
    SOCIAL_MEDIA,
    GAMES,
    PRODUCTIVITY
}
```

## 🔗 Event Models

### UI Events

```kotlin
sealed class DashboardEvent {
    object RefreshStats : DashboardEvent()
    data class StartQuickSession(val apps: List<String>, val duration: Int) : DashboardEvent()
    object EndCurrentSession : DashboardEvent()
    data class ToggleAppBlocking(val packageName: String) : DashboardEvent()
}

sealed class AppSelectionEvent {
    object LoadApps : AppSelectionEvent()
    data class SearchApps(val query: String) : AppSelectionEvent()
    data class FilterApps(val filterType: AppFilterType) : AppSelectionEvent()
    data class ToggleAppBlocking(val packageName: String) : AppSelectionEvent()
    data class BulkToggleApps(val packageNames: List<String>, val block: Boolean) : AppSelectionEvent()
}
```

## 🚀 Usage Examples

### Starting a Focus Session

```kotlin
class FocusSessionManager @Inject constructor(
    private val blockingEngine: BlockingEngine,
    private val focusSessionRepository: FocusSessionRepository
) {
    
    suspend fun startPomodoroSession(): Result<FocusSession> {
        val socialMediaApps = listOf(
            "com.instagram.android",
            "com.tiktok",
            "com.snapchat.android",
            "com.facebook.katana"
        )
        
        return try {
            // Start 25-minute Pomodoro session
            val success = blockingEngine.startQuickBlockSession(
                blockedApps = socialMediaApps,
                durationMinutes = 25,
                sessionName = "Pomodoro Focus"
            )
            
            if (success) {
                val session = blockingEngine.currentSession.first()
                Result.success(session?.let { /* convert to domain model */ })
            } else {
                Result.failure(Exception("Failed to start blocking session"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### Implementing Custom Block Screen

```kotlin
@Composable
fun CustomBlockScreen(
    blockedAppName: String,
    remainingTime: Long,
    motivationalMessage: String,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Block,
                contentDescription = "Blocked",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Take a Break from $blockedAppName",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = motivationalMessage,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (remainingTime > 0) {
                CountdownTimer(
                    remainingTimeMs = remainingTime,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back to Focus")
            }
        }
    }
}
```

## ⚠️ Error Handling

### Common Error Types

```kotlin
sealed class BlokrError : Exception() {
    data class DatabaseError(override val message: String) : BlokrError()
    data class PermissionError(override val message: String) : BlokrError()
    data class ServiceError(override val message: String) : BlokrError()
    data class ValidationError(override val message: String) : BlokrError()
}

// Usage in Repository
suspend fun updateBlockingStatus(packageName: String, isBlocked: Boolean): Result<Unit> {
    return try {
        validatePackageName(packageName)
        dao.updateBlockingStatus(packageName, isBlocked)
        Result.success(Unit)
    } catch (e: IllegalArgumentException) {
        Result.failure(BlokrError.ValidationError("Invalid package name: $packageName"))
    } catch (e: SQLException) {
        Result.failure(BlokrError.DatabaseError("Failed to update blocking status: ${e.message}"))
    } catch (e: Exception) {
        Result.failure(BlokrError.ServiceError("Unexpected error: ${e.message}"))
    }
}
```

## 📈 Performance Considerations

### Repository Optimization
- Use `Flow` for reactive data streams
- Implement caching for frequently accessed data
- Use database transactions for bulk operations
- Implement proper error handling and fallbacks

### ViewModel Best Practices
- Use `StateFlow` for UI state management
- Implement proper cleanup in `onCleared()`
- Use `viewModelScope` for coroutines
- Handle loading and error states consistently

### Service Performance
- Cache blocked apps list for quick lookups
- Use efficient data structures (Set for O(1) lookups)
- Minimize main thread operations
- Implement proper lifecycle management

---

**API Version**: 1.0  
**Thread Safety**: All suspend functions are thread-safe  
**Last Updated**: 2025-08-16