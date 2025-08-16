# Development Workflow

## 🔄 Git Workflow

### Branch Strategy

We follow a **Git Flow** inspired workflow with the following branch structure:

```
main (production-ready code)
├── develop (integration branch)
├── feature/feature-name (new features)
├── bugfix/issue-description (bug fixes)
├── hotfix/critical-fix (urgent production fixes)
└── release/version-number (release preparation)
```

#### Branch Types

1. **main**: Production-ready code, tagged releases only
2. **develop**: Latest development changes, integration branch
3. **feature/**: New features, branched from `develop`
4. **bugfix/**: Bug fixes, branched from `develop`
5. **hotfix/**: Critical fixes, branched from `main`
6. **release/**: Release preparation, branched from `develop`

### Workflow Steps

#### Starting New Feature
```bash
# Create and switch to feature branch
git checkout develop
git pull origin develop
git checkout -b feature/app-blocking-ui

# Work on feature...
git add .
git commit -m "feat: add app blocking toggle UI

- Add toggle switch component for blocking apps
- Implement state management for app blocking
- Update UI to reflect blocking status"

# Push feature branch
git push -u origin feature/app-blocking-ui
```

#### Code Review Process
1. **Create Pull Request**: From feature branch to `develop`
2. **Code Review**: At least one reviewer required
3. **CI/CD Checks**: All automated checks must pass
4. **Merge**: Squash and merge into `develop`

#### Release Process
```bash
# Create release branch
git checkout develop
git checkout -b release/1.1.0

# Update version numbers, changelog
# Final testing and bug fixes

# Merge to main
git checkout main
git merge release/1.1.0
git tag -a v1.1.0 -m "Release version 1.1.0"

# Merge back to develop
git checkout develop
git merge release/1.1.0

# Clean up
git branch -d release/1.1.0
```

## 📝 Commit Message Convention

### Format
```
<type>(<scope>): <description>

[optional body]

[optional footer(s)]
```

### Types
- **feat**: New feature
- **fix**: Bug fix
- **docs**: Documentation changes
- **style**: Code style changes (formatting, etc.)
- **refactor**: Code refactoring
- **test**: Adding or updating tests
- **chore**: Maintenance tasks
- **perf**: Performance improvements
- **ci**: CI/CD changes

### Examples
```bash
# Feature commit
git commit -m "feat(blocking): implement scheduled blocking functionality

- Add BlockingSchedule entity and DAO
- Implement WorkManager for scheduled blocking
- Create schedule management UI screens
- Add time picker for schedule configuration

Fixes #123"

# Bug fix commit
git commit -m "fix(accessibility): resolve service disconnection issue

The accessibility service was being killed by system battery 
optimization. Added proper handling for service lifecycle and 
battery optimization exemption guidance.

Closes #456"

# Documentation commit
git commit -m "docs: update setup guide with new dependency requirements"

# Refactoring commit
git commit -m "refactor(viewmodel): extract common state management logic

- Create BaseViewModel with common state handling
- Update all ViewModels to extend BaseViewModel
- Remove duplicate state management code"
```

## 🏗️ Code Standards

### Kotlin Code Style

#### File Structure
```kotlin
// File header (optional)
/*
 * Copyright (c) 2024 MicroAppLab
 * Blokr - Focus & Productivity App
 */

// Package declaration
package com.microapplab.blokr.presentation.screens.dashboard

// Imports - grouped and sorted
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.microapplab.blokr.domain.models.BlockedApp

// Class/interface declaration
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: BlockedAppsRepository
) : ViewModel() {
    // Implementation
}
```

#### Naming Conventions
```kotlin
// Classes: PascalCase
class BlockingEngine
class AccessibilityBlockingService

// Functions and variables: camelCase
fun startBlockingSession()
val isBlocking: Boolean
private val blockedApps = mutableListOf<String>()

// Constants: SCREAMING_SNAKE_CASE
companion object {
    private const val DEFAULT_BLOCK_DURATION = 30 * 60 * 1000L
    private const val TAG = "BlokrEngine"
}

// Package names: lowercase with dots
package com.microapplab.blokr.data.repositories
```

#### Function Structure
```kotlin
// ✅ GOOD - Clear, single responsibility
suspend fun startBlockingSession(
    apps: List<String>,
    duration: Long = DEFAULT_DURATION
): Result<FocusSession> {
    return try {
        val session = FocusSession(
            startTime = System.currentTimeMillis(),
            blockedApps = apps,
            targetDuration = duration
        )
        
        focusSessionDao.insert(session.toEntity())
        blockingEngine.activateBlocking(apps)
        
        Result.success(session)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to start blocking session", e)
        Result.failure(e)
    }
}

// ❌ BAD - Too many responsibilities
fun handleEverything(apps: List<String>) {
    // Database operations
    // UI updates
    // Service calls
    // Error handling
    // Analytics
    // etc...
}
```

### Jetpack Compose Guidelines

#### Composable Structure
```kotlin
// ✅ GOOD - Stateless, reusable composable
@Composable
fun BlockedAppCard(
    app: BlockedApp,
    onToggleBlock: (String) -> Unit,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = { onAppClick(app.packageName) }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppInfo(
                name = app.displayName,
                packageName = app.packageName,
                iconUri = app.iconUri
            )
            
            BlockToggleSwitch(
                isBlocked = app.isBlocked,
                onToggle = { onToggleBlock(app.packageName) }
            )
        }
    }
}

// ✅ GOOD - Extract reusable components
@Composable
private fun AppInfo(
    name: String,
    packageName: String,
    iconUri: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = iconUri,
            contentDescription = name,
            modifier = Modifier.size(48.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

#### State Management
```kotlin
// ✅ GOOD - Clear state structure
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val blockedAppsRepository: BlockedAppsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    fun onEvent(event: DashboardEvent) {
        when (event) {
            is DashboardEvent.ToggleAppBlocking -> toggleAppBlocking(event.packageName)
            is DashboardEvent.StartFocusSession -> startFocusSession(event.apps, event.duration)
            is DashboardEvent.RefreshData -> loadDashboardData()
        }
    }
    
    private fun toggleAppBlocking(packageName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                blockedAppsRepository.toggleAppBlocking(packageName)
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "Failed to toggle app blocking: ${e.message}"
                    )
                }
            }
        }
    }
}

// State and Event classes
data class DashboardUiState(
    val blockedApps: List<BlockedApp> = emptyList(),
    val currentSession: FocusSession? = null,
    val statistics: FocusStatistics = FocusStatistics(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed class DashboardEvent {
    data class ToggleAppBlocking(val packageName: String) : DashboardEvent()
    data class StartFocusSession(val apps: List<String>, val duration: Long) : DashboardEvent()
    object RefreshData : DashboardEvent()
}
```

### Database Guidelines

#### Entity Definition
```kotlin
// ✅ GOOD - Clear entity with proper annotations
@Entity(
    tableName = "blocked_apps",
    indices = [
        Index(value = ["packageName"], unique = true),
        Index(value = ["isBlocked"])
    ]
)
data class BlockedAppEntity(
    @PrimaryKey 
    val packageName: String,
    
    @ColumnInfo(name = "display_name")
    val displayName: String,
    
    @ColumnInfo(name = "is_blocked")
    val isBlocked: Boolean = false,
    
    @ColumnInfo(name = "block_type")
    val blockType: String = BlockType.MANUAL.name,
    
    @ColumnInfo(name = "icon_uri")
    val iconUri: String? = null,
    
    @ColumnInfo(name = "last_used")
    val lastUsed: Long? = null,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
```

#### DAO Implementation
```kotlin
// ✅ GOOD - Comprehensive DAO with proper queries
@Dao
interface BlockedAppDao {
    
    @Query("SELECT * FROM blocked_apps ORDER BY display_name ASC")
    fun getAllAppsFlow(): Flow<List<BlockedAppEntity>>
    
    @Query("SELECT * FROM blocked_apps WHERE is_blocked = 1")
    fun getBlockedAppsFlow(): Flow<List<BlockedAppEntity>>
    
    @Query("SELECT is_blocked FROM blocked_apps WHERE packageName = :packageName")
    suspend fun isAppBlocked(packageName: String): Boolean?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: BlockedAppEntity)
    
    @Update
    suspend fun updateApp(app: BlockedAppEntity)
    
    @Delete
    suspend fun deleteApp(app: BlockedAppEntity)
    
    @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
    suspend fun deleteAppByPackage(packageName: String)
    
    @Transaction
    suspend fun updateMultipleApps(apps: List<BlockedAppEntity>) {
        apps.forEach { updateApp(it) }
    }
}
```

## 🧪 Testing Workflow

### Test Strategy

#### Test Pyramid
```
    E2E Tests (10%)
   ┌─────────────┐
  │  Integration │ (20%)
 ┌─────────────────┐
│   Unit Tests    │ (70%)
└─────────────────┘
```

#### Testing Commands
```bash
# Run all unit tests
./gradlew test

# Run tests for specific variant
./gradlew testDebugUnitTest

# Run instrumented tests
./gradlew connectedAndroidTest

# Generate test coverage report
./gradlew jacocoTestReport

# Run specific test class
./gradlew test --tests "BlockingEngineTest"

# Run tests with verbose output
./gradlew test --info
```

### Unit Testing Guidelines

#### Test Structure
```kotlin
// ✅ GOOD - Clear test structure with AAA pattern
class BlockingEngineTest {
    
    @Mock
    private lateinit var blockedAppsRepository: BlockedAppsRepository
    
    @Mock
    private lateinit var accessibilityUtils: AccessibilityUtils
    
    private lateinit var blockingEngine: BlockingEngine
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        blockingEngine = BlockingEngine(blockedAppsRepository, accessibilityUtils)
    }
    
    @Test
    fun `handleAppLaunch should block app when app is in blocked list`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        whenever(blockedAppsRepository.isAppBlocked(packageName)).thenReturn(true)
        
        // Act
        val result = blockingEngine.handleAppLaunch(packageName)
        
        // Assert
        assertTrue(result)
        verify(accessibilityUtils).showBlockScreen(packageName)
    }
    
    @Test
    fun `handleAppLaunch should allow app when app is not blocked`() = runTest {
        // Arrange
        val packageName = "com.calculator.android"
        whenever(blockedAppsRepository.isAppBlocked(packageName)).thenReturn(false)
        
        // Act
        val result = blockingEngine.handleAppLaunch(packageName)
        
        // Assert
        assertFalse(result)
        verify(accessibilityUtils, never()).showBlockScreen(any())
    }
}
```

### Code Review Checklist

#### Functionality
- [ ] Code solves the intended problem
- [ ] Edge cases are handled properly
- [ ] Error handling is appropriate
- [ ] Performance implications considered

#### Code Quality
- [ ] Follows project coding standards
- [ ] Names are clear and descriptive
- [ ] Functions have single responsibility
- [ ] No code duplication
- [ ] Comments explain "why" not "what"

#### Testing
- [ ] Unit tests cover new functionality
- [ ] Tests are readable and maintainable
- [ ] Edge cases are tested
- [ ] Mock usage is appropriate

#### Android Specific
- [ ] Proper lifecycle handling
- [ ] Memory leaks prevented
- [ ] Accessibility considered
- [ ] Performance optimized
- [ ] Security implications reviewed

## 🔍 Code Quality Tools

### Static Analysis

#### Lint Configuration
```kotlin
// In app/build.gradle.kts
android {
    lint {
        abortOnError = false
        checkReleaseBuilds = true
        
        disable += setOf(
            "InvalidPackage",  // Disable for third-party libraries
            "UnusedResources"  // Handle manually
        )
        
        enable += setOf(
            "RtlHardcoded",
            "RtlCompat",
            "RtlEnabled"
        )
        
        warningsAsErrors = true
        htmlReport = true
        xmlReport = true
    }
}
```

#### Running Quality Checks
```bash
# Lint check
./gradlew lint

# Detekt (static analysis)
./gradlew detekt

# Check code formatting
./gradlew ktlintCheck

# Auto-format code
./gradlew ktlintFormat
```

### Documentation Standards

#### KDoc Comments
```kotlin
/**
 * Manages the core blocking functionality for the Blokr app.
 * 
 * This class handles app launch detection, blocking decisions, and
 * coordination with the accessibility service to implement blocking.
 * 
 * @param blockedAppsRepository Repository for accessing blocked app data
 * @param accessibilityUtils Utility for accessibility service operations
 */
class BlockingEngine @Inject constructor(
    private val blockedAppsRepository: BlockedAppsRepository,
    private val accessibilityUtils: AccessibilityUtils
) {
    
    /**
     * Handles an app launch attempt and determines if it should be blocked.
     * 
     * @param packageName The package name of the app being launched
     * @return true if the app launch was blocked, false if allowed
     * @throws SecurityException if accessibility service is not available
     */
    suspend fun handleAppLaunch(packageName: String): Boolean {
        // Implementation
    }
}
```

## 🚀 Continuous Integration

### GitHub Actions Workflow

```yaml
# .github/workflows/ci.yml
name: CI

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 11
      uses: actions/setup-java@v3
      with:
        java-version: '11'
        distribution: 'adopt'
    
    - name: Cache Gradle packages
      uses: actions/cache@v3
      with:
        path: |
          ~/.gradle/caches
          ~/.gradle/wrapper
        key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*', '**/gradle-wrapper.properties') }}
        restore-keys: |
          ${{ runner.os }}-gradle-
    
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    
    - name: Run tests
      run: ./gradlew test
    
    - name: Run lint
      run: ./gradlew lint
    
    - name: Upload test results
      uses: actions/upload-artifact@v3
      if: always()
      with:
        name: test-results
        path: app/build/reports/tests/
    
    - name: Upload lint results
      uses: actions/upload-artifact@v3
      if: always()
      with:
        name: lint-results
        path: app/build/reports/lint-results.html
```

### Pre-commit Hooks

```bash
# Install pre-commit hooks
# .git/hooks/pre-commit
#!/bin/sh

# Run tests
./gradlew test
if [ $? -ne 0 ]; then
    echo "Tests failed, commit aborted"
    exit 1
fi

# Run lint
./gradlew lint
if [ $? -ne 0 ]; then
    echo "Lint failed, commit aborted"
    exit 1
fi

# Format code
./gradlew ktlintFormat

echo "Pre-commit checks passed"
```

---

**Development Standards**: Clean Code, SOLID Principles, TDD  
**Code Review**: Required for all changes  
**Last Updated**: 2025-08-16