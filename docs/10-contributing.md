# Contributing Guide

## 🤝 Welcome Contributors

Thank you for your interest in contributing to Blokr! This guide will help you understand our development process, coding standards, and how to submit contributions effectively.

## 📋 Getting Started

### Prerequisites

Before contributing, ensure you have:
- Read the [Project Overview](./01-project-overview.md)
- Completed the [Setup and Installation](./03-setup-and-installation.md)
- Familiarized yourself with the [Architecture](./02-architecture.md)
- Reviewed the [Development Workflow](./05-development-workflow.md)

### First Time Setup

```bash
# 1. Fork the repository
# Visit GitHub and fork the repository

# 2. Clone your fork
git clone https://github.com/YOUR_USERNAME/blokr-android.git
cd blokr-android

# 3. Add upstream remote
git remote add upstream https://github.com/microapplab/blokr-android.git

# 4. Install dependencies and build
./gradlew build
```

## 🎯 Ways to Contribute

### Code Contributions
- **Bug fixes**: Resolve issues from the issue tracker
- **Feature development**: Implement new functionality
- **Performance improvements**: Optimize existing code
- **Test coverage**: Add or improve tests
- **Code refactoring**: Improve code quality and maintainability

### Non-Code Contributions
- **Documentation**: Improve or expand documentation
- **Bug reports**: Report issues with detailed information
- **Feature requests**: Suggest new features with use cases
- **Testing**: Manual testing on different devices
- **UI/UX feedback**: Improve user experience

## 🔄 Development Process

### Issue Workflow

#### 1. Finding Issues
```bash
# Good first issues for beginners
- Label: "good first issue"
- Label: "help wanted"
- Label: "documentation"

# More complex issues
- Label: "enhancement"
- Label: "bug"
- Label: "performance"
```

#### 2. Claiming Issues
```markdown
# Comment on the issue:
"I'd like to work on this issue. Could you assign it to me?"

# Wait for assignment before starting work
```

#### 3. Issue Types and Templates

**Bug Report Template**:
```markdown
## Bug Description
A clear description of what the bug is.

## Steps to Reproduce
1. Go to '...'
2. Click on '....'
3. Scroll down to '....'
4. See error

## Expected Behavior
What you expected to happen.

## Actual Behavior
What actually happened.

## Environment
- OS: Android 11
- Device: Pixel 4
- App Version: 1.2.0

## Additional Context
Screenshots, logs, or other relevant information.
```

**Feature Request Template**:
```markdown
## Feature Description
A clear description of the feature you'd like to see.

## Problem Statement
What problem does this feature solve?

## Proposed Solution
How you envision this feature working.

## Alternatives Considered
Other solutions you've considered.

## Additional Context
Mockups, examples, or references.
```

### Branch Strategy

#### Branch Naming Convention
```bash
# Feature branches
feature/add-app-blocking-scheduler
feature/improve-accessibility-detection

# Bug fix branches
bugfix/fix-database-migration-crash
bugfix/resolve-memory-leak-viewmodel

# Documentation branches
docs/update-setup-guide
docs/add-api-documentation

# Refactoring branches
refactor/extract-blocking-logic
refactor/simplify-repository-interface
```

#### Creating Feature Branch
```bash
# 1. Update develop branch
git checkout develop
git pull upstream develop

# 2. Create feature branch
git checkout -b feature/your-feature-name

# 3. Work on your feature
# Make commits with descriptive messages

# 4. Keep branch updated
git fetch upstream
git rebase upstream/develop
```

### Commit Guidelines

#### Commit Message Format
```
<type>(<scope>): <description>

[optional body]

[optional footer(s)]
```

#### Commit Types
- **feat**: New feature
- **fix**: Bug fix
- **docs**: Documentation only changes
- **style**: Changes that don't affect code meaning (formatting, etc.)
- **refactor**: Code change that neither fixes a bug nor adds a feature
- **test**: Adding missing tests or correcting existing tests
- **chore**: Changes to build process or auxiliary tools

#### Examples
```bash
# Good commit messages
feat(blocking): add scheduled blocking functionality

fix(database): resolve migration crash on Android 11

docs(setup): update installation instructions for new dependencies

refactor(viewmodel): extract common state management logic

test(repository): add unit tests for BlockedAppsRepository

# Bad commit messages
fix stuff
update code
changes
WIP
```

#### Detailed Commit Example
```bash
git commit -m "feat(accessibility): implement OEM-specific battery optimization

- Add detection for Samsung, Xiaomi, and OnePlus devices
- Provide device-specific guidance for battery optimization
- Include fallback for generic Android devices
- Add user-friendly explanations for each OEM

Resolves #123
Closes #456"
```

## 🧪 Testing Requirements

### Before Submitting

#### Automated Tests
```bash
# Run all tests
./gradlew test

# Run specific test category
./gradlew testDebugUnitTest

# Run lint checks
./gradlew lint

# Check test coverage
./gradlew jacocoTestReport
```

#### Manual Testing
- [ ] Test on physical device (preferably)
- [ ] Verify accessibility service functionality
- [ ] Test app blocking across different scenarios
- [ ] Check UI on different screen sizes
- [ ] Verify battery optimization handling

### Writing Tests

#### Unit Test Example
```kotlin
class BlockingEngineTest {
    
    @Mock
    private lateinit var repository: BlockedAppsRepository
    
    @Mock
    private lateinit var accessibilityUtils: AccessibilityUtils
    
    private lateinit var blockingEngine: BlockingEngine
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        blockingEngine = BlockingEngine(repository, accessibilityUtils)
    }
    
    @Test
    fun `shouldBlockApp returns true when app is blocked`() = runTest {
        // Arrange
        val packageName = "com.instagram.android"
        whenever(repository.isAppBlocked(packageName)).thenReturn(true)
        
        // Act
        val result = blockingEngine.shouldBlockApp(packageName)
        
        // Assert
        assertTrue(result)
        verify(repository).isAppBlocked(packageName)
    }
}
```

#### UI Test Example
```kotlin
@RunWith(AndroidJUnit4::class)
class DashboardScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun dashboardScreen_displaysBlockedAppsCount() {
        // Arrange
        val state = DashboardUiState(appsBlocked = 5)
        
        // Act
        composeTestRule.setContent {
            DashboardScreen(state = state, onEvent = {})
        }
        
        // Assert
        composeTestRule.onNodeWithText("5 apps blocked").assertIsDisplayed()
    }
}
```

## 📝 Pull Request Process

### Pull Request Checklist

#### Before Creating PR
- [ ] Feature branch is up to date with develop
- [ ] All tests pass locally
- [ ] Code follows project style guidelines
- [ ] Documentation updated if needed
- [ ] No merge conflicts
- [ ] Commit messages follow convention

#### Creating Pull Request

**PR Title Format**:
```
<type>: <brief description>

# Examples:
feat: Add scheduled blocking functionality
fix: Resolve accessibility service crash on Samsung devices
docs: Update setup guide with new dependencies
```

**PR Description Template**:
```markdown
## Summary
Brief description of changes made.

## Changes Made
- [ ] Added feature X
- [ ] Fixed bug Y
- [ ] Updated documentation Z

## Testing
- [ ] Unit tests added/updated
- [ ] Manual testing completed
- [ ] Tested on device: [Device name/Android version]

## Screenshots (if applicable)
[Include screenshots for UI changes]

## Related Issues
Fixes #123
Relates to #456

## Checklist
- [ ] Code follows project style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] Tests pass locally
- [ ] No merge conflicts
```

### Code Review Process

#### Review Criteria
1. **Functionality**: Does the code work as intended?
2. **Code Quality**: Is the code clean, readable, and maintainable?
3. **Performance**: Are there any performance implications?
4. **Security**: Are there any security concerns?
5. **Testing**: Is the code properly tested?
6. **Documentation**: Is documentation updated as needed?

#### Responding to Review Feedback
```bash
# Make requested changes
git add .
git commit -m "address review feedback: improve error handling"

# Push changes to PR
git push origin feature/your-feature-name

# Respond to comments
# Thank reviewers and explain changes made
```

#### Review Response Example
```markdown
Thank you for the review! I've addressed the feedback:

1. **Error handling**: Added try-catch blocks around database operations
2. **Performance**: Moved heavy operations to background thread
3. **Testing**: Added unit tests for edge cases you mentioned

The latest commit addresses all your concerns. Please let me know if you need any clarification.
```

## 🎨 Code Style Guidelines

### Kotlin Style

#### File Organization
```kotlin
// 1. Copyright header (if applicable)
/*
 * Copyright (c) 2024 MicroAppLab
 */

// 2. Package declaration
package com.microapplab.blokr.feature.blocking

// 3. Imports (grouped and sorted)
import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// 4. Class declaration
@HiltViewModel
class BlockingViewModel @Inject constructor(
    private val repository: BlockingRepository
) : ViewModel() {
    // Implementation
}
```

#### Naming Conventions
```kotlin
// Classes: PascalCase
class BlockingEngine
interface BlockedAppsRepository

// Functions and variables: camelCase
fun startBlockingSession()
val isBlocking: Boolean
private val blockedApps = mutableListOf<String>()

// Constants: SCREAMING_SNAKE_CASE
companion object {
    private const val DEFAULT_DURATION = 30 * 60 * 1000L
    private const val TAG = "BlockingEngine"
}

// Packages: lowercase
package com.microapplab.blokr.domain.repositories
```

### Jetpack Compose Style

#### Composable Structure
```kotlin
// ✅ Good
@Composable
fun BlockedAppCard(
    app: BlockedApp,
    onToggleBlock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        // Content
    }
}

// ❌ Avoid
@Composable
fun BlockedAppCard(app: BlockedApp) {
    // Stateful composable with side effects
    var isBlocked by remember { mutableStateOf(app.isBlocked) }
    // Direct database access, side effects
}
```

### Documentation Standards

#### KDoc Comments
```kotlin
/**
 * Manages app blocking functionality for focus sessions.
 * 
 * This engine coordinates between the accessibility service, database,
 * and UI to provide seamless app blocking capabilities.
 * 
 * @param repository Repository for accessing blocked app data
 * @param accessibilityUtils Utility for accessibility service operations
 */
class BlockingEngine @Inject constructor(
    private val repository: BlockedAppsRepository,
    private val accessibilityUtils: AccessibilityUtils
) {
    
    /**
     * Checks if an app should be blocked based on current blocking state.
     * 
     * @param packageName The package name of the app to check
     * @return true if the app should be blocked, false otherwise
     * @throws SecurityException if accessibility service is not available
     */
    suspend fun shouldBlockApp(packageName: String): Boolean {
        // Implementation
    }
}
```

## 🐛 Bug Reporting Guidelines

### Effective Bug Reports

#### Information to Include
1. **Environment Details**:
   - Android version
   - Device model and manufacturer
   - App version
   - Build type (debug/release)

2. **Reproduction Steps**:
   - Exact steps to reproduce
   - What you expected to happen
   - What actually happened

3. **Supporting Evidence**:
   - Screenshots or screen recordings
   - Relevant log outputs
   - Crash reports if available

#### Bug Report Example
```markdown
## Bug: Accessibility service stops working after device restart

**Environment**:
- Device: Samsung Galaxy S21 (Android 12)
- App Version: 1.2.0 (release build)
- Accessibility Service: Enabled before restart

**Steps to Reproduce**:
1. Enable Blokr accessibility service
2. Verify app blocking works correctly
3. Restart device
4. Try to open blocked app (Instagram)
5. Observe that app opens without being blocked

**Expected Behavior**:
App should remain blocked after device restart

**Actual Behavior**:
Accessibility service appears enabled but doesn't block apps

**Logs**:
```
AccessibilityService: Service connected but not receiving events
BlockingEngine: No accessibility events detected
```

**Additional Context**:
- Issue only occurs on Samsung devices
- Works fine on Pixel devices
- Manually toggling accessibility service fixes the issue
```

## 🏆 Recognition and Community

### Contributor Recognition
- Contributors are acknowledged in release notes
- Significant contributions are highlighted in documentation
- Active contributors may be invited to core team discussions

### Community Guidelines
- Be respectful and inclusive
- Help other contributors
- Share knowledge and best practices
- Provide constructive feedback
- Follow code of conduct

### Getting Help
- **Discussions**: Use GitHub Discussions for questions
- **Code Review**: Request reviews for learning
- **Mentorship**: Reach out to maintainers for guidance
- **Documentation**: Refer to project documentation first

## 📚 Resources for Contributors

### Essential Reading
- [Android Development Best Practices](https://developer.android.com/guide)
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- [Jetpack Compose Guidelines](https://developer.android.com/jetpack/compose/guidelines)
- [Clean Architecture Principles](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)

### Tools and Extensions
- **Android Studio**: Latest stable version
- **ktlint**: Kotlin linting tool
- **detekt**: Static analysis for Kotlin
- **LeakCanary**: Memory leak detection

### Learning Resources
- **Codelab**: Android development tutorials
- **YouTube**: Android Developers channel
- **Books**: "Clean Code" by Robert Martin
- **Courses**: Android development courses

---

**Thank you for contributing to Blokr!** 🎯  
**Last Updated**: 2025-08-16