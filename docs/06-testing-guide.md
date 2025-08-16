# Testing Guide

## 🧪 Testing Strategy Overview

Blokr follows a comprehensive testing strategy based on the **Test Pyramid** approach to ensure reliability, performance, and maintainability of the blocking functionality.

### Test Pyramid Structure

```
        🔺 E2E Tests (5-10%)
       🔸🔸 Integration Tests (15-25%)
    🔹🔹🔹🔹 Unit Tests (70-80%)
```

#### Test Distribution
- **Unit Tests (70-80%)**: Fast, isolated tests for business logic
- **Integration Tests (15-25%)**: Database, repository, and service integration
- **End-to-End Tests (5-10%)**: Complete user workflows and critical paths

## 🎯 Testing Scope

### Core Functionality Testing
1. **App Blocking Logic**: Verify blocking decisions and accessibility service integration
2. **Database Operations**: Ensure data persistence and retrieval accuracy
3. **UI State Management**: Validate ViewModel state changes and UI updates
4. **Background Services**: Test WorkManager scheduling and accessibility service behavior
5. **User Workflows**: End-to-end testing of critical user journeys

### Performance Testing
- Memory usage monitoring
- Database query performance
- UI rendering performance
- Battery consumption impact

### Security Testing
- Data encryption verification
- Permission handling validation
- Privacy compliance checks

## 🔧 Testing Framework Setup

### Dependencies

#### Unit Testing Dependencies
```kotlin
// In app/build.gradle.kts
dependencies {
    // Core testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    
    // Mockito for mocking
    testImplementation("org.mockito:mockito-core:4.6.1")
    testImplementation("org.mockito.kotlin:mockito-kotlin:4.1.0")
    testImplementation("org.mockito:mockito-inline:4.6.1")
    
    // AndroidX testing
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("androidx.test:core:1.5.0")
    testImplementation("androidx.test.ext:junit:1.1.5")
    
    // Room testing
    testImplementation("androidx.room:room-testing:2.6.1")
    
    // Truth assertions
    testImplementation("com.google.truth:truth:1.1.4")
}
```

#### Integration Testing Dependencies
```kotlin
dependencies {
    // Instrumented testing
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.test:runner:1.5.2")
    androidTestImplementation("androidx.test:rules:1.5.0")
    
    // Compose testing
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    
    // Hilt testing (when enabled)
    androidTestImplementation("com.google.dagger:hilt-android-testing:2.44")
    kaptAndroidTest("com.google.dagger:hilt-android-compiler:2.44")
    
    // WorkManager testing
    androidTestImplementation("androidx.work:work-testing:2.9.0")
}
```

#### Debug Dependencies
```kotlin
dependencies {
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

## 🏗️ Unit Testing

### Repository Testing

#### Testing Repository Implementation
```kotlin
class BlockedAppsRepositoryImplTest {
    
    @Mock
    private lateinit var blockedAppDao: BlockedAppDao
    
    @Mock
    private lateinit var packageManagerUtils: PackageManagerUtils
    
    @Mock
    private lateinit var entityMapper: EntityMappers
    
    private lateinit var repository: BlockedAppsRepositoryImpl
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = BlockedAppsRepositoryImpl(
            blockedAppDao,
            packageManagerUtils,
            entityMapper
        )
    }
    
    @Test
    fun `getBlockedApps should return mapped domain models`() = runTest {
        // Arrange
        val entities = listOf(
            BlockedAppEntity("com.instagram.android", "Instagram", true),
            BlockedAppEntity("com.tiktok", "TikTok", true)
        )
        val domainModels = listOf(
            BlockedApp("com.instagram.android", "Instagram", true),
            BlockedApp("com.tiktok", "TikTok", true)
        )
        
        whenever(blockedAppDao.getBlockedAppsFlow()).thenReturn(flowOf(entities))
        whenever(entityMapper.toDomainModel(any<BlockedAppEntity>()))
            .thenReturn(domainModels[0], domainModels[1])
        
        // Act
        val result = repository.getBlockedApps().first()
        
        // Assert
        assertThat(result).isEqualTo(domainModels)
        verify(blockedAppDao).getBlockedAppsFlow()
    }
    
    @Test
    fun `toggleAppBlocking should update app blocking status`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        val currentApp = BlockedAppEntity(packageName, "Instagram", false)
        val expectedApp = currentApp.copy(isBlocked = true)
        
        whenever(blockedAppDao.getApp(packageName)).thenReturn(currentApp)
        
        // Act
        repository.toggleAppBlocking(packageName)
        
        // Assert
        verify(blockedAppDao).updateApp(expectedApp)
    }
    
    @Test
    fun `isAppBlocked should return correct blocking status`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        whenever(blockedAppDao.isAppBlocked(packageName)).thenReturn(true)
        
        // Act
        val result = repository.isAppBlocked(packageName)
        
        // Assert
        assertThat(result).isTrue()
    }
}
```

### ViewModel Testing

#### Testing ViewModel State Management
```kotlin
class DashboardViewModelTest {
    
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()
    
    @Mock
    private lateinit var blockedAppsRepository: BlockedAppsRepository
    
    @Mock
    private lateinit var focusSessionRepository: FocusSessionRepository
    
    private lateinit var viewModel: DashboardViewModel
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        
        // Setup default repository behavior
        whenever(blockedAppsRepository.getBlockedApps()).thenReturn(flowOf(emptyList()))
        whenever(focusSessionRepository.getTodayStatistics()).thenReturn(flowOf(FocusStatistics()))
        
        viewModel = DashboardViewModel(blockedAppsRepository, focusSessionRepository)
    }
    
    @Test
    fun `initial state should load dashboard data`() = runTest {
        // Arrange
        val blockedApps = listOf(
            BlockedApp("com.instagram.android", "Instagram", true),
            BlockedApp("com.tiktok", "TikTok", true)
        )
        val statistics = FocusStatistics(focusTimeToday = 120)
        
        whenever(blockedAppsRepository.getBlockedApps()).thenReturn(flowOf(blockedApps))
        whenever(focusSessionRepository.getTodayStatistics()).thenReturn(flowOf(statistics))
        
        // Act
        val newViewModel = DashboardViewModel(blockedAppsRepository, focusSessionRepository)
        advanceUntilIdle()
        
        // Assert
        val state = newViewModel.uiState.value
        assertThat(state.blockedApps).isEqualTo(blockedApps)
        assertThat(state.statistics).isEqualTo(statistics)
        assertThat(state.isLoading).isFalse()
    }
    
    @Test
    fun `onEvent ToggleAppBlocking should call repository`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        
        // Act
        viewModel.onEvent(DashboardEvent.ToggleAppBlocking(packageName))
        advanceUntilIdle()
        
        // Assert
        verify(blockedAppsRepository).toggleAppBlocking(packageName)
    }
    
    @Test
    fun `onEvent StartFocusSession should handle success`() = runTest {
        // Arrange
        val apps = listOf("com.instagram.android", "com.tiktok")
        val duration = 30 * 60 * 1000L
        val session = FocusSession(
            id = 1,
            startTime = System.currentTimeMillis(),
            blockedApps = apps,
            targetDuration = duration
        )
        
        whenever(focusSessionRepository.startFocusSession(apps, duration))
            .thenReturn(Result.success(session))
        
        // Act
        viewModel.onEvent(DashboardEvent.StartFocusSession(apps, duration))
        advanceUntilIdle()
        
        // Assert
        val state = viewModel.uiState.value
        assertThat(state.currentSession).isEqualTo(session)
        assertThat(state.errorMessage).isNull()
    }
    
    @Test
    fun `error handling should update error state`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        val errorMessage = "Network error"
        
        whenever(blockedAppsRepository.toggleAppBlocking(packageName))
            .thenThrow(RuntimeException(errorMessage))
        
        // Act
        viewModel.onEvent(DashboardEvent.ToggleAppBlocking(packageName))
        advanceUntilIdle()
        
        // Assert
        val state = viewModel.uiState.value
        assertThat(state.errorMessage).contains(errorMessage)
        assertThat(state.isLoading).isFalse()
    }
}
```

### Service Testing

#### Testing Blocking Engine
```kotlin
class BlockingEngineTest {
    
    @Mock
    private lateinit var blockedAppsRepository: BlockedAppsRepository
    
    @Mock
    private lateinit var accessibilityUtils: AccessibilityUtils
    
    @Mock
    private lateinit var overlayManager: BlockScreenOverlayService
    
    private lateinit var blockingEngine: BlockingEngine
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        blockingEngine = BlockingEngine(
            blockedAppsRepository,
            accessibilityUtils,
            overlayManager
        )
    }
    
    @Test
    fun `handleAppLaunch should block when app is blocked`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        whenever(blockedAppsRepository.isAppBlocked(packageName)).thenReturn(true)
        
        // Act
        val result = blockingEngine.handleAppLaunch(packageName)
        
        // Assert
        assertThat(result).isTrue()
        verify(overlayManager).showBlockScreen(packageName)
        verify(accessibilityUtils).navigateToHome()
    }
    
    @Test
    fun `handleAppLaunch should allow when app is not blocked`() = runTest {
        // Arrange
        val packageName = "com.calculator.android"
        whenever(blockedAppsRepository.isAppBlocked(packageName)).thenReturn(false)
        
        // Act
        val result = blockingEngine.handleAppLaunch(packageName)
        
        // Assert
        assertThat(result).isFalse()
        verify(overlayManager, never()).showBlockScreen(any())
        verify(accessibilityUtils, never()).navigateToHome()
    }
    
    @Test
    fun `startBlockingSession should activate blocking for specified apps`() = runTest {
        // Arrange
        val apps = listOf("com.instagram.android", "com.tiktok")
        val duration = 30 * 60 * 1000L
        
        // Act
        blockingEngine.startBlockingSession(apps, duration)
        advanceUntilIdle()
        
        // Assert
        val state = blockingEngine.blockingState.value
        assertThat(state.isActive).isTrue()
        assertThat(state.blockedApps).containsExactlyElementsIn(apps)
        assertThat(state.endTime).isGreaterThan(System.currentTimeMillis())
    }
}
```

## 🗄️ Database Testing

### Room Database Testing

#### Testing DAOs
```kotlin
@RunWith(AndroidJUnit4::class)
class BlockedAppDaoTest {
    
    private lateinit var database: BlokrDatabase
    private lateinit var dao: BlockedAppDao
    
    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, BlokrDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.blockedAppDao()
    }
    
    @After
    fun closeDb() {
        database.close()
    }
    
    @Test
    fun insertAndGetApp() = runTest {
        // Arrange
        val app = BlockedAppEntity(
            packageName = "com.instagram.android",
            displayName = "Instagram",
            isBlocked = true
        )
        
        // Act
        dao.insertApp(app)
        val retrievedApp = dao.getApp("com.instagram.android")
        
        // Assert
        assertThat(retrievedApp).isEqualTo(app)
    }
    
    @Test
    fun getBlockedAppsFlow_returnsOnlyBlockedApps() = runTest {
        // Arrange
        val blockedApp = BlockedAppEntity("com.instagram.android", "Instagram", true)
        val unblockedApp = BlockedAppEntity("com.calculator.android", "Calculator", false)
        
        dao.insertApp(blockedApp)
        dao.insertApp(unblockedApp)
        
        // Act & Assert
        dao.getBlockedAppsFlow().test {
            val blockedApps = awaitItem()
            assertThat(blockedApps).containsExactly(blockedApp)
            assertThat(blockedApps).doesNotContain(unblockedApp)
        }
    }
    
    @Test
    fun updateApp_changesBlockingStatus() = runTest {
        // Arrange
        val app = BlockedAppEntity("com.instagram.android", "Instagram", false)
        dao.insertApp(app)
        
        // Act
        val updatedApp = app.copy(isBlocked = true)
        dao.updateApp(updatedApp)
        
        // Assert
        val retrievedApp = dao.getApp("com.instagram.android")
        assertThat(retrievedApp?.isBlocked).isTrue()
    }
    
    @Test
    fun isAppBlocked_returnsCorrectStatus() = runTest {
        // Arrange
        val app = BlockedAppEntity("com.instagram.android", "Instagram", true)
        dao.insertApp(app)
        
        // Act & Assert
        assertThat(dao.isAppBlocked("com.instagram.android")).isTrue()
        assertThat(dao.isAppBlocked("com.nonexistent.app")).isNull()
    }
}
```

### Database Migration Testing

```kotlin
@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    
    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        BlokrDatabase::class.java
    )
    
    @Test
    fun migration1To2_addsIconUriColumn() {
        // Arrange - Create database with version 1
        var db = helper.createDatabase(TEST_DB_NAME, 1).apply {
            execSQL("INSERT INTO blocked_apps (packageName, display_name, is_blocked) VALUES ('com.test', 'Test', 1)")
            close()
        }
        
        // Act - Migrate to version 2
        db = helper.runMigrationsAndValidate(TEST_DB_NAME, 2, true, MIGRATION_1_2)
        
        // Assert - Verify new column exists
        val cursor = db.query("SELECT icon_uri FROM blocked_apps WHERE packageName = 'com.test'")
        assertThat(cursor.moveToFirst()).isTrue()
        assertThat(cursor.getColumnIndex("icon_uri")).isAtLeast(0)
        cursor.close()
    }
    
    companion object {
        private const val TEST_DB_NAME = "migration_test"
    }
}
```

## 🎨 UI Testing

### Compose Testing

#### Testing Composable Screens
```kotlin
@RunWith(AndroidJUnit4::class)
class DashboardScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun dashboardScreen_displaysBlockedApps() {
        // Arrange
        val blockedApps = listOf(
            BlockedApp("com.instagram.android", "Instagram", true),
            BlockedApp("com.tiktok", "TikTok", true)
        )
        val state = DashboardUiState(blockedApps = blockedApps)
        
        // Act
        composeTestRule.setContent {
            DashboardScreen(
                state = state,
                onEvent = {}
            )
        }
        
        // Assert
        composeTestRule.onNodeWithText("Instagram").assertIsDisplayed()
        composeTestRule.onNodeWithText("TikTok").assertIsDisplayed()
    }
    
    @Test
    fun dashboardScreen_toggleAppBlocking_callsOnEvent() {
        // Arrange
        val blockedApp = BlockedApp("com.instagram.android", "Instagram", true)
        val state = DashboardUiState(blockedApps = listOf(blockedApp))
        var capturedEvent: DashboardEvent? = null
        
        // Act
        composeTestRule.setContent {
            DashboardScreen(
                state = state,
                onEvent = { capturedEvent = it }
            )
        }
        
        // Toggle the switch
        composeTestRule.onNodeWithContentDescription("Toggle blocking for Instagram")
            .performClick()
        
        // Assert
        assertThat(capturedEvent).isInstanceOf(DashboardEvent.ToggleAppBlocking::class.java)
        val toggleEvent = capturedEvent as DashboardEvent.ToggleAppBlocking
        assertThat(toggleEvent.packageName).isEqualTo("com.instagram.android")
    }
    
    @Test
    fun dashboardScreen_showsErrorMessage_whenErrorOccurs() {
        // Arrange
        val state = DashboardUiState(errorMessage = "Failed to load apps")
        
        // Act
        composeTestRule.setContent {
            DashboardScreen(
                state = state,
                onEvent = {}
            )
        }
        
        // Assert
        composeTestRule.onNodeWithText("Failed to load apps").assertIsDisplayed()
    }
}
```

#### Testing Component Interactions
```kotlin
class BlockedAppCardTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun blockedAppCard_clickingCard_triggersOnAppClick() {
        // Arrange
        val app = BlockedApp("com.instagram.android", "Instagram", true)
        var clickedPackage: String? = null
        
        // Act
        composeTestRule.setContent {
            BlockedAppCard(
                app = app,
                onToggleBlock = {},
                onAppClick = { clickedPackage = it }
            )
        }
        
        composeTestRule.onNodeWithText("Instagram").performClick()
        
        // Assert
        assertThat(clickedPackage).isEqualTo("com.instagram.android")
    }
    
    @Test
    fun blockedAppCard_toggleSwitch_triggersOnToggleBlock() {
        // Arrange
        val app = BlockedApp("com.instagram.android", "Instagram", false)
        var toggledPackage: String? = null
        
        // Act
        composeTestRule.setContent {
            BlockedAppCard(
                app = app,
                onToggleBlock = { toggledPackage = it },
                onAppClick = {}
            )
        }
        
        composeTestRule.onNode(hasTestTag("toggle_switch")).performClick()
        
        // Assert
        assertThat(toggledPackage).isEqualTo("com.instagram.android")
    }
}
```

## 🔄 Integration Testing

### End-to-End Workflow Testing

```kotlin
@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class BlockingWorkflowTest {
    
    @get:Rule
    val hiltRule = HiltAndroidRule(this)
    
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()
    
    @Before
    fun setup() {
        hiltRule.inject()
    }
    
    @Test
    fun completeBlockingWorkflow_selectAppsAndStartSession() {
        // Navigate to app selection
        composeTestRule.onNodeWithText("Select Apps").performClick()
        
        // Select Instagram for blocking
        composeTestRule.onNodeWithText("Instagram").performClick()
        composeTestRule.onNodeWithContentDescription("Toggle blocking for com.instagram.android")
            .performClick()
        
        // Navigate to dashboard
        composeTestRule.onNodeWithContentDescription("Dashboard").performClick()
        
        // Verify Instagram is shown as blocked
        composeTestRule.onNodeWithText("Instagram").assertIsDisplayed()
        composeTestRule.onNode(
            hasText("Instagram") and hasAnyAncestor(hasTestTag("blocked_app_card"))
        ).assertExists()
        
        // Start a focus session
        composeTestRule.onNodeWithText("Start Focus Session").performClick()
        composeTestRule.onNodeWithText("30 minutes").performClick()
        composeTestRule.onNodeWithText("Start").performClick()
        
        // Verify focus session is active
        composeTestRule.onNodeWithText("Focus Session Active").assertIsDisplayed()
    }
}
```

### Service Integration Testing

```kotlin
@RunWith(AndroidJUnit4::class)
class AccessibilityServiceIntegrationTest {
    
    @Test
    fun accessibilityService_detectsAppLaunch_blocksCorrectly() {
        // This test requires accessibility service to be enabled
        // Typically run on dedicated test devices
        
        // Arrange - Enable Instagram blocking
        val testApps = listOf("com.instagram.android")
        // ... setup blocking configuration
        
        // Act - Simulate Instagram launch
        val intent = Intent().apply {
            setPackage("com.instagram.android")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        
        // Assert - Verify blocking behavior
        // ... verify overlay is shown
        // ... verify user is navigated to home screen
    }
}
```

## 📊 Performance Testing

### Memory Leak Testing

```kotlin
class MemoryLeakTest {
    
    @Test
    fun viewModel_properlyCleared_noMemoryLeak() {
        // Use LeakCanary or similar tools
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        
        scenario.moveToState(Lifecycle.State.DESTROYED)
        
        // Verify ViewModels are cleared
        // Assert no memory leaks
    }
}
```

### Database Performance Testing

```kotlin
class DatabasePerformanceTest {
    
    @Test
    fun bulkInsert_performance_withinAcceptableLimits() = runTest {
        // Arrange
        val apps = (1..1000).map { 
            BlockedAppEntity("com.test$it", "Test $it", false)
        }
        
        // Act
        val startTime = System.currentTimeMillis()
        dao.insertMultipleApps(apps)
        val endTime = System.currentTimeMillis()
        
        // Assert
        val duration = endTime - startTime
        assertThat(duration).isLessThan(1000) // Should complete within 1 second
    }
}
```

## 🚀 Running Tests

### Command Line Testing

```bash
# Run all unit tests
./gradlew test

# Run tests for specific variant
./gradlew testDebugUnitTest

# Run specific test class
./gradlew test --tests "*BlockingEngineTest"

# Run tests with coverage
./gradlew testDebugUnitTestCoverage

# Run instrumented tests
./gradlew connectedAndroidTest

# Run specific instrumented test
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.microapplab.blokr.DashboardScreenTest

# Run tests with verbose output
./gradlew test --info

# Run tests and generate reports
./gradlew test jacocoTestReport
```

### Android Studio Testing

1. **Run Single Test**:
   - Right-click on test method → "Run test"

2. **Run Test Class**:
   - Right-click on test class → "Run tests in class"

3. **Run All Tests**:
   - Right-click on test directory → "Run all tests"

4. **Debug Tests**:
   - Set breakpoints and use "Debug" instead of "Run"

### Continuous Integration Testing

```yaml
# GitHub Actions example
- name: Run Unit Tests
  run: ./gradlew test

- name: Run Instrumented Tests
  uses: reactivecircus/android-emulator-runner@v2
  with:
    api-level: 29
    script: ./gradlew connectedCheck

- name: Upload Test Results
  uses: actions/upload-artifact@v3
  if: always()
  with:
    name: test-results
    path: |
      app/build/reports/tests/
      app/build/reports/coverage/
```

## 📋 Testing Checklist

### Pre-Commit Testing
- [ ] All unit tests pass
- [ ] No critical lint warnings
- [ ] Code coverage meets minimum threshold (80%)
- [ ] Performance tests pass

### Pre-Release Testing
- [ ] All unit and integration tests pass
- [ ] End-to-end scenarios tested
- [ ] Accessibility testing completed
- [ ] Performance benchmarks met
- [ ] Security testing completed

### Post-Release Monitoring
- [ ] Crash reporting monitored
- [ ] Performance metrics tracked
- [ ] User feedback analyzed
- [ ] Test coverage maintained

---

**Testing Framework**: JUnit 4, Espresso, Compose Testing  
**Minimum Coverage**: 80% for core functionality  
**Last Updated**: 2025-08-16