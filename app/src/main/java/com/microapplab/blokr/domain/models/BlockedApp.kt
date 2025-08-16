package com.microapplab.blokr.domain.models

/**
 * Domain model representing a blocked application
 */
data class BlockedApp(
    val packageName: String,
    val displayName: String,
    val isBlocked: Boolean = false,
    val iconUri: String? = null,
    val addedTimestamp: Long = System.currentTimeMillis(),
    val category: String? = null
)