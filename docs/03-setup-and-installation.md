# Setup and Installation Guide

## 📋 Prerequisites

### System Requirements
- **Operating System**: Windows 10+, macOS 10.14+, or Linux (Ubuntu 18.04+)
- **RAM**: Minimum 8GB, Recommended 16GB+
- **Storage**: At least 10GB free space for Android SDK and project files
- **Java**: JDK 11 or higher (automatically managed by Gradle)

### Required Software

#### 1. Android Studio
- **Version**: Android Studio Hedgehog (2023.1.1) or newer
- **Download**: [Android Studio Official](https://developer.android.com/studio)
- **Components to Install**:
  - Android SDK
  - Android SDK Platform-Tools
  - Android Virtual Device (AVD) support

#### 2. Git
- **Version**: Git 2.20+
- **Download**: [Git Official](https://git-scm.com/downloads)
- **Configuration**: Set up your name and email
  ```bash
  git config --global user.name "Your Name"
  git config --global user.email "your.email@example.com"
  ```

#### 3. JDK (Java Development Kit)
- **Version**: JDK 11 (recommended) or JDK 17
- **Note**: Android Studio includes a JDK, but you may want to install one globally
- **Download**: [OpenJDK](https://openjdk.org/install/) or [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)

## 🚀 Project Setup

### 1. Clone the Repository

```bash
# Clone the project repository
git clone https://github.com/microapplab/blokr-android.git
cd blokr-android

# Verify project structure
ls -la
```

### 2. Android SDK Setup

#### Configure SDK Path
1. Open Android Studio
2. Go to **File → Settings** (or **Android Studio → Preferences** on macOS)
3. Navigate to **Appearance & Behavior → System Settings → Android SDK**
4. Note the SDK Location path

#### Required SDK Components
Install these components via SDK Manager:

```bash
# Minimum required SDK platforms
- Android 14 (API level 34) - Target SDK
- Android 7.0 (API level 24) - Min SDK

# Build tools
- Android SDK Build-Tools 34.0.0+

# SDK Tools
- Android SDK Platform-Tools
- Android SDK Tools
- Android Emulator
```

### 3. Local Properties Configuration

Create `local.properties` file in the project root (if not exists):

```properties
# Android SDK location (replace with your actual path)
# Windows example
sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk

# macOS/Linux example
sdk.dir=/Users/YourUsername/Library/Android/sdk

# Optional: Specify custom JDK path
# org.gradle.java.home=/path/to/your/jdk
```

### 4. Gradle Configuration

#### Verify Gradle Wrapper
```bash
# Check Gradle wrapper version
./gradlew --version

# If needed, download dependencies
./gradlew build --info
```

#### Configure Gradle Properties (Optional)
Edit or create `gradle.properties`:

```properties
# Gradle JVM arguments for better performance
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=1024m

# Enable Gradle parallel execution
org.gradle.parallel=true

# Enable Gradle caching
org.gradle.caching=true

# Use AndroidX libraries
android.useAndroidX=true

# Enable Jetifier for legacy libraries
android.enableJetifier=true
```

## 🔧 Development Environment Setup

### 1. IDE Configuration

#### Android Studio Settings
1. **Code Style**:
   - Go to **Settings → Editor → Code Style → Kotlin**
   - Import the project's code style (if provided)
   - Set **Line separator**: LF (Unix and macOS)

2. **Plugins** (Install if not present):
   - Kotlin Multiplatform Mobile
   - Gradle
   - Android APK Support

3. **Build Variants**:
   - Open **Build Variants** panel
   - Select **debug** for development

#### Recommended IDE Plugins
```bash
# Essential plugins
- Kotlin
- Android
- Gradle

# Productivity plugins
- Rainbow Brackets
- Key Promoter X
- GitToolBox
- SonarLint
```

### 2. Device Setup

#### Physical Device (Recommended for Testing)
1. **Enable Developer Options**:
   - Go to **Settings → About Phone**
   - Tap **Build Number** 7 times
   - Navigate back to **Settings → Developer Options**

2. **Enable USB Debugging**:
   - In Developer Options, enable **USB Debugging**
   - Enable **Install via USB** (if available)

3. **Connect Device**:
   ```bash
   # Verify device connection
   adb devices
   
   # Should show your device listed
   ```

#### Android Emulator Setup
1. **Create AVD**:
   - Open **AVD Manager** in Android Studio
   - Create new Virtual Device
   - Choose **Pixel 4** or similar (API 24+ recommended)

2. **Emulator Configuration**:
   - **RAM**: 2GB minimum
   - **Storage**: 8GB+
   - **Graphics**: Hardware acceleration enabled

## 🏗️ Building the Project

### 1. Initial Build

```bash
# Clean and build the project
./gradlew clean build

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

### 2. Verify Installation

```bash
# Check build output
ls -la app/build/outputs/apk/debug/

# Run tests
./gradlew test

# Check lint issues
./gradlew lint
```

### 3. Common Build Issues

#### Issue: SDK Not Found
```bash
# Solution: Verify local.properties has correct SDK path
cat local.properties
```

#### Issue: Gradle Sync Failed
```bash
# Solution: Clean and retry
./gradlew clean
./gradlew build --refresh-dependencies
```

#### Issue: OutOfMemoryError
```bash
# Solution: Increase Gradle heap size in gradle.properties
org.gradle.jvmargs=-Xmx6144m
```

## 🚀 Running the Application

### 1. Debug Mode (Development)

```bash
# Method 1: Command line
./gradlew installDebug
adb shell am start -n com.microapplab.blokr.debug/.MainActivity

# Method 2: Android Studio
# Click "Run" button or press Shift+F10
```

### 2. Verify App Installation

#### Check Installed Package
```bash
# Verify app is installed
adb shell pm list packages | grep blokr

# Check app info
adb shell dumpsys package com.microapplab.blokr.debug
```

#### Test Core Functionality
1. **Launch App**: Verify app opens without crashes
2. **Navigation**: Test bottom navigation between screens
3. **Permissions**: Check if permission dialogs appear
4. **Database**: Verify app doesn't crash on first launch

## 🔐 Permissions and Services

### Required Permissions Setup

The app requires these permissions for core functionality:

#### 1. Accessibility Service
```bash
# Enable via Settings (manual step required)
Settings → Accessibility → Downloaded Apps → Blokr → Enable
```

#### 2. Device Admin (Optional)
```bash
# For enhanced blocking capabilities
Settings → Security → Device Administrators
```

#### 3. Battery Optimization Exemption
```bash
# Prevent app from being killed by system
Settings → Battery → Battery Optimization → All Apps → Blokr → Don't Optimize
```

### Verification Commands

```bash
# Check if accessibility service is enabled
adb shell settings get secure enabled_accessibility_services

# Check battery optimization status
adb shell dumpsys deviceidle whitelist

# Verify app permissions
adb shell pm dump com.microapplab.blokr.debug | grep permission
```

## 🛠️ Development Tools Setup

### 1. Database Inspection

#### Using Android Studio Database Inspector
1. Run app in debug mode
2. **View → Tool Windows → Database Inspector**
3. Connect to running app process
4. Browse Room database tables

#### Using ADB Commands
```bash
# Access app's database (requires root or debug build)
adb shell
run-as com.microapplab.blokr.debug
cd databases
sqlite3 blokr_database.db
.tables
```

### 2. Logging and Debugging

#### Enable Debug Logging
```bash
# Filter app logs
adb logcat | grep "Blokr"

# Filter by log level
adb logcat *:E | grep "com.microapplab.blokr"
```

#### Debug Build Features
- Extended logging enabled
- Debug overlay available
- Database inspector accessible
- Layout inspector enabled

### 3. Performance Monitoring

#### Memory Profiling
```bash
# Check app memory usage
adb shell dumpsys meminfo com.microapplab.blokr.debug

# Monitor memory in real-time
adb shell top -p $(adb shell pidof com.microapplab.blokr.debug)
```

## ✅ Setup Verification Checklist

### Environment Setup
- [ ] Android Studio installed and configured
- [ ] Android SDK (API 24-34) installed
- [ ] Git configured with user credentials
- [ ] Project cloned successfully
- [ ] local.properties configured correctly

### Build Verification
- [ ] `./gradlew clean build` completes successfully
- [ ] `./gradlew assembleDebug` generates APK
- [ ] `./gradlew test` runs without failures
- [ ] No critical lint warnings

### Device Setup
- [ ] USB debugging enabled on device/emulator
- [ ] Device detected by `adb devices`
- [ ] App installs successfully
- [ ] App launches without crashes

### Functionality Check
- [ ] Bottom navigation works
- [ ] Database operations work (no crashes on first launch)
- [ ] Accessibility service can be enabled
- [ ] Basic UI renders correctly

## 🆘 Troubleshooting Common Setup Issues

### Build Issues

#### Gradle Sync Problems
```bash
# Solution 1: Invalidate caches
# In Android Studio: File → Invalidate Caches and Restart

# Solution 2: Clean Gradle cache
rm -rf ~/.gradle/caches/
./gradlew clean build
```

#### Dependency Resolution
```bash
# Clear dependency cache
./gradlew build --refresh-dependencies

# Force dependency resolution
./gradlew build --rerun-tasks
```

### Device Connection Issues

#### ADB Not Detecting Device
```bash
# Restart ADB server
adb kill-server
adb start-server
adb devices

# Check USB drivers (Windows)
# Install device-specific USB drivers
```

#### Permission Denied on Device
```bash
# Revoke and re-grant USB debugging authorization
adb shell settings put global adb_enabled 0
adb shell settings put global adb_enabled 1
```

### App Installation Issues

#### Installation Failed
```bash
# Uninstall existing version
adb uninstall com.microapplab.blokr.debug

# Reinstall
./gradlew installDebug
```

#### Service Not Starting
```bash
# Check accessibility service status
adb shell settings get secure accessibility_enabled

# Manually enable accessibility service
# (Must be done through Settings UI)
```

## 📚 Next Steps

After successful setup:

1. **Read the [Architecture Guide](./02-architecture.md)** to understand the codebase
2. **Review [Development Workflow](./05-development-workflow.md)** for coding standards
3. **Check [Build Configuration](./04-build-configuration.md)** for advanced build options
4. **Explore [Testing Guide](./06-testing-guide.md)** for testing procedures

---

**Setup Support**: If you encounter issues not covered here, check the [Troubleshooting Guide](./09-troubleshooting.md)  
**Last Updated**: 2025-08-16