# Troubleshooting Guide

## 🔍 Common Issues and Solutions

This guide covers the most frequently encountered issues during development, testing, and deployment of the Blokr Android app, along with their solutions.

## 🏗️ Build and Compilation Issues

### Gradle Sync Failures

#### Issue: "Could not resolve dependencies"
```
> Could not resolve com.google.dagger:hilt-android:2.48
```

**Causes**:
- Network connectivity issues
- Repository access problems
- Version conflicts

**Solutions**:
```bash
# Solution 1: Clean and refresh dependencies
./gradlew clean
./gradlew build --refresh-dependencies

# Solution 2: Clear Gradle cache
rm -rf ~/.gradle/caches/
./gradlew build

# Solution 3: Check repository access
# In build.gradle.kts ensure repositories are configured:
repositories {
    google()
    mavenCentral()
}
```

#### Issue: "Plugin with id 'dagger.hilt.android.plugin' not found"
```
Plugin [id: 'dagger.hilt.android.plugin'] was not found
```

**Causes**:
- Hilt plugin not properly configured
- Version catalog mismatch

**Solutions**:
```kotlin
// Solution 1: Check libs.versions.toml
[plugins]
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }

// Solution 2: Apply plugin correctly in app/build.gradle.kts
plugins {
    alias(libs.plugins.hilt)
}

// Solution 3: Add to project-level build.gradle.kts
plugins {
    alias(libs.plugins.hilt) apply false
}
```

### Compilation Errors

#### Issue: "Unresolved reference: hiltViewModel"
```
Unresolved reference: hiltViewModel
```

**Causes**:
- Missing Hilt Compose navigation dependency
- Incorrect import statement

**Solutions**:
```kotlin
// Solution 1: Add dependency to build.gradle.kts
implementation(libs.androidx.hilt.navigation.compose)

// Solution 2: Correct import
import androidx.hilt.navigation.compose.hiltViewModel

// Solution 3: Alternative without Hilt
@Composable
fun MyScreen(viewModel: MyViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    // Use viewModel
}
```

#### Issue: Room database compilation errors
```
error: Cannot figure out how to read this field from a cursor
```

**Causes**:
- Missing type converters
- Incorrect entity definitions
- Column name mismatches

**Solutions**:
```kotlin
// Solution 1: Add type converters
@TypeConverters(ListConverters::class)
@Database(entities = [...], version = 1)
abstract class BlokrDatabase : RoomDatabase()

// Solution 2: Correct entity definition
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey 
    val packageName: String,
    
    @ColumnInfo(name = "display_name")  // Explicit column name
    val displayName: String
)

// Solution 3: Check DAO query syntax
@Query("SELECT * FROM blocked_apps WHERE is_blocked = :isBlocked")
suspend fun getBlockedApps(isBlocked: Boolean): List<BlockedAppEntity>
```

## 📱 Runtime Issues

### Accessibility Service Problems

#### Issue: Accessibility service not detecting app launches
```
BlockingEngine: App launch not detected for com.instagram.android
```

**Causes**:
- Accessibility service not enabled
- Service killed by system
- Incorrect event filtering

**Diagnostic Steps**:
```bash
# Check if accessibility service is enabled
adb shell settings get secure enabled_accessibility_services

# Check if service is running
adb shell ps | grep blokr

# Check accessibility events
adb shell dumpsys accessibility
```

**Solutions**:
```kotlin
// Solution 1: Verify service configuration
// In res/xml/accessibility_service_config.xml
<accessibility-service
    android:description="@string/accessibility_service_description"
    android:accessibilityEventTypes="typeWindowStateChanged"
    android:accessibilityFlags="flagDefault"
    android:canRetrieveWindowContent="false" />

// Solution 2: Handle service lifecycle properly
@AndroidEntryPoint
class AccessibilityBlockingService : AccessibilityService() {
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i(TAG, "Accessibility service connected")
        // Initialize blocking engine
    }
    
    override fun onInterrupt() {
        Log.w(TAG, "Accessibility service interrupted")
        // Handle interruption gracefully
    }
}

// Solution 3: Check for OEM-specific issues
private fun isAccessibilityServiceEnabled(): Boolean {
    val service = "${packageName}/${AccessibilityBlockingService::class.java.canonicalName}"
    val enabledServices = Settings.Secure.getString(
        contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    )
    return enabledServices?.contains(service) == true
}
```

#### Issue: Service stops working after device sleep
```
AccessibilityService stopped responding after device wake
```

**Causes**:
- Battery optimization killing service
- OEM-specific power management
- Service not properly handling power events

**Solutions**:
```kotlin
// Solution 1: Request battery optimization exemption
@RequiresApi(Build.VERSION_CODES.M)
private fun requestBatteryOptimizationExemption() {
    val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
    if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
        val intent = Intent().apply {
            action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
            data = Uri.parse("package:$packageName")
        }
        startActivity(intent)
    }
}

// Solution 2: Handle power state changes
class AccessibilityBlockingService : AccessibilityService() {
    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> handleScreenOff()
                Intent.ACTION_SCREEN_ON -> handleScreenOn()
            }
        }
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        registerReceiver(powerReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        })
    }
}

// Solution 3: OEM-specific workarounds
private fun handleOEMOptimizations() {
    val manufacturer = Build.MANUFACTURER.lowercase()
    when {
        manufacturer.contains("xiaomi") -> showXiaomiOptimizationSettings()
        manufacturer.contains("huawei") -> showHuaweiOptimizationSettings()
        manufacturer.contains("samsung") -> showSamsungOptimizationSettings()
        else -> showGenericOptimizationSettings()
    }
}
```

### Database Issues

#### Issue: Database locked exception
```
SQLiteDatabaseLockedException: database is locked
```

**Causes**:
- Multiple concurrent database operations
- Long-running transactions
- Improper connection handling

**Solutions**:
```kotlin
// Solution 1: Use proper transaction handling
@Dao
interface BlockedAppDao {
    @Transaction
    suspend fun updateMultipleApps(apps: List<BlockedAppEntity>) {
        apps.forEach { updateApp(it) }
    }
}

// Solution 2: Configure database properly
Room.databaseBuilder(context, BlokrDatabase::class.java, "blokr.db")
    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
    .setQueryExecutor(Executors.newFixedThreadPool(4))
    .build()

// Solution 3: Handle concurrent access
class DatabaseRepository @Inject constructor(
    private val database: BlokrDatabase
) {
    private val databaseMutex = Mutex()
    
    suspend fun performCriticalOperation() = databaseMutex.withLock {
        // Critical database operations
    }
}
```

#### Issue: Room schema migration failure
```
IllegalStateException: Room cannot verify the data integrity
```

**Causes**:
- Missing migration paths
- Schema changes without version increment
- Corrupted migration files

**Solutions**:
```kotlin
// Solution 1: Implement proper migrations
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE blocked_apps ADD COLUMN icon_uri TEXT")
    }
}

// Solution 2: Database builder with migrations
Room.databaseBuilder(context, BlokrDatabase::class.java, "blokr.db")
    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
    .build()

// Solution 3: Fallback for development (destructive)
Room.databaseBuilder(context, BlokrDatabase::class.java, "blokr.db")
    .fallbackToDestructiveMigration() // Only for debug builds
    .build()

// Solution 4: Export schemas for verification
android {
    room {
        schemaDirectory("$projectDir/schemas")
    }
}
```

### Performance Issues

#### Issue: App startup time too slow
```
Application startup takes >5 seconds
```

**Causes**:
- Heavy operations on main thread
- Large number of dependencies initialized at startup
- Database operations blocking UI

**Diagnostic Tools**:
```bash
# Profile app startup
adb shell am start -W -n com.microapplab.blokr/.MainActivity

# Monitor main thread operations
adb shell atrace --time=10 am gfx view res
```

**Solutions**:
```kotlin
// Solution 1: Lazy initialization
class BlokrApplication : Application() {
    
    // Lazy initialization of heavy components
    val blockingEngine by lazy { BlockingEngine.getInstance(this) }
    
    override fun onCreate() {
        super.onCreate()
        
        // Only initialize critical components
        initializeCriticalComponents()
        
        // Defer heavy initialization
        lifecycleScope.launch {
            initializeBackgroundComponents()
        }
    }
    
    private fun initializeCriticalComponents() {
        // Essential startup components only
    }
    
    private suspend fun initializeBackgroundComponents() {
        // Heavy components that can be initialized later
        withContext(Dispatchers.IO) {
            // Background initialization
        }
    }
}

// Solution 2: Database operations off main thread
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: BlockedAppsRepository
) : ViewModel() {
    
    init {
        // Load data asynchronously
        viewModelScope.launch {
            loadDashboardData()
        }
    }
    
    private suspend fun loadDashboardData() = withContext(Dispatchers.IO) {
        // Database operations on background thread
        val apps = repository.getBlockedApps().first()
        withContext(Dispatchers.Main) {
            // Update UI on main thread
            updateUIState(apps)
        }
    }
}
```

#### Issue: Memory leaks in ViewModels
```
Memory usage continuously increasing
```

**Diagnostic Tools**:
```bash
# Monitor memory usage
adb shell dumpsys meminfo com.microapplab.blokr

# Profile with Android Studio Memory Profiler
# Or use LeakCanary for automated detection
```

**Solutions**:
```kotlin
// Solution 1: Proper ViewModel cleanup
class DashboardViewModel : ViewModel() {
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()
    
    private var job: Job? = null
    
    override fun onCleared() {
        super.onCleared()
        job?.cancel()
        _state.value = DashboardState() // Clear state
    }
}

// Solution 2: Weak references for callbacks
class BlockingService {
    private var callback: WeakReference<BlockingCallback>? = null
    
    fun setCallback(callback: BlockingCallback) {
        this.callback = WeakReference(callback)
    }
    
    private fun notifyCallback() {
        callback?.get()?.onBlockingStateChanged()
    }
}

// Solution 3: Lifecycle-aware components
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val viewModel: DashboardViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Observe lifecycle-aware
        lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    // Handle state changes only when active
                }
            }
        }
    }
}
```

## 🔧 Development Environment Issues

### Android Studio Problems

#### Issue: Gradle sync very slow
```
Gradle sync takes >5 minutes
```

**Causes**:
- Large dependency tree
- Network issues
- Insufficient memory allocation

**Solutions**:
```properties
# Solution 1: Optimize Gradle properties
# gradle.properties
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=1024m
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.daemon=true

# Solution 2: Configure proxy if needed
# systemProp.https.proxyHost=proxy.company.com
# systemProp.https.proxyPort=8080

# Solution 3: Use offline mode for repeated syncs
# Gradle panel → Toggle Offline Mode
```

#### Issue: "Unable to resolve dependency"
```
Could not find androidx.compose:compose-bom:2024.12.01
```

**Solutions**:
```kotlin
// Solution 1: Check repository order
repositories {
    google()        // Must be first for AndroidX
    mavenCentral()
    gradlePluginPortal()
}

// Solution 2: Force dependency resolution
configurations.all {
    resolutionStrategy {
        force("androidx.compose:compose-bom:2024.12.01")
    }
}

// Solution 3: Clear dependency cache
./gradlew build --refresh-dependencies
```

### Emulator Issues

#### Issue: Emulator extremely slow
```
AVD takes >2 minutes to boot, apps run slowly
```

**Solutions**:
```bash
# Solution 1: Enable hardware acceleration
# Ensure Intel HAXM or Hyper-V is installed
# In AVD Manager → Advanced Settings → Enable Hardware Acceleration

# Solution 2: Allocate more resources
# RAM: 4GB minimum
# Internal Storage: 8GB+
# Graphics: Hardware acceleration enabled

# Solution 3: Use command line for faster boot
emulator -avd Pixel_4_API_30 -gpu host -memory 4096
```

#### Issue: Accessibility service doesn't work in emulator
```
Accessibility events not triggered in emulator
```

**Solutions**:
```bash
# Solution 1: Enable accessibility service manually
adb shell settings put secure enabled_accessibility_services com.microapplab.blokr/.core.services.AccessibilityBlockingService

# Solution 2: Use physical device for accessibility testing
# Emulators have limitations with accessibility services

# Solution 3: Mock accessibility events for testing
class MockAccessibilityEvent {
    fun simulateAppLaunch(packageName: String) {
        // Create mock event for testing
    }
}
```

## 🚀 Deployment Issues

### Signing Problems

#### Issue: "App not installed" on device
```
Package installer reports: INSTALL_PARSE_FAILED_NO_CERTIFICATES
```

**Causes**:
- APK not signed
- Conflicting signatures
- Debug vs release keystore mismatch

**Solutions**:
```bash
# Solution 1: Verify APK is signed
aapt dump badging app-release.apk | grep package

# Solution 2: Check signature
jarsigner -verify -verbose app-release.apk

# Solution 3: Uninstall existing version with different signature
adb uninstall com.microapplab.blokr
adb install app-release.apk

# Solution 4: Rebuild with correct signing
./gradlew clean assembleRelease
```

### Play Store Upload Issues

#### Issue: "Upload failed: APK signature verification failed"
```
Google Play Console: Your APK cannot be analyzed
```

**Solutions**:
```bash
# Solution 1: Verify keystore configuration
keytool -list -v -keystore blokr-release.keystore

# Solution 2: Check build configuration
android {
    signingConfigs {
        release {
            storeFile = file("path/to/keystore")
            storePassword = "password"
            keyAlias = "alias"
            keyPassword = "password"
        }
    }
}

# Solution 3: Use AAB instead of APK
./gradlew bundleRelease
# Upload .aab file instead of .apk
```

## 📋 Troubleshooting Checklist

### When App Crashes

#### Immediate Steps
1. **Collect crash logs**:
   ```bash
   # Get crash logs from device
   adb logcat | grep -E "(FATAL|AndroidRuntime)"
   
   # Or use Android Studio Logcat with filters
   ```

2. **Check stack trace**:
   - Identify the exact line causing crash
   - Look for null pointer exceptions
   - Check for missing permissions

3. **Reproduce crash**:
   - Try to reproduce with specific steps
   - Test on different devices/Android versions
   - Check if happens in debug vs release builds

#### Common Crash Patterns

```kotlin
// Pattern 1: Null pointer exception
// Problem: 
val result = repository.getData()!!.process() // Crash if null

// Solution:
val result = repository.getData()?.process() ?: return

// Pattern 2: Main thread database access
// Problem:
class MyRepository {
    fun getData() = database.dao().getData() // Crash if called from main thread
}

// Solution:
class MyRepository {
    suspend fun getData() = withContext(Dispatchers.IO) {
        database.dao().getData()
    }
}

// Pattern 3: Missing permission
// Problem:
fun startAccessibilityService() {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    startActivity(intent) // May crash if no activity can handle intent
}

// Solution:
fun startAccessibilityService() {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    if (intent.resolveActivity(packageManager) != null) {
        startActivity(intent)
    } else {
        // Handle case where no activity can handle the intent
        showError("Cannot open accessibility settings")
    }
}
```

### When App Won't Start

#### Diagnostic Steps
1. **Check installation**:
   ```bash
   adb shell pm list packages | grep blokr
   ```

2. **Check permissions**:
   ```bash
   adb shell pm dump com.microapplab.blokr | grep permission
   ```

3. **Check for conflicting apps**:
   ```bash
   # Uninstall all versions
   adb uninstall com.microapplab.blokr
   adb uninstall com.microapplab.blokr.debug
   adb uninstall com.microapplab.blokr.beta
   ```

4. **Clear app data**:
   ```bash
   adb shell pm clear com.microapplab.blokr
   ```

### When Features Don't Work

#### Accessibility Service Not Working
```bash
# Diagnostic commands
adb shell settings get secure accessibility_enabled
adb shell settings get secure enabled_accessibility_services
adb shell dumpsys accessibility

# Manual enable
adb shell settings put secure enabled_accessibility_services com.microapplab.blokr/.core.services.AccessibilityBlockingService:com.android.talkback/.TalkBackService
```

#### Database Issues
```bash
# Check database file
adb shell
run-as com.microapplab.blokr
ls databases/
sqlite3 blokr_database.db
.tables
.quit
```

#### Performance Issues
```bash
# Monitor performance
adb shell top -p $(adb shell pidof com.microapplab.blokr)
adb shell dumpsys meminfo com.microapplab.blokr
```

## 🆘 Getting Help

### Logging and Debugging

#### Enable Comprehensive Logging
```kotlin
// Debug build configuration
class BlokrApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        if (BuildConfig.DEBUG) {
            // Enable verbose logging
            Log.setLevel(Log.VERBOSE)
            
            // Enable strict mode
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build()
            )
        }
    }
}
```

#### Structured Logging
```kotlin
object Logger {
    private const val TAG = "Blokr"
    
    fun d(tag: String, message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) {
            Log.d("$TAG:$tag", message, throwable)
        }
    }
    
    fun e(tag: String, message: String, throwable: Throwable? = null) {
        Log.e("$TAG:$tag", message, throwable)
        // In production, send to crash reporting
    }
}
```

### Contact and Support

#### Internal Support
- **Development Team**: Check internal documentation
- **Code Reviews**: Submit PR with detailed description
- **Architecture Questions**: Consult CLAUDE.md guidelines

#### External Resources
- **Android Developer Documentation**: https://developer.android.com
- **Stack Overflow**: Tag questions with android, kotlin, jetpack-compose
- **GitHub Issues**: Use for bug reports and feature requests

#### Reporting Issues

```markdown
## Bug Report Template

**Environment**:
- OS Version: Android 10 (API 29)
- Device: Samsung Galaxy S10
- App Version: 1.2.0 (build 15)
- Build Type: Release

**Steps to Reproduce**:
1. Open app
2. Navigate to app selection
3. Select Instagram for blocking
4. Observe crash

**Expected Behavior**:
App should add Instagram to blocked list

**Actual Behavior**:
App crashes with NullPointerException

**Logs**:
```
[Include relevant logs]
```

**Additional Context**:
- Occurs only on Samsung devices
- Works fine in emulator
- Started after latest update
```

---

**Last Updated**: 2025-08-16  
**Troubleshooting Version**: 1.0  
**For urgent issues**: Check internal escalation procedures