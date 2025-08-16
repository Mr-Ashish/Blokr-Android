package com.microapplab.blokr.data.repositories

import com.microapplab.blokr.data.database.dao.BlockedAppDao
import com.microapplab.blokr.data.mappers.toDomainModel
import com.microapplab.blokr.data.mappers.toEntity
import com.microapplab.blokr.domain.models.BlockedApp
import com.microapplab.blokr.domain.repositories.BlockedAppsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Implementation of BlockedAppsRepository using Room database
 */
class BlockedAppsRepositoryImpl @Inject constructor(
    private val blockedAppDao: BlockedAppDao
) : BlockedAppsRepository {
    
    override fun getAllApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getAllAppsFlow().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    override fun getBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getBlockedAppsFlow().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }
    
    override suspend fun getAppByPackageName(packageName: String): BlockedApp? {
        return blockedAppDao.getAppByPackageName(packageName)?.toDomainModel()
    }
    
    override suspend fun getBlockedPackageNames(): List<String> {
        return blockedAppDao.getBlockedPackageNames()
    }
    
    override suspend fun addApp(app: BlockedApp) {
        blockedAppDao.insertApp(app.toEntity())
    }
    
    override suspend fun addApps(apps: List<BlockedApp>) {
        blockedAppDao.insertApps(apps.map { it.toEntity() })
    }
    
    override suspend fun updateApp(app: BlockedApp) {
        blockedAppDao.updateApp(app.toEntity())
    }
    
    override suspend fun updateBlockingStatus(packageName: String, isBlocked: Boolean) {
        blockedAppDao.updateBlockingStatus(packageName, isBlocked)
    }
    
    override suspend fun removeApp(packageName: String) {
        blockedAppDao.deleteAppByPackageName(packageName)
    }
    
    override suspend fun clearAllApps() {
        blockedAppDao.deleteAllApps()
    }
    
    override suspend fun getBlockedAppsCount(): Int {
        return blockedAppDao.getBlockedAppsCount()
    }
}