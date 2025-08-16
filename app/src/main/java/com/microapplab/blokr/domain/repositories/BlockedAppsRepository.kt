package com.microapplab.blokr.domain.repositories

import com.microapplab.blokr.domain.models.BlockedApp
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for blocked apps management
 */
interface BlockedAppsRepository {
    
    fun getAllApps(): Flow<List<BlockedApp>>
    
    fun getBlockedApps(): Flow<List<BlockedApp>>
    
    suspend fun getAppByPackageName(packageName: String): BlockedApp?
    
    suspend fun getBlockedPackageNames(): List<String>
    
    suspend fun addApp(app: BlockedApp)
    
    suspend fun addApps(apps: List<BlockedApp>)
    
    suspend fun updateApp(app: BlockedApp)
    
    suspend fun updateBlockingStatus(packageName: String, isBlocked: Boolean)
    
    suspend fun removeApp(packageName: String)
    
    suspend fun clearAllApps()
    
    suspend fun getBlockedAppsCount(): Int
}