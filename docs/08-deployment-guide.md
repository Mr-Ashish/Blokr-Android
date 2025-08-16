# Deployment Guide

## 🚀 Overview

This guide covers the complete deployment and release process for Blokr Android, including build configurations, signing, distribution channels, and release management procedures.

## 📋 Release Types

### Build Variants

#### Debug Build
- **Purpose**: Development and testing
- **Package ID**: `com.microapplab.blokr.debug`
- **Signing**: Debug keystore (auto-generated)
- **Obfuscation**: Disabled
- **Logging**: Enabled

#### Beta Build
- **Purpose**: Internal testing and stakeholder preview
- **Package ID**: `com.microapplab.blokr.beta`
- **Signing**: Release keystore
- **Obfuscation**: Enabled
- **Logging**: Limited

#### Release Build
- **Purpose**: Production deployment
- **Package ID**: `com.microapplab.blokr`
- **Signing**: Release keystore
- **Obfuscation**: Full R8 optimization
- **Logging**: Disabled

## 🔐 Code Signing Setup

### Keystore Generation

#### Create Release Keystore
```bash
# Generate new keystore (one-time setup)
keytool -genkey -v -keystore blokr-release.keystore \
  -alias blokr-release-key \
  -keyalg RSA \
  -keysize 2048 \
  -validity 25000 \
  -storepass $KEYSTORE_PASSWORD \
  -keypass $KEY_PASSWORD \
  -dname "CN=Blokr,OU=MicroAppLab,O=MicroAppLab,L=City,S=State,C=US"
```

#### Keystore Information
```properties
# Store in secure location, never commit to repository
Keystore file: blokr-release.keystore
Alias: blokr-release-key
Validity: 25000 days (~68 years)
Algorithm: RSA 2048-bit
```

### Signing Configuration

#### Gradle Signing Setup
```kotlin
// app/build.gradle.kts
android {
    signingConfigs {
        create("release") {
            storeFile = file(project.findProperty("BLOKR_STORE_FILE") ?: "path/to/keystore")
            storePassword = project.findProperty("BLOKR_STORE_PASSWORD") as String? ?: ""
            keyAlias = project.findProperty("BLOKR_KEY_ALIAS") as String? ?: ""
            keyPassword = project.findProperty("BLOKR_KEY_PASSWORD") as String? ?: ""
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        
        getByName("beta") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

#### Environment Variables
```bash
# Set these environment variables or add to gradle.properties (encrypted)
export BLOKR_STORE_FILE="/secure/path/to/blokr-release.keystore"
export BLOKR_STORE_PASSWORD="your_keystore_password"
export BLOKR_KEY_ALIAS="blokr-release-key"
export BLOKR_KEY_PASSWORD="your_key_password"
```

#### Local Properties (Secure)
```properties
# gradle.properties (never commit passwords)
BLOKR_STORE_FILE=../keystore/blokr-release.keystore
BLOKR_STORE_PASSWORD=**encrypted_password**
BLOKR_KEY_ALIAS=blokr-release-key
BLOKR_KEY_PASSWORD=**encrypted_password**
```

## 🏗️ Build Process

### Pre-Build Checklist

#### Code Quality Verification
```bash
# Run comprehensive checks before building
./gradlew clean

# Lint check
./gradlew lint
# Ensure no critical lint errors

# Unit tests
./gradlew test
# All tests must pass

# Integration tests (if applicable)
./gradlew connectedAndroidTest

# Security scan
./gradlew dependencyCheckAnalyze
```

#### Version Management
```kotlin
// Update version in app/build.gradle.kts
android {
    defaultConfig {
        versionCode = 2  // Increment for each release
        versionName = "1.1.0"  // Semantic versioning
    }
}
```

### Build Commands

#### Debug Build
```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Output: app/build/outputs/apk/debug/app-debug.apk
```

#### Beta Build
```bash
# Build beta APK
./gradlew assembleBeta

# Build beta AAB (for internal testing)
./gradlew bundleBeta

# Output: 
# APK: app/build/outputs/apk/beta/app-beta.apk
# AAB: app/build/outputs/bundle/beta/app-beta.aab
```

#### Release Build
```bash
# Build release APK
./gradlew assembleRelease

# Build release AAB (for Play Store)
./gradlew bundleRelease

# Output:
# APK: app/build/outputs/apk/release/app-release.apk
# AAB: app/build/outputs/bundle/release/app-release.aab
```

### Advanced Build Options

#### Building with Custom Parameters
```bash
# Build with specific build number
./gradlew assembleRelease -PbuildNumber=42

# Build with custom API endpoint
./gradlew assembleRelease -PapiBaseUrl="https://api.custom.com"

# Build with analytics disabled
./gradlew assembleRelease -PenableAnalytics=false
```

#### Parallel Builds
```bash
# Build all variants in parallel
./gradlew assemble --parallel

# Build specific variants
./gradlew assembleBeta assembleRelease --parallel
```

## 📦 Package Optimization

### APK Analysis

#### Size Analysis
```bash
# Analyze APK size
./gradlew :app:analyzeReleaseBundle

# Generate size report
./gradlew :app:bundleReleaseSizeAnalysis
```

#### APK Content Analysis
```bash
# Extract and analyze APK contents
unzip -l app-release.apk

# Use Android Studio APK Analyzer
# File → Profile or Debug APK → Select APK file
```

### R8 Optimization

#### ProGuard Rules
```proguard
# app/proguard-rules.pro

# Keep application class
-keep public class com.microapplab.blokr.BlokrApplication

# Keep all AccessibilityService classes
-keep class * extends android.accessibilityservice.AccessibilityService {
    public protected *;
}

# Room database optimization
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Hilt DI optimization (when enabled)
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep @dagger.hilt.android.AndroidEntryPoint class * {
    *;
}

# Kotlin Serialization
-keep @kotlinx.serialization.Serializable class * {
    *;
}

# Keep Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Preserve line numbers for crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}
```

#### R8 Configuration
```kotlin
// app/build.gradle.kts
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            
            // Use full R8 optimization
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

## 📱 Distribution Channels

### Google Play Store

#### Play Console Setup
1. **Create App Listing**:
   - App name: "Blokr - Focus & Productivity"
   - Package name: `com.microapplab.blokr`
   - Category: Productivity
   - Content rating: Everyone

2. **Upload App Bundle**:
   ```bash
   # Build release AAB
   ./gradlew bundleRelease
   
   # Upload to Play Console → Production → Create new release
   # Upload: app/build/outputs/bundle/release/app-release.aab
   ```

3. **Release Notes Template**:
   ```markdown
   # Version 1.1.0
   
   ## New Features
   - Improved blocking reliability across all Android versions
   - Enhanced accessibility service performance
   - New motivational block screen messages
   
   ## Bug Fixes
   - Fixed issue with battery optimization detection
   - Resolved accessibility service restart issues
   - Improved app detection accuracy
   
   ## Performance
   - Reduced memory usage by 15%
   - Faster app launch time
   - Optimized database queries
   ```

#### Play Store Metadata
```yaml
# Store listing configuration
Title: "Blokr - Focus & Productivity"
Short Description: "Block distracting apps and websites to stay focused and productive"
Full Description: |
  Blokr helps you stay focused by blocking distracting apps and websites during your 
  work sessions. Unlike other blocking apps, Blokr uses compassionate messaging to 
  support your focus journey rather than punish you for distractions.
  
  Key Features:
  • Reliable app blocking across all Android devices
  • Motivational block screens with encouraging messages
  • Flexible scheduling for automatic blocking
  • Privacy-first design - all data stays on your device
  • Works with accessibility service for seamless blocking
  
Keywords: "focus, productivity, app blocker, website blocker, digital wellness"
```

### Internal Distribution

#### Firebase App Distribution
```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login to Firebase
firebase login

# Deploy to Firebase App Distribution
firebase appdistribution:distribute app/build/outputs/apk/beta/app-beta.apk \
  --app 1:123456789:android:abcdef \
  --groups "internal-testers,beta-users" \
  --release-notes "Beta version with new blocking features"
```

#### Direct APK Distribution
```bash
# Create signed APK for direct distribution
./gradlew assembleBeta

# Host APK securely
# Use secure file hosting with access controls
# Provide installation instructions with unknown sources warning
```

## 🔄 CI/CD Pipeline

### GitHub Actions Workflow

#### Release Pipeline
```yaml
# .github/workflows/release.yml
name: Release Build

on:
  push:
    tags:
      - 'v*'

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3
    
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
        key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*') }}
    
    - name: Extract version from tag
      id: version
      run: echo "::set-output name=version::${GITHUB_REF#refs/tags/v}"
    
    - name: Update version in build.gradle
      run: |
        sed -i "s/versionName = .*/versionName = \"${{ steps.version.outputs.version }}\"/" app/build.gradle.kts
    
    - name: Run tests
      run: ./gradlew test
    
    - name: Build Release AAB
      run: ./gradlew bundleRelease
      env:
        BLOKR_STORE_FILE: ${{ secrets.KEYSTORE_FILE }}
        BLOKR_STORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
        BLOKR_KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
        BLOKR_KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
    
    - name: Sign APK
      uses: r0adkll/sign-android-release@v1
      with:
        releaseDirectory: app/build/outputs/bundle/release
        signingKeyBase64: ${{ secrets.SIGNING_KEY }}
        alias: ${{ secrets.KEY_ALIAS }}
        keyStorePassword: ${{ secrets.KEYSTORE_PASSWORD }}
        keyPassword: ${{ secrets.KEY_PASSWORD }}
    
    - name: Upload to Play Store
      uses: r0adkll/upload-google-play@v1
      with:
        serviceAccountJsonPlainText: ${{ secrets.SERVICE_ACCOUNT_JSON }}
        packageName: com.microapplab.blokr
        releaseFiles: app/build/outputs/bundle/release/app-release.aab
        track: production
        status: completed
    
    - name: Create GitHub Release
      uses: actions/create-release@v1
      env:
        GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
      with:
        tag_name: ${{ github.ref }}
        release_name: Release ${{ steps.version.outputs.version }}
        body: |
          Release notes for version ${{ steps.version.outputs.version }}
          
          See CHANGELOG.md for details.
        draft: false
        prerelease: false
```

#### Beta Pipeline
```yaml
# .github/workflows/beta.yml
name: Beta Build

on:
  push:
    branches: [ develop ]

jobs:
  beta:
    runs-on: ubuntu-latest
    
    steps:
    - name: Checkout code
      uses: actions/checkout@v3
    
    - name: Set up JDK 11
      uses: actions/setup-java@v3
      with:
        java-version: '11'
        distribution: 'adopt'
    
    - name: Build Beta APK
      run: ./gradlew assembleBeta
    
    - name: Distribute via Firebase
      uses: wzieba/Firebase-Distribution-Github-Action@v1
      with:
        appId: ${{ secrets.FIREBASE_APP_ID }}
        token: ${{ secrets.FIREBASE_TOKEN }}
        groups: beta-testers
        file: app/build/outputs/apk/beta/app-beta.apk
```

### Security in CI/CD

#### Secrets Management
```bash
# GitHub Secrets to configure:
KEYSTORE_PASSWORD       # Keystore password
KEY_PASSWORD           # Key password  
KEY_ALIAS             # Key alias
SIGNING_KEY           # Base64 encoded keystore file
SERVICE_ACCOUNT_JSON  # Play Console service account
FIREBASE_TOKEN        # Firebase distribution token
FIREBASE_APP_ID       # Firebase app ID
```

#### Keystore Security
```bash
# Convert keystore to base64 for CI
base64 -i blokr-release.keystore | pbcopy

# Store in GitHub Secrets as SIGNING_KEY
# Decode in CI pipeline:
echo ${{ secrets.SIGNING_KEY }} | base64 --decode > keystore.jks
```

## 📋 Release Checklist

### Pre-Release Verification

#### Functional Testing
- [ ] All core features working correctly
- [ ] Accessibility service functions properly
- [ ] App blocking works across different scenarios
- [ ] UI/UX flows complete without errors
- [ ] Performance meets benchmarks

#### Technical Verification
- [ ] All unit tests pass
- [ ] Integration tests pass
- [ ] No critical lint warnings
- [ ] ProGuard/R8 optimization successful
- [ ] APK size within acceptable limits
- [ ] No hardcoded secrets or debug information

#### Compliance Verification
- [ ] Privacy policy updated
- [ ] Terms of service current
- [ ] App permissions justified and minimal
- [ ] Content rating appropriate
- [ ] Store listing accurate

### Release Process

#### Version Preparation
```bash
# 1. Update version numbers
# Edit app/build.gradle.kts
versionCode = 3
versionName = "1.2.0"

# 2. Update CHANGELOG.md
# Add release notes for new version

# 3. Update documentation
# Ensure all docs reflect current version

# 4. Create release branch
git checkout -b release/1.2.0
git add .
git commit -m "Prepare release 1.2.0"
```

#### Build and Test
```bash
# 5. Build and test release candidate
./gradlew clean
./gradlew test
./gradlew assembleRelease

# 6. Manual testing on multiple devices
# Test on different Android versions and OEMs

# 7. Performance testing
# Memory usage, battery consumption, startup time
```

#### Release Deployment
```bash
# 8. Tag release
git tag -a v1.2.0 -m "Release version 1.2.0"
git push origin v1.2.0

# 9. Deploy to production (automated via CI/CD)
# Monitor deployment status

# 10. Update store listing if needed
# Refresh screenshots, descriptions, etc.
```

### Post-Release

#### Monitoring
- [ ] Monitor crash reports
- [ ] Check app store reviews
- [ ] Analyze performance metrics
- [ ] Monitor user feedback channels

#### Rollback Plan
```bash
# If critical issues found:
# 1. Halt rollout in Play Console
# 2. Prepare hotfix branch
# 3. Build and test hotfix
# 4. Deploy hotfix as emergency release
```

## 📊 Release Metrics

### Key Performance Indicators
- **Crash-free Rate**: >99.5%
- **ANR Rate**: <0.1%
- **App Start Time**: <2 seconds cold start
- **Memory Usage**: <150MB peak
- **Battery Impact**: Minimal (accessibility service optimization)

### Monitoring Tools
```kotlin
// Crash reporting setup (when integrated)
class BlokrApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        if (!BuildConfig.DEBUG) {
            // Initialize crash reporting
            // FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
        }
    }
}
```

## 🔧 Troubleshooting Deployment

### Common Build Issues

#### Signing Problems
```bash
# Verify keystore
keytool -list -v -keystore blokr-release.keystore

# Check signing configuration
./gradlew assembleRelease --info | grep -i signing
```

#### R8/ProGuard Issues
```bash
# Debug obfuscation issues
./gradlew assembleRelease --debug

# Check mapping file
cat app/build/outputs/mapping/release/mapping.txt
```

#### Dependency Conflicts
```bash
# Check dependency tree
./gradlew :app:dependencies

# Resolve conflicts
./gradlew :app:dependencyInsight --dependency com.example.library
```

### Play Store Issues

#### Upload Problems
- Verify APK is signed correctly
- Check version code is higher than previous
- Ensure package name matches exactly
- Verify app bundle format

#### Review Process
- Respond to policy violations promptly
- Provide detailed explanations for permissions
- Update privacy policy links
- Address accessibility concerns

---

**Deployment Strategy**: Gradual rollout with monitoring  
**Release Frequency**: Bi-weekly for features, immediate for critical fixes  
**Last Updated**: 2025-08-16