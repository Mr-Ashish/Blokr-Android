package com.microapplab.blokr.data.models

import com.microapplab.blokr.core.permissions.PermissionType

/**
 * Represents the current permission status of the app
 */
data class PermissionStatus(
    val hasUsageStats: Boolean = false,
    val hasAccessibility: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val missingPermissions: List<PermissionType> = emptyList(),
    val criticalMissing: List<PermissionType> = emptyList(),
    val nextPermissionToGrant: PermissionType? = null
) {
    val missingCount: Int get() = missingPermissions.size
    val hasCriticalMissing: Boolean get() = criticalMissing.isNotEmpty()
    val hasAllPermissions: Boolean get() = missingPermissions.isEmpty()
    val hasBasicFunctionality: Boolean get() = hasAccessibility && hasOverlayPermission
    
    /**
     * Get the severity level of missing permissions
     */
    val severity: PermissionSeverity get() = when {
        hasCriticalMissing -> PermissionSeverity.CRITICAL
        !hasUsageStats -> PermissionSeverity.LIMITED
        missingCount > 0 -> PermissionSeverity.INFO
        else -> PermissionSeverity.NONE
    }
    
    /**
     * Get user-friendly description of what's missing
     */
    fun getStatusMessage(): String = when {
        nextPermissionToGrant == PermissionType.ACCESSIBILITY -> 
            "⚠️ Enable Accessibility Service to start blocking apps"
        nextPermissionToGrant == PermissionType.SYSTEM_ALERT_WINDOW -> 
            "⚠️ Enable Display Over Apps to show block screens"
        nextPermissionToGrant == PermissionType.USAGE_STATS -> 
            "📊 Enable Usage Access to see your real app statistics"
        severity == PermissionSeverity.CRITICAL -> 
            "⚠️ Blokr cannot block apps - Missing critical permissions"
        severity == PermissionSeverity.LIMITED -> 
            "📊 Using demo data - Grant usage permission for real statistics"
        severity == PermissionSeverity.INFO -> 
            "💡 Enable all permissions for the complete experience"
        else -> ""
    }
    
    /**
     * Get action button text
     */
    fun getActionText(): String = when (nextPermissionToGrant) {
        PermissionType.ACCESSIBILITY -> "ENABLE ACCESSIBILITY"
        PermissionType.SYSTEM_ALERT_WINDOW -> "ENABLE OVERLAY"
        PermissionType.USAGE_STATS -> "ENABLE USAGE STATS"
        null -> when (severity) {
            PermissionSeverity.CRITICAL -> "GRANT PERMISSIONS"
            PermissionSeverity.LIMITED -> "ENABLE USAGE STATS"
            PermissionSeverity.INFO -> "SETTINGS"
            PermissionSeverity.NONE -> ""
        }
    }
}

/**
 * Severity levels for permission status
 */
enum class PermissionSeverity {
    NONE,       // All permissions granted
    INFO,       // Minor missing permissions
    LIMITED,    // Missing usage stats only
    CRITICAL    // Missing accessibility or overlay permissions
}

/**
 * Detailed information about a specific missing permission
 */
data class MissingPermissionInfo(
    val type: PermissionType,
    val title: String,
    val description: String,
    val impact: String,
    val isCritical: Boolean
)

/**
 * Request to guide user through permission setup
 */
data class PermissionRequest(
    val permissions: List<PermissionType>,
    val title: String,
    val message: String,
    val benefits: List<String>
)