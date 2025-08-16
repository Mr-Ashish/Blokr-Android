package com.microapplab.blokr.core.permissions

import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.microapplab.blokr.data.models.MissingPermissionInfo
import com.microapplab.blokr.data.models.PermissionRequest
import com.microapplab.blokr.data.models.PermissionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages permissions required by the Blokr app
 */
class PermissionManager(private val context: Context) {
    
    private val _permissionStatus = MutableStateFlow(PermissionStatus())
    val permissionStatus: StateFlow<PermissionStatus> = _permissionStatus.asStateFlow()
    
    init {
        updatePermissionStatus()
    }
    
    /**
     * Check if usage stats permission is granted
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    fun hasUsageStatsPermission(): Boolean {
        val appOpsManager = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOpsManager.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOpsManager.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }
    
    /**
     * Request usage stats permission by opening settings
     */
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    fun requestUsageStatsPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        
        try {
            activity.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to general usage access settings
            val fallbackIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            activity.startActivity(fallbackIntent)
        }
    }
    
    /**
     * Check if accessibility service is enabled
     */
    fun isAccessibilityServiceEnabled(): Boolean {
        val serviceName = "${context.packageName}/.core.services.AccessibilityBlockingService"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        
        Log.d("PermissionManager", "Looking for service: $serviceName")
        Log.d("PermissionManager", "Enabled services: $enabledServices")
        
        val isEnabled = enabledServices?.contains(serviceName) == true
        Log.d("PermissionManager", "Accessibility service enabled: $isEnabled")
        
        return isEnabled
    }
    
    /**
     * Request accessibility permission by opening settings
     */
    fun requestAccessibilityPermission(activity: Activity) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        activity.startActivity(intent)
    }
    
    /**
     * Check if system alert window permission is granted
     */
    fun hasSystemAlertWindowPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true // Permission not required on older versions
        }
    }
    
    /**
     * Request system alert window permission
     */
    @RequiresApi(Build.VERSION_CODES.M)
    fun requestSystemAlertWindowPermission(activity: Activity) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        activity.startActivity(intent)
    }
    
    /**
     * Check if all essential permissions are granted
     */
    fun hasAllEssentialPermissions(): Boolean {
        return hasUsageStatsPermission() && 
               isAccessibilityServiceEnabled() && 
               hasSystemAlertWindowPermission()
    }
    
    /**
     * Update permission status and notify observers
     */
    fun updatePermissionStatus() {
        val hasUsageStats = hasUsageStatsPermission()
        val hasAccessibility = isAccessibilityServiceEnabled()
        val hasOverlay = hasSystemAlertWindowPermission()
        
        Log.d("PermissionManager", "=== Permission Status Update ===")
        Log.d("PermissionManager", "Usage Stats: $hasUsageStats")
        Log.d("PermissionManager", "Accessibility: $hasAccessibility") 
        Log.d("PermissionManager", "Overlay: $hasOverlay")
        
        val missing = mutableListOf<PermissionType>()
        val critical = mutableListOf<PermissionType>()
        
        if (!hasUsageStats) missing.add(PermissionType.USAGE_STATS)
        if (!hasAccessibility) {
            missing.add(PermissionType.ACCESSIBILITY)
            critical.add(PermissionType.ACCESSIBILITY)
        }
        if (!hasOverlay) {
            missing.add(PermissionType.SYSTEM_ALERT_WINDOW)
            critical.add(PermissionType.SYSTEM_ALERT_WINDOW)
        }
        
        Log.d("PermissionManager", "Missing permissions: $missing")
        Log.d("PermissionManager", "Critical missing: $critical")
        
        // Get the next permission that needs to be granted
        val nextPermissionToGrant = getNextPermissionToGrant(hasAccessibility, hasOverlay, hasUsageStats)
        Log.d("PermissionManager", "Next permission to grant: $nextPermissionToGrant")
        
        val permissionStatus = PermissionStatus(
            hasUsageStats = hasUsageStats,
            hasAccessibility = hasAccessibility,
            hasOverlayPermission = hasOverlay,
            missingPermissions = missing,
            criticalMissing = critical,
            nextPermissionToGrant = nextPermissionToGrant
        )
        
        Log.d("PermissionManager", "Has all permissions: ${permissionStatus.hasAllPermissions}")
        Log.d("PermissionManager", "Permission status severity: ${permissionStatus.severity}")
        
        _permissionStatus.value = permissionStatus
    }
    
    /**
     * Get the next permission that should be granted based on priority
     * Priority order: 1. Accessibility, 2. Overlay, 3. Usage Stats
     */
    private fun getNextPermissionToGrant(
        hasAccessibility: Boolean,
        hasOverlay: Boolean, 
        hasUsageStats: Boolean
    ): PermissionType? {
        return when {
            !hasAccessibility -> PermissionType.ACCESSIBILITY
            !hasOverlay -> PermissionType.SYSTEM_ALERT_WINDOW
            !hasUsageStats -> PermissionType.USAGE_STATS
            else -> null // All permissions granted
        }
    }
    
    /**
     * Get detailed instructions for enabling a specific permission
     */
    fun getPermissionInstructions(permissionType: PermissionType): PermissionInstructions {
        return when (permissionType) {
            PermissionType.ACCESSIBILITY -> PermissionInstructions(
                type = PermissionType.ACCESSIBILITY,
                title = "Enable Accessibility Service",
                description = "Blokr needs accessibility permission to detect when blocked apps are opened and redirect you to focus screens.",
                impact = "⚠️ Critical: Without this, Blokr cannot block apps or prevent distractions.",
                steps = listOf(
                    "1. Tap 'Open Settings' below",
                    "2. Find and tap 'Blokr' in the accessibility services list",
                    "3. Toggle the switch to 'ON'",
                    "4. Tap 'Allow' when prompted",
                    "5. Return to Blokr - the permission will be detected automatically"
                ),
                isCritical = true
            )
            
            PermissionType.SYSTEM_ALERT_WINDOW -> PermissionInstructions(
                type = PermissionType.SYSTEM_ALERT_WINDOW,
                title = "Enable Display Over Apps", 
                description = "This allows Blokr to show blocking screens when you try to access restricted apps.",
                impact = "⚠️ Critical: Without this, blocked apps will open normally instead of being blocked.",
                steps = listOf(
                    "1. Tap 'Open Settings' below",
                    "2. Find 'Blokr' in the apps list", 
                    "3. Toggle 'Allow display over other apps' to ON",
                    "4. Return to Blokr - the permission will be detected automatically"
                ),
                isCritical = true
            )
            
            PermissionType.USAGE_STATS -> PermissionInstructions(
                type = PermissionType.USAGE_STATS,
                title = "Enable Usage Access",
                description = "This allows Blokr to analyze your app usage patterns and provide personalized insights about your most distracting apps.",
                impact = "📊 Optional: Without this, you'll see demo data instead of your real usage statistics.",
                steps = listOf(
                    "1. Tap 'Open Settings' below",
                    "2. Find and tap 'Blokr' in the usage access list",
                    "3. Toggle 'Allow usage access' to ON",
                    "4. Return to Blokr - the permission will be detected automatically"
                ),
                isCritical = false
            )
        }
    }
    
    /**
     * Get list of missing permissions with detailed information
     */
    fun getMissingPermissionsInfo(): List<MissingPermissionInfo> {
        val missing = mutableListOf<MissingPermissionInfo>()
        
        if (!hasUsageStatsPermission()) {
            missing.add(
                MissingPermissionInfo(
                    type = PermissionType.USAGE_STATS,
                    title = "Usage Statistics",
                    description = "Analyze your app usage patterns and provide personalized insights.",
                    impact = "Without this, you'll see demo data instead of your real usage statistics.",
                    isCritical = false
                )
            )
        }
        
        if (!isAccessibilityServiceEnabled()) {
            missing.add(
                MissingPermissionInfo(
                    type = PermissionType.ACCESSIBILITY,
                    title = "Accessibility Service",
                    description = "Detect when blocked apps are opened and redirect you to focus screens.",
                    impact = "Without this, Blokr cannot block apps or prevent distractions.",
                    isCritical = true
                )
            )
        }
        
        if (!hasSystemAlertWindowPermission()) {
            missing.add(
                MissingPermissionInfo(
                    type = PermissionType.SYSTEM_ALERT_WINDOW,
                    title = "Display Over Apps",
                    description = "Show blocking screens when you try to access restricted apps.",
                    impact = "Without this, blocked apps will open normally instead of being blocked.",
                    isCritical = true
                )
            )
        }
        
        return missing
    }
    
    /**
     * Create a permission request for missing critical permissions
     */
    fun createPermissionRequest(): PermissionRequest? {
        val missing = getMissingPermissionsInfo()
        if (missing.isEmpty()) return null
        
        val critical = missing.filter { it.isCritical }
        
        return if (critical.isNotEmpty()) {
            PermissionRequest(
                permissions = critical.map { it.type },
                title = "Critical Permissions Required",
                message = "Blokr needs these permissions to block apps and keep you focused:",
                benefits = critical.map { "${it.title}: ${it.description}" }
            )
        } else {
            PermissionRequest(
                permissions = missing.map { it.type },
                title = "Enhanced Experience Available", 
                message = "Grant additional permissions to unlock Blokr's full potential:",
                benefits = missing.map { "${it.title}: ${it.description}" }
            )
        }
    }
    
    /**
     * Request specific permission type
     */
    fun requestPermission(activity: Activity, permissionType: PermissionType) {
        when (permissionType) {
            PermissionType.USAGE_STATS -> requestUsageStatsPermission(activity)
            PermissionType.ACCESSIBILITY -> requestAccessibilityPermission(activity)
            PermissionType.SYSTEM_ALERT_WINDOW -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestSystemAlertWindowPermission(activity)
                }
            }
        }
    }
}

/**
 * Represents a missing permission
 */
data class MissingPermission(
    val type: PermissionType,
    val title: String,
    val description: String,
    val isRequired: Boolean
)

/**
 * Detailed instructions for enabling a specific permission
 */
data class PermissionInstructions(
    val type: PermissionType,
    val title: String,
    val description: String,
    val impact: String,
    val steps: List<String>,
    val isCritical: Boolean
)

/**
 * Types of permissions used by the app
 */
enum class PermissionType {
    USAGE_STATS,
    ACCESSIBILITY,
    SYSTEM_ALERT_WINDOW
}