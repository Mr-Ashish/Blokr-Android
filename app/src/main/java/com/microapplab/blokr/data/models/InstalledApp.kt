package com.microapplab.blokr.data.models

import android.graphics.drawable.Drawable

/**
 * Represents an installed app with its metadata and blocking status
 */
data class InstalledApp(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val isBlocked: Boolean = false,
    val isSystemApp: Boolean = false
) {
    /**
     * Unique identifier for list items
     */
    val id: String get() = packageName
    
    /**
     * Helper to create a copy with updated blocking status
     */
    fun toggleBlocked(): InstalledApp = copy(isBlocked = !isBlocked)
}