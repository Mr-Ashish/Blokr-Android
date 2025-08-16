# Build Configuration and Dependencies

## 🏗️ Build System Overview

Blokr uses **Gradle with Kotlin DSL** for build configuration, providing type-safe and maintainable build scripts. The project follows modern Android development practices with version catalogs for dependency management.

## 📁 Build Configuration Files

### 1. Root Project Configuration

#### `settings.gradle.kts`
```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Blokr"
include(":app")
```

#### `build.gradle.kts` (Project level)
```kotlin
// Top-level build file for project-wide configurations
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
}
```

### 2. App Module Configuration

#### `app/build.gradle.kts`
The main application build configuration includes:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.room)
    id("kotlin-kapt")
    id("kotlin-parcelize")
}

android {
    namespace = "com.microapplab.blokr"
    compileSdk = 36
    
    defaultConfig {
        applicationId = "com.microapplab.blokr"
        minSdk = 24  // Android 7.0 (API level 24)
        targetSdk = 36  // Android 14 (API level 34)
        versionCode = 1
        versionName = "1.0"
        
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    
    // Additional configurations...
}
```

## 📦 Dependency Management

### Version Catalog (`gradle/libs.versions.toml`)

#### Version Declarations
```toml
[versions]
# Core Android
agp = "8.11.1"                    # Android Gradle Plugin
kotlin = "2.0.21"                 # Kotlin version
coreKtx = "1.10.1"               # AndroidX Core KTX

# Testing
junit = "4.13.2"                  # JUnit 4
junitVersion = "1.1.5"           # AndroidX JUnit
espressoCore = "3.5.1"           # Espresso testing

# UI Framework
composeBom = "2024.12.01"        # Jetpack Compose BOM
activityCompose = "1.8.2"        # Activity Compose
navigationCompose = "2.7.4"      # Navigation Compose

# Database & Storage
room = "2.6.1"                   # Room database
datastore = "1.0.0"              # DataStore preferences

# Background Processing
work = "2.9.0"                   # WorkManager

# Dependency Injection
hilt = "2.44"                    # Hilt (currently disabled)

# Serialization & Utils
kotlinxSerialization = "1.6.2"   # Kotlin Serialization
coil = "2.5.0"                   # Image loading
```

#### Library Declarations
```toml
[libraries]
# Core AndroidX libraries
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-appcompat = { group = "androidx.appcompat", name = "appcompat", version.ref = "appcompat" }
material = { group = "com.google.android.material", name = "material", version.ref = "material" }

# Jetpack Compose (using BOM for version alignment)
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-activity = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }

# Room Database
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# Testing
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
```

#### Plugin Declarations
```toml
[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
room = { id = "androidx.room", version.ref = "room" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

## 🔧 Build Variants and Types

### Build Types Configuration

```kotlin
android {
    buildTypes {
        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
            
            // Debug-specific configurations
            buildConfigField("String", "API_BASE_URL", "\"https://api-dev.blokr.app\"")
            buildConfigField("boolean", "ENABLE_LOGGING", "true")
            buildConfigField("boolean", "ENABLE_DEBUG_FEATURES", "true")
        }
        
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            
            // Release-specific configurations
            buildConfigField("String", "API_BASE_URL", "\"https://api.blokr.app\"")
            buildConfigField("boolean", "ENABLE_LOGGING", "false")
            buildConfigField("boolean", "ENABLE_DEBUG_FEATURES", "false")
        }
        
        create("beta") {
            initWith(getByName("release"))
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta"
            isDebuggable = false
            
            // Beta-specific configurations
            buildConfigField("String", "API_BASE_URL", "\"https://api-beta.blokr.app\"")
            buildConfigField("boolean", "ENABLE_LOGGING", "true")
            buildConfigField("boolean", "ENABLE_DEBUG_FEATURES", "false")
        }
    }
}
```

### Flavor Dimensions (Future)

```kotlin
android {
    flavorDimensions += "environment"
    
    productFlavors {
        create("development") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
        
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
        }
        
        create("production") {
            dimension = "environment"
            // No suffix for production
        }
    }
}
```

## 🛠️ Compiler and Build Features

### Kotlin Compiler Options

```kotlin
android {
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    
    kotlinOptions {
        jvmTarget = "11"
        
        // Enable experimental features
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi"
        )
    }
}
```

### Build Features

```kotlin
android {
    buildFeatures {
        viewBinding = true      // Enable View Binding
        compose = true          // Enable Jetpack Compose
        buildConfig = true      // Generate BuildConfig class
        aidl = false           // Disable AIDL (not used)
        renderScript = false   // Disable RenderScript (deprecated)
    }
    
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}
```

### Room Database Configuration

```kotlin
android {
    room {
        schemaDirectory("$projectDir/schemas")
        generateKotlin = true
    }
}
```

## 📚 Dependency Categories

### Core Dependencies

#### AndroidX Core Libraries
```kotlin
dependencies {
    // Core Android libraries
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    
    // Lifecycle components
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    
    // Navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
}
```

#### Jetpack Compose
```kotlin
dependencies {
    // Compose BOM (Bill of Materials)
    implementation(platform(libs.androidx.compose.bom))
    
    // Core Compose libraries
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    // Compose integration
    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.compose.navigation)
    implementation(libs.androidx.compose.viewmodel)
    
    // Hilt integration (when enabled)
    implementation(libs.androidx.hilt.navigation.compose)
}
```

### Data & Storage Dependencies

#### Room Database
```kotlin
dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    
    // Optional: Room testing support
    testImplementation("androidx.room:room-testing:${libs.versions.room.get()}")
}
```

#### DataStore
```kotlin
dependencies {
    implementation(libs.androidx.datastore.preferences)
    
    // Optional: Proto DataStore
    // implementation("androidx.datastore:datastore:1.0.0")
}
```

### Background Processing

#### WorkManager
```kotlin
dependencies {
    implementation(libs.androidx.work.runtime.ktx)
    
    // Optional: WorkManager testing
    androidTestImplementation("androidx.work:work-testing:${libs.versions.work.get()}")
}
```

### Utility Dependencies

#### Image Loading
```kotlin
dependencies {
    implementation(libs.coil.compose)
}
```

#### Serialization
```kotlin
dependencies {
    implementation(libs.kotlinx.serialization.json)
}
```

### Testing Dependencies

#### Unit Testing
```kotlin
dependencies {
    testImplementation(libs.junit)
    testImplementation("org.mockito:mockito-core:4.6.1")
    testImplementation("org.mockito.kotlin:mockito-kotlin:4.1.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
}
```

#### Instrumented Testing
```kotlin
dependencies {
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    
    // Compose testing
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
```

#### Debug Dependencies
```kotlin
dependencies {
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
```

## 🔒 Code Obfuscation (ProGuard/R8)

### ProGuard Rules (`proguard-rules.pro`)

```proguard
# Keep all classes that extend Application
-keep public class * extends android.app.Application

# Keep all AccessibilityService classes
-keep class * extends android.accessibilityservice.AccessibilityService {
    public protected *;
}

# Room database rules
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Hilt rules (when enabled)
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep @dagger.hilt.android.AndroidEntryPoint class * {
    *;
}

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Keep data classes with @Serializable
-keep @kotlinx.serialization.Serializable class * {
    *;
}

# Keep Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Preserve line numbers for debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
```

### R8 Optimizations

```kotlin
android {
    buildTypes {
        release {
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

## 🚀 Build Commands

### Common Build Tasks

```bash
# Clean build artifacts
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Build all variants
./gradlew assemble

# Install debug build
./gradlew installDebug

# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest

# Generate test coverage report
./gradlew jacocoTestReport

# Check for lint issues
./gradlew lint

# Check for dependency updates
./gradlew dependencyUpdates
```

### Advanced Build Commands

```bash
# Build with specific build type
./gradlew assembleBeta

# Run tests for specific variant
./gradlew testDebugUnitTest

# Generate signed release APK
./gradlew bundleRelease

# Analyze APK size
./gradlew :app:analyzeReleaseBundle

# Generate documentation
./gradlew dokkaHtml
```

## 📊 Build Performance Optimization

### Gradle Configuration

#### `gradle.properties`
```properties
# JVM arguments for Gradle daemon
org.gradle.jvmargs=-Xmx4096m -XX:MaxMetaspaceSize=1024m -XX:+HeapDumpOnOutOfMemoryError

# Enable Gradle features for performance
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true

# Android build optimizations
android.useAndroidX=true
android.enableJetifier=true

# Kotlin compiler optimizations
kotlin.code.style=official
kotlin.incremental=true
kotlin.incremental.android=true

# R8 optimizations
android.enableR8=true
android.enableR8.libraries=true
```

### Build Cache Configuration

```kotlin
// In settings.gradle.kts
buildCache {
    local {
        isEnabled = true
        directory = File(rootDir, "build-cache")
    }
}
```

## 🔧 Custom Build Logic

### Gradle Extensions

```kotlin
// Custom extension for version management
android {
    defaultConfig {
        val majorVersion = 1
        val minorVersion = 0
        val patchVersion = 0
        val buildNumber = project.findProperty("buildNumber")?.toString()?.toInt() ?: 1
        
        versionCode = majorVersion * 10000 + minorVersion * 100 + patchVersion * 10 + buildNumber
        versionName = "$majorVersion.$minorVersion.$patchVersion"
        
        if (buildNumber > 1) {
            versionName += "($buildNumber)"
        }
    }
}
```

### Custom Tasks

```kotlin
// Custom task for generating app info
tasks.register("generateAppInfo") {
    doLast {
        val appInfoFile = file("$buildDir/generated/app_info.json")
        appInfoFile.parentFile.mkdirs()
        
        val appInfo = mapOf(
            "appName" to "Blokr",
            "version" to android.defaultConfig.versionName,
            "versionCode" to android.defaultConfig.versionCode,
            "buildTime" to System.currentTimeMillis()
        )
        
        appInfoFile.writeText(groovy.json.JsonBuilder(appInfo).toPrettyString())
    }
}
```

## 🔄 Dependency Updates

### Checking for Updates

```bash
# Use versions plugin to check for updates
./gradlew dependencyUpdates

# Check for security vulnerabilities
./gradlew dependencyCheckAnalyze
```

### Update Strategy

1. **Major Updates**: Review breaking changes, test thoroughly
2. **Minor Updates**: Generally safe, but test critical functionality
3. **Patch Updates**: Usually safe to apply immediately
4. **Security Updates**: Apply as soon as possible

### Version Pinning Strategy

```toml
# In libs.versions.toml - pin critical dependencies
[versions]
# Pin major versions for stability
compose = "1.5.+"      # Allow patch updates
room = "2.6.1"         # Pin specific version
hilt = "2.44"          # Pin for DI stability
```

---

**Build System**: Gradle 8.x with Kotlin DSL  
**Dependency Management**: Version Catalogs  
**Last Updated**: 2025-08-16