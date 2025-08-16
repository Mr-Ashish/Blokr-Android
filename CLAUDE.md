# CLAUDE.md - Blokr Android App Development Guide

## 🎯 Project Overview
**Blokr** is a privacy-first Android productivity app that helps users stay focused by blocking distracting apps and websites. It features customizable motivational block screens, AI-powered blocking recommendations, and robust OEM compatibility.

### Core Philosophy
- **Privacy-First**: All data processing happens on-device
- **Reliable Blocking**: Works across all Android OEMs without compromise  
- **Compassionate UX**: Supportive rather than punitive user experience
- **Local-First Architecture**: No cloud dependency for core functionality

---

## 📋 Development Commands & Scripts

### Build Commands
```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK  
./gradlew assembleRelease

# Run tests
./gradlew test
./gradlew connectedAndroidTest

# Check for lint issues
./gradlew lint

# Generate test coverage report
./gradlew jacocoTestReport
```

### Common Development Tasks
```bash
# Clean and rebuild
./gradlew clean build

# Install debug build on connected device
./gradlew installDebug

# Check dependencies for updates
./gradlew dependencyUpdates

# Generate documentation
./gradlew dokkaHtml
```

---

## 🏗️ Architecture Guidelines

### Clean Architecture Layers
```
📁 app/src/main/java/com/microapplab/blokr/
├── 📁 presentation/     # UI Layer (Compose, ViewModels)
│   ├── 📁 screens/      # Compose screens
│   ├── 📁 components/   # Reusable UI components  
│   ├── 📁 viewmodels/   # ViewModels
│   └── 📁 theme/        # UI theming
├── 📁 domain/           # Business Logic Layer
│   ├── 📁 usecases/     # Use cases
│   ├── 📁 entities/     # Domain entities
│   └── 📁 repositories/ # Repository interfaces
├── 📁 data/             # Data Layer
│   ├── 📁 database/     # Room database
│   ├── 📁 repositories/ # Repository implementations
│   ├── 📁 datasources/  # Data sources
│   └── 📁 mappers/      # Data mappers
└── 📁 core/             # Core utilities
    ├── 📁 services/     # Android services
    ├── 📁 utils/        # Utility classes
    └── 📁 di/           # Dependency injection
```

### MVVM Pattern Implementation
```kotlin
// ✅ GOOD - Proper ViewModel structure
class BlockingViewModel @Inject constructor(
    private val blockingUseCase: BlockingUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val _blockingState = MutableStateFlow(BlockingState())
    val blockingState = _blockingState.asStateFlow()
    
    fun startBlockingSession(apps: List<String>, duration: Long) {
        viewModelScope.launch {
            blockingUseCase.startSession(apps, duration)
                .collect { result ->
                    _blockingState.value = _blockingState.value.copy(
                        isBlocking = result.isSuccess,
                        blockedApps = result.getOrNull() ?: emptyList()
                    )
                }
        }
    }
}

// ❌ BAD - Direct database access in ViewModel
class BadViewModel : ViewModel() {
    fun saveData() {
        // Don't access database directly from ViewModel
        database.blockingDao().insert(data)
    }
}
```

---

## 🔧 Technical Implementation Standards

### Dependency Injection (Hilt)
```kotlin
// Application class
@HiltAndroidApp
class BlokrApplication : Application()

// ViewModel injection
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val blockingRepository: BlockingRepository
) : ViewModel()

// Service injection
@AndroidEntryPoint
class AccessibilityBlockingService : AccessibilityService()
```

### Database Schema (Room)
```kotlin
// Entity definition
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val isBlocked: Boolean = false,
    val blockType: BlockType = BlockType.SCHEDULE,
    val iconUri: String? = null
)

// DAO with suspend functions
@Dao
interface BlockedAppsDao {
    @Query("SELECT * FROM blocked_apps WHERE isBlocked = 1")
    fun getBlockedAppsFlow(): Flow<List<BlockedAppEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: BlockedAppEntity)
    
    @Update
    suspend fun updateApp(app: BlockedAppEntity)
    
    @Delete
    suspend fun deleteApp(app: BlockedAppEntity)
}
```

### Compose UI Guidelines
```kotlin
// ✅ GOOD - Stateless Composable with clear parameters
@Composable
fun BlockedAppCard(
    app: BlockedApp,
    onToggleBlock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = app.iconUri,
                contentDescription = app.displayName,
                modifier = Modifier.size(48.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.displayName,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Switch(
                checked = app.isBlocked,
                onCheckedChange = { onToggleBlock(app.packageName) }
            )
        }
    }
}

// ❌ BAD - Stateful Composable doing too much
@Composable
fun BadAppCard(app: BlockedApp) {
    val context = LocalContext.current
    var isBlocked by remember { mutableStateOf(app.isBlocked) }
    
    // Don't do business logic in Composables
    LaunchedEffect(isBlocked) {
        if (isBlocked) {
            // Database operations don't belong here
            Database.getInstance(context).blockApp(app.packageName)
        }
    }
    
    // Complex UI logic should be extracted
    Card { /* ... */ }
}
```

---

## 🔒 Security & Privacy Guidelines

### Permissions Management
```kotlin
// Request permissions with clear rationale
class PermissionManager {
    fun requestAccessibilityPermission(activity: Activity) {
        if (!isAccessibilityServiceEnabled()) {
            showAccessibilityRationale(activity) {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                activity.startActivity(intent)
            }
        }
    }
    
    private fun showAccessibilityRationale(
        activity: Activity, 
        onProceed: () -> Unit
    ) {
        AlertDialog.Builder(activity)
            .setTitle("Accessibility Permission Required")
            .setMessage("Blokr needs accessibility permission to block apps effectively. This permission allows us to detect when blocked apps are opened and redirect you to your focus screen.")
            .setPositiveButton("Open Settings") { _, _ -> onProceed() }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
```

### Data Encryption
```kotlin
// Encrypt sensitive user data
class SecureDataManager {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedSharedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    fun saveSecureData(key: String, value: String) {
        encryptedSharedPrefs.edit()
            .putString(key, value)
            .apply()
    }
}
```

---

## 🎨 UI/UX Design Standards

### Material Design 3 Theme
```kotlin
// Color scheme
val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),        // Focus Blue
    onPrimary = Color.White,
    secondary = Color(0xFF4CAF50),      // Success Green  
    onSecondary = Color.White,
    error = Color(0xFFE57373),          // Gentle Red
    background = Color(0xFFF5F5F5),     // Light Gray
    surface = Color.White
)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),        // Lighter Focus Blue
    onPrimary = Color(0xFF0D47A1),
    secondary = Color(0xFF81C784),      // Lighter Success Green
    onSecondary = Color(0xFF1B5E20),
    error = Color(0xFFEF5350),
    background = Color(0xFF121212),     // OLED Black
    surface = Color(0xFF1E1E1E)
)

// Typography
val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
)
```

### Accessibility Standards
```kotlin
// ✅ GOOD - Accessible Composable
@Composable
fun AccessibleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .semantics {
                contentDescription = text
                if (!enabled) {
                    stateDescription = "Disabled"
                }
            }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// Support for large text sizes
@Composable
fun ScalableText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val fontScale = LocalDensity.current.fontScale
    val scaledFontSize = style.fontSize * minOf(fontScale, 1.3f) // Cap at 130%
    
    Text(
        text = text,
        style = style.copy(fontSize = scaledFontSize),
        modifier = modifier
    )
}
```

---

## 🔄 Background Processing Guidelines

### WorkManager Implementation
```kotlin
// Scheduled blocking work
class ScheduledBlockingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        return try {
            val scheduleId = inputData.getLong("schedule_id", -1)
            val blockingRepository = (applicationContext as BlokrApplication)
                .appComponent.blockingRepository()
            
            blockingRepository.activateSchedule(scheduleId)
            Result.success()
        } catch (e: Exception) {
            Log.e("ScheduledBlockingWorker", "Failed to activate schedule", e)
            Result.retry()
        }
    }
}

// Schedule the work
class ScheduleManager @Inject constructor(
    private val workManager: WorkManager
) {
    fun scheduleBlocking(schedule: BlockingSchedule) {
        val workRequest = OneTimeWorkRequestBuilder<ScheduledBlockingWorker>()
            .setInputData(
                workDataOf("schedule_id" to schedule.id)
            )
            .setInitialDelay(schedule.getDelayUntilStart(), TimeUnit.MILLISECONDS)
            .build()
            
        workManager.enqueue(workRequest)
    }
}
```

### AccessibilityService Implementation
```kotlin
@AndroidEntryPoint
class AccessibilityBlockingService : AccessibilityService() {
    
    @Inject lateinit var blockingRepository: BlockingRepository
    @Inject lateinit var overlayManager: BlockScreenOverlayManager
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event?.let { 
            handleAccessibilityEvent(it)
        }
    }
    
    private fun handleAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString()
            
            lifecycleScope.launch {
                if (blockingRepository.isAppBlocked(packageName)) {
                    overlayManager.showBlockScreen(packageName)
                    // Return user to home or previous app
                    performGlobalAction(GLOBAL_ACTION_HOME)
                }
            }
        }
    }
    
    override fun onInterrupt() {
        // Handle service interruption
        overlayManager.hideBlockScreen()
    }
}
```

---

## 🧪 Testing Standards

### Unit Testing
```kotlin
// ViewModel testing
@Test
fun `startBlockingSession should update state correctly`() = runTest {
    // Given
    val apps = listOf("com.instagram.android", "com.tiktok")
    val duration = 30 * 60 * 1000L // 30 minutes
    val mockUseCase = mockk<BlockingUseCase>()
    
    every { mockUseCase.startSession(apps, duration) } returns flowOf(
        Result.success(apps)
    )
    
    val viewModel = BlockingViewModel(mockUseCase, mockk())
    
    // When
    viewModel.startBlockingSession(apps, duration)
    advanceUntilIdle()
    
    // Then
    val state = viewModel.blockingState.value
    assertTrue(state.isBlocking)
    assertEquals(apps, state.blockedApps)
}

// Repository testing
@Test
fun `getBlockedApps should return flow of blocked apps`() = runTest {
    // Given
    val blockedApps = listOf(
        BlockedAppEntity("com.instagram.android", "Instagram", true),
        BlockedAppEntity("com.tiktok", "TikTok", true)
    )
    
    coEvery { mockDao.getBlockedAppsFlow() } returns flowOf(blockedApps)
    
    // When
    val result = repository.getBlockedApps().first()
    
    // Then
    assertEquals(2, result.size)
    assertTrue(result.all { it.isBlocked })
}
```

### Integration Testing
```kotlin
@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class BlockingIntegrationTest {
    
    @get:Rule
    val hiltRule = HiltAndroidRule(this)
    
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    
    @Test
    fun blockingWorkflow_shouldBlockAppsCorrectly() {
        // Launch app selection screen
        composeTestRule.onNodeWithText("Select Apps").performClick()
        
        // Select Instagram
        composeTestRule.onNodeWithText("Instagram").performClick()
        
        // Start blocking session
        composeTestRule.onNodeWithText("Start Blocking").performClick()
        
        // Verify blocking state
        composeTestRule.onNodeWithText("Blocking Active").assertIsDisplayed()
    }
}
```

---

## 📱 Device Compatibility

### OEM-Specific Handling
```kotlin
class OEMCompatibilityManager {
    
    fun handleBatteryOptimization(activity: Activity) {
        val manufacturer = Build.MANUFACTURER.lowercase()
        
        when {
            manufacturer.contains("samsung") -> handleSamsungOptimization(activity)
            manufacturer.contains("xiaomi") || manufacturer.contains("redmi") -> 
                handleXiaomiOptimization(activity)
            manufacturer.contains("oneplus") -> handleOnePlusOptimization(activity)
            manufacturer.contains("huawei") || manufacturer.contains("honor") -> 
                handleHuaweiOptimization(activity)
            else -> handleGenericOptimization(activity)
        }
    }
    
    private fun handleSamsungOptimization(activity: Activity) {
        // Samsung-specific battery optimization exemption
        try {
            val intent = Intent().apply {
                component = ComponentName(
                    "com.samsung.android.lool",
                    "com.samsung.android.sm.ui.battery.BatteryActivity"
                )
            }
            activity.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to generic method
            handleGenericOptimization(activity)
        }
    }
}
```

### Minimum API Level Support
- **minSdk**: 24 (Android 7.0) - Supports 94% of devices
- **targetSdk**: 36 (Android 14) - Latest features and security
- **compileSdk**: 36 - Use latest APIs

---

## 🚀 Performance Optimization

### Memory Management
```kotlin
// ✅ GOOD - Proper lifecycle-aware components
class BlockingViewModel : ViewModel() {
    private val _state = MutableStateFlow(BlockingState())
    val state = _state.asStateFlow()
    
    override fun onCleared() {
        super.onCleared()
        // Clean up resources
        _state.value = BlockingState()
    }
}

// ✅ GOOD - Use weak references for callbacks
class BlockingService {
    private var callback: WeakReference<BlockingCallback>? = null
    
    fun setCallback(callback: BlockingCallback) {
        this.callback = WeakReference(callback)
    }
}

// ❌ BAD - Memory leaks
class BadService {
    private var activity: Activity? = null // Can cause memory leak
    
    fun setActivity(activity: Activity) {
        this.activity = activity // Don't hold strong reference to Activity
    }
}
```

### Database Optimization
```kotlin
// Use database transactions for bulk operations
@Transaction
suspend fun updateMultipleApps(apps: List<BlockedAppEntity>) {
    apps.forEach { app ->
        updateApp(app)
    }
}

// Use appropriate query optimizations
@Query("""
    SELECT * FROM blocked_apps 
    WHERE isBlocked = 1 
    AND blockType = :blockType
    ORDER BY displayName ASC
""")
suspend fun getBlockedAppsByType(blockType: BlockType): List<BlockedAppEntity>
```

---

## 🔍 Debugging & Logging

### Logging Standards
```kotlin
class Logger {
    companion object {
        private const val TAG = "Blokr"
        
        fun d(message: String, tag: String = TAG) {
            if (BuildConfig.DEBUG) {
                Log.d(tag, message)
            }
        }
        
        fun e(message: String, throwable: Throwable? = null, tag: String = TAG) {
            Log.e(tag, message, throwable)
            // In production, send to crash reporting
            if (!BuildConfig.DEBUG) {
                // FirebaseCrashlytics.getInstance().recordException(throwable ?: Exception(message))
            }
        }
        
        fun i(message: String, tag: String = TAG) {
            Log.i(tag, message)
        }
    }
}

// Usage
Logger.d("Starting blocking session for ${apps.size} apps")
Logger.e("Failed to start accessibility service", exception)
```

### Debug Tools
```kotlin
// Debug overlay for development builds
@Composable
fun DebugOverlay() {
    if (BuildConfig.DEBUG) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Column {
                Text("Debug Info", style = MaterialTheme.typography.labelSmall)
                Text("Build: ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
                Text("API: ${Build.VERSION.SDK_INT}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
```

---

## 📦 Release Guidelines

### Build Variants
```kotlin
android {
    buildTypes {
        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            
            buildConfigField("String", "API_BASE_URL", "\"https://api-dev.blokr.app\"")
            buildConfigField("boolean", "ENABLE_LOGGING", "true")
        }
        
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            
            buildConfigField("String", "API_BASE_URL", "\"https://api.blokr.app\"")
            buildConfigField("boolean", "ENABLE_LOGGING", "false")
        }
        
        create("beta") {
            initWith(getByName("release"))
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta"
            
            buildConfigField("String", "API_BASE_URL", "\"https://api-beta.blokr.app\"")
            buildConfigField("boolean", "ENABLE_LOGGING", "true")
        }
    }
}
```

### ProGuard Rules
```proguard
# Keep all classes used by AccessibilityService
-keep class * extends android.accessibilityservice.AccessibilityService

# Keep Room database classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep @dagger.hilt.android.AndroidEntryPoint class *

# Keep data classes used in API
-keep @kotlinx.serialization.Serializable class * {
    *;
}
```

---

## ✅ Code Review Checklist

### Before Committing
- [ ] All unit tests pass
- [ ] No lint warnings or errors
- [ ] No memory leaks detected
- [ ] Accessibility features tested
- [ ] Performance impact assessed
- [ ] Security implications reviewed
- [ ] Privacy compliance verified

### Pull Request Guidelines
1. **Title**: Clear, descriptive title (e.g., "Add blocking schedule UI with Material Design 3")
2. **Description**: What changed and why
3. **Testing**: How was this tested?
4. **Screenshots**: For UI changes
5. **Breaking Changes**: Document any breaking changes
6. **Checklist**: Use the code review checklist

---

## 🛠️ Common Issues & Solutions

### AccessibilityService Not Working
```kotlin
// Check if service is enabled
private fun isAccessibilityServiceEnabled(): Boolean {
    val service = "${packageName}/${AccessibilityBlockingService::class.java.canonicalName}"
    val enabledServices = Settings.Secure.getString(
        contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    )
    return enabledServices?.contains(service) == true
}

// Guide user to enable service
private fun showAccessibilityServiceGuide() {
    AlertDialog.Builder(this)
        .setTitle("Enable Accessibility Service")
        .setMessage("To block apps effectively, please enable Blokr in Accessibility Settings...")
        .setPositiveButton("Open Settings") { _, _ ->
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        .show()
}
```

### Battery Optimization Issues
```kotlin
// Request battery optimization exemption
@RequiresApi(Build.VERSION_CODES.M)
private fun requestBatteryOptimizationExemption() {
    val intent = Intent().apply {
        action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
        data = Uri.parse("package:$packageName")
    }
    
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    }
}
```

### Room Database Migration
```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "ALTER TABLE blocked_apps ADD COLUMN icon_uri TEXT"
        )
    }
}

@Database(
    entities = [BlockedAppEntity::class],
    version = 2,
    exportSchema = true
)
abstract class BlokrDatabase : RoomDatabase() {
    companion object {
        fun buildDatabase(context: Context): BlokrDatabase {
            return Room.databaseBuilder(context, BlokrDatabase::class.java, "blokr.db")
                .addMigrations(MIGRATION_1_2)
                .build()
        }
    }
}
```

---

## 🔗 Useful Resources

### Documentation
- [Android Accessibility Guide](https://developer.android.com/guide/topics/ui/accessibility)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Room Database Guide](https://developer.android.com/training/data-storage/room)
- [WorkManager Documentation](https://developer.android.com/topic/libraries/architecture/workmanager)

### Design Resources
- [Material Design 3](https://m3.material.io/)
- [Android Design Guidelines](https://developer.android.com/design)
- [Accessibility Guidelines](https://developer.android.com/guide/topics/ui/accessibility/principles)

### Testing Tools
- [Espresso Testing](https://developer.android.com/training/testing/espresso)
- [Compose Testing](https://developer.android.com/jetpack/compose/testing)
- [MockK Documentation](https://mockk.io/)

---

*This document is living and should be updated as the project evolves. Always refer to the latest version when developing new features.*