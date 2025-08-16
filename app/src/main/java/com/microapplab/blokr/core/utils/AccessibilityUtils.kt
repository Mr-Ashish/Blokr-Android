package com.microapplab.blokr.core.utils

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.TextUtils

/**
 * Utility functions for AccessibilityService management
 */
object AccessibilityUtils {
    
    /**
     * Check if the AccessibilityService is enabled
     */
    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val service = "${context.packageName}/com.microapplab.blokr.core.services.AccessibilityBlockingService"
        
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        
        return enabledServices?.contains(service) == true
    }
    
    /**
     * Open accessibility settings to allow user to enable the service
     */
    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
    
    /**
     * Get a user-friendly explanation for accessibility permission
     */
    fun getAccessibilityPermissionExplanation(): String {
        return """
            To block distracting apps, Blokr needs accessibility permission.
            
            This allows us to:
            • Detect when blocked apps are opened
            • Redirect you back to focus
            
            Your privacy is protected:
            • No personal data is collected
            • All processing happens on your device
            • You can disable this anytime in Settings
        """.trimIndent()
    }
}