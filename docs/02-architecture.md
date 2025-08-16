# Architecture Documentation

## 🏗️ Overall Architecture

Blokr follows **Clean Architecture** principles with clear separation of concerns across three main layers:

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐│
│  │  Compose UI     │  │   ViewModels    │  │  Navigation  ││
│  │   Screens       │  │                 │  │              ││
│  └─────────────────┘  └─────────────────┘  └──────────────┘│
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                           │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐│
│  │   Use Cases     │  │    Entities     │  │ Repositories ││
│  │                 │  │   (Models)      │  │ (Interfaces) ││
│  └─────────────────┘  └─────────────────┘  └──────────────┘│
└─────────────────────────────────────────────────────────────┘
┌─────────────────────────────────────────────────────────────┐
│                      DATA LAYER                            │
│  ┌─────────────────┐  ┌─────────────────┐  ┌──────────────┐│
│  │ Room Database   │  │  Repositories   │  │  Data Sources││
│  │                 │  │ (Implementations)│  │              ││
│  └─────────────────┘  └─────────────────┘  └──────────────┘│
└─────────────────────────────────────────────────────────────┘
```

## 📁 Project Structure

### Root Package: `com.microapplab.blokr`

```
app/src/main/java/com/microapplab/blokr/
├── 📁 presentation/          # UI Layer
│   ├── 📁 ui/
│   │   ├── 📁 screens/       # Compose screens
│   │   ├── 📁 overlay/       # Block screen overlays
│   │   └── 📁 theme/         # UI theming
│   └── 📁 viewmodels/        # ViewModels (some in screens/)
├── 📁 domain/                # Business Logic
│   ├── 📁 models/            # Domain entities
│   └── 📁 repositories/      # Repository interfaces
├── 📁 data/                  # Data Management
│   ├── 📁 database/          # Room database
│   ├── 📁 repositories/      # Repository implementations
│   ├── 📁 models/            # Data models
│   └── 📁 mappers/           # Data mappers
├── 📁 core/                  # Core Utilities
│   ├── 📁 engine/            # Blocking engine
│   ├── 📁 services/          # Android services
│   └── 📁 utils/             # Utility classes
├── 📁 di/                    # Dependency Injection
└── 📁 navigation/            # Navigation setup
```

## 🎨 Presentation Layer

### UI Framework: Jetpack Compose

```kotlin
// Screen Structure Example
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    navController: NavController
) {
    val state by viewModel.state.collectAsState()
    
    LazyColumn {
        item { StatisticsCard(stats = state.statistics) }
        item { QuickActionsRow(onAction = viewModel::handleAction) }
        items(state.blockedApps) { app ->
            BlockedAppCard(
                app = app,
                onToggle = viewModel::toggleAppBlocking
            )
        }
    }
}
```

### State Management: MVVM with ViewModels

```kotlin
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val blockedAppsRepository: BlockedAppsRepository,
    private val focusSessionRepository: FocusSessionRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            combine(
                blockedAppsRepository.getBlockedApps(),
                focusSessionRepository.getTodayStatistics()
            ) { apps, stats ->
                DashboardState(blockedApps = apps, statistics = stats)
            }.collect { newState ->
                _state.value = newState
            }
        }
    }
}
```

### Navigation: Navigation Compose

```kotlin
@Composable
fun BlokrNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") { HomeScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("app_selection") { AppSelectionScreen(navController) }
        composable("schedule") { ScheduleScreen(navController) }
        composable("history") { HistoryScreen(navController) }
        composable("notifications") { NotificationsScreen(navController) }
    }
}
```

## 🧠 Domain Layer

### Domain Models

```kotlin
// Core domain entity
data class BlockedApp(
    val packageName: String,
    val displayName: String,
    val isBlocked: Boolean,
    val blockType: BlockType,
    val iconUri: String? = null,
    val lastUsed: Long? = null
)

data class FocusSession(
    val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val blockedApps: List<String>,
    val isActive: Boolean,
    val statistics: FocusStatistics
)

data class BlockingSchedule(
    val id: Long = 0,
    val name: String,
    val startTime: String, // HH:mm format
    val endTime: String,
    val daysOfWeek: List<DayOfWeek>,
    val blockedApps: List<String>,
    val isEnabled: Boolean
)
```

### Repository Interfaces

```kotlin
interface BlockedAppsRepository {
    fun getBlockedApps(): Flow<List<BlockedApp>>
    fun getInstalledApps(): Flow<List<InstalledApp>>
    suspend fun toggleAppBlocking(packageName: String)
    suspend fun updateBlockedApp(app: BlockedApp)
    suspend fun isAppBlocked(packageName: String): Boolean
}

interface FocusSessionRepository {
    fun getActiveSessions(): Flow<List<FocusSession>>
    fun getTodayStatistics(): Flow<FocusStatistics>
    suspend fun startFocusSession(apps: List<String>, duration: Long)
    suspend fun endFocusSession(sessionId: Long)
}

interface BlockingScheduleRepository {
    fun getAllSchedules(): Flow<List<BlockingSchedule>>
    suspend fun createSchedule(schedule: BlockingSchedule)
    suspend fun updateSchedule(schedule: BlockingSchedule)
    suspend fun deleteSchedule(scheduleId: Long)
    suspend fun getActiveScheduleForTime(time: Long): BlockingSchedule?
}
```

## 💾 Data Layer

### Room Database Schema

```kotlin
@Database(
    entities = [
        BlockedAppEntity::class,
        FocusSessionEntity::class,
        BlockingScheduleEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(ListConverters::class)
abstract class BlokrDatabase : RoomDatabase() {
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun blockingScheduleDao(): BlockingScheduleDao
}
```

### Entity Definitions

```kotlin
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val isBlocked: Boolean = false,
    val blockType: String = "MANUAL", // Stored as String, mapped to enum
    val iconUri: String? = null,
    val lastUsed: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long?,
    val blockedApps: List<String>, // Converted by TypeConverter
    val isActive: Boolean,
    val targetDuration: Long?,
    val createdAt: Long = System.currentTimeMillis()
)
```

### Data Access Objects (DAOs)

```kotlin
@Dao
interface BlockedAppDao {
    @Query("SELECT * FROM blocked_apps ORDER BY displayName ASC")
    fun getAllApps(): Flow<List<BlockedAppEntity>>
    
    @Query("SELECT * FROM blocked_apps WHERE isBlocked = 1")
    fun getBlockedApps(): Flow<List<BlockedAppEntity>>
    
    @Query("SELECT isBlocked FROM blocked_apps WHERE packageName = :packageName")
    suspend fun isAppBlocked(packageName: String): Boolean?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: BlockedAppEntity)
    
    @Update
    suspend fun updateApp(app: BlockedAppEntity)
    
    @Delete
    suspend fun deleteApp(app: BlockedAppEntity)
}
```

### Repository Implementations

```kotlin
@Singleton
class BlockedAppsRepositoryImpl @Inject constructor(
    private val blockedAppDao: BlockedAppDao,
    private val packageManagerUtils: PackageManagerUtils,
    private val entityMapper: EntityMappers
) : BlockedAppsRepository {
    
    override fun getBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getBlockedApps()
            .map { entities -> entities.map(entityMapper::toDomainModel) }
    }
    
    override suspend fun toggleAppBlocking(packageName: String) {
        val currentApp = blockedAppDao.getApp(packageName)
        if (currentApp != null) {
            blockedAppDao.updateApp(
                currentApp.copy(isBlocked = !currentApp.isBlocked)
            )
        }
    }
}
```

## ⚙️ Core Services Architecture

### Blocking Engine

```kotlin
@Singleton
class BlockingEngine @Inject constructor(
    private val blockedAppsRepository: BlockedAppsRepository,
    private val accessibilityUtils: AccessibilityUtils
) {
    private val _blockingState = MutableStateFlow(false)
    val blockingState = _blockingState.asStateFlow()
    
    suspend fun handleAppLaunch(packageName: String): Boolean {
        return if (blockedAppsRepository.isAppBlocked(packageName)) {
            accessibilityUtils.showBlockScreen(packageName)
            true // App launch blocked
        } else {
            false // Allow app launch
        }
    }
    
    fun startBlockingSession(apps: List<String>, duration: Long) {
        // Implementation for starting blocking
    }
}
```

### Accessibility Service

```kotlin
@AndroidEntryPoint
class AccessibilityBlockingService : AccessibilityService() {
    
    @Inject lateinit var blockingEngine: BlockingEngine
    @Inject lateinit var overlayManager: BlockScreenOverlayService
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let { 
            if (it.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                val packageName = it.packageName?.toString()
                packageName?.let { pkg ->
                    lifecycleScope.launch {
                        if (blockingEngine.handleAppLaunch(pkg)) {
                            performGlobalAction(GLOBAL_ACTION_HOME)
                        }
                    }
                }
            }
        }
    }
}
```

## 🔧 Dependency Injection

### Hilt Modules

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideBlokrDatabase(@ApplicationContext context: Context): BlokrDatabase {
        return Room.databaseBuilder(
            context,
            BlokrDatabase::class.java,
            "blokr_database"
        ).build()
    }
    
    @Provides
    fun provideBlockedAppDao(database: BlokrDatabase): BlockedAppDao {
        return database.blockedAppDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    abstract fun bindBlockedAppsRepository(
        impl: BlockedAppsRepositoryImpl
    ): BlockedAppsRepository
}
```

## 🔄 Data Flow

### Typical User Action Flow

```
User Action (UI) 
    ↓
ViewModel receives action
    ↓
ViewModel calls Repository
    ↓
Repository updates Database
    ↓
Database emits Flow update
    ↓
Repository forwards Flow
    ↓
ViewModel updates State
    ↓
UI recomposes with new State
```

### Blocking Flow

```
App Launch Detected (AccessibilityService)
    ↓
BlockingEngine.handleAppLaunch()
    ↓
Check if app is blocked (Repository)
    ↓
If blocked: Show overlay + Navigate home
    ↓
Update statistics (Repository)
```

## 📊 Performance Considerations

### Database Optimization
- **Indexing**: Primary keys and frequently queried columns
- **Transactions**: Bulk operations wrapped in transactions
- **Flow Usage**: Reactive queries for UI updates

### Memory Management
- **ViewModels**: Proper cleanup in onCleared()
- **Weak References**: For service callbacks
- **Lazy Loading**: Database queries only when needed

### Background Processing
- **WorkManager**: Scheduled tasks for blocking sessions
- **Foreground Service**: Persistent blocking service
- **Coroutines**: Non-blocking async operations

## 🧪 Testing Architecture

### Testing Strategy
- **Unit Tests**: Domain logic and repositories
- **Integration Tests**: Database operations
- **UI Tests**: Compose screen testing
- **Service Tests**: Accessibility service behavior

### Test Structure
```
test/
├── unit/
│   ├── domain/
│   ├── data/
│   └── viewmodels/
├── integration/
│   └── database/
└── ui/
    └── screens/
```

---

**Architecture Principles**: Clean Architecture, SOLID, MVVM  
**Key Patterns**: Repository, Observer, Dependency Injection  
**Last Updated**: 2025-08-16