package com.microapplab.blokr.data.repository

import android.content.Context
import com.microapplab.blokr.core.utils.PackageManagerUtils
import com.microapplab.blokr.data.database.BlokrDatabase
import com.microapplab.blokr.data.database.entities.BlockedAppEntity
import com.microapplab.blokr.data.models.InstalledApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

/**
 * Repository for managing app selection and blocked app state
 */
class AppSelectionRepository(
    private val context: Context,
    private val database: BlokrDatabase
) {
    
    // Note: Removed lazy caching to allow retries when apps fail to load initially
    
    /**
     * Get all installed apps with their current blocked status
     */
    fun getInstalledAppsWithBlockedStatus(): Flow<List<InstalledApp>> {
        // Combine cached installed apps with blocked apps from database
        return combine(
            getInstalledAppsFlow(),
            database.blockedAppDao().getBlockedAppsFlow().distinctUntilChanged()
        ) { installedApps, blockedApps ->
            val blockedPackageNames = blockedApps.filter { it.isBlocked }.map { it.packageName }.toSet()
            
            installedApps.map { app ->
                app.copy(isBlocked = blockedPackageNames.contains(app.packageName))
            }
        }.distinctUntilChanged()
    }
    
    /**
     * Get installed apps as a flow (fresh load each time)
     */
    private fun getInstalledAppsFlow(): Flow<List<InstalledApp>> {
        return flow {
            emit(PackageManagerUtils.getInstalledUserApps(context))
        }
    }
    
    /**
     * Toggle blocked status for an app
     */
    suspend fun toggleAppBlocked(packageName: String, appName: String, isBlocked: Boolean) {
        val existingApp = database.blockedAppDao().getAppByPackageName(packageName)
        
        if (existingApp != null) {
            // Update existing app
            database.blockedAppDao().updateBlockingStatus(packageName, isBlocked)
        } else if (isBlocked) {
            // Add new blocked app
            val blockedApp = BlockedAppEntity(
                packageName = packageName,
                displayName = appName,
                isBlocked = true,
                addedTimestamp = System.currentTimeMillis()
            )
            database.blockedAppDao().insertApp(blockedApp)
        }
        
        // If unblocking and app doesn't exist in DB, no action needed
    }
    
    /**
     * Block multiple apps at once
     */
    suspend fun blockApps(apps: List<InstalledApp>) {
        val blockedApps = apps.map { app ->
            BlockedAppEntity(
                packageName = app.packageName,
                displayName = app.appName,
                isBlocked = true,
                addedTimestamp = System.currentTimeMillis()
            )
        }
        database.blockedAppDao().insertApps(blockedApps)
    }
    
    /**
     * Unblock multiple apps at once
     */
    suspend fun unblockApps(packageNames: List<String>) {
        packageNames.forEach { packageName ->
            database.blockedAppDao().updateBlockingStatus(packageName, false)
        }
    }
    
    /**
     * Get count of currently blocked apps
     */
    fun getBlockedAppCount(): Flow<Int> {
        return flow {
            emit(database.blockedAppDao().getBlockedAppsCount())
        }
    }
    
    /**
     * Search apps by name
     */
    fun searchApps(query: String): Flow<List<InstalledApp>> {
        return combine(
            getInstalledAppsWithBlockedStatus(),
            flowOf(query.trim().lowercase())
        ) { apps, searchQuery ->
            if (searchQuery.isEmpty()) {
                apps
            } else {
                apps.filter { app ->
                    app.appName.lowercase().contains(searchQuery) ||
                    app.packageName.lowercase().contains(searchQuery)
                }
            }
        }
    }
    
    /**
     * Get apps by category (blocked/unblocked)
     */
    fun getAppsByBlockedStatus(showOnlyBlocked: Boolean): Flow<List<InstalledApp>> {
        return combine(
            getInstalledAppsWithBlockedStatus(),
            flowOf(showOnlyBlocked)
        ) { apps, onlyBlocked ->
            if (onlyBlocked) {
                apps.filter { it.isBlocked }
            } else {
                apps
            }
        }
    }
}