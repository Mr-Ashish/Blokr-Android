package com.microapplab.blokr.data.database.dao

import androidx.room.*
import com.microapplab.blokr.data.database.entities.BlockedAppEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for BlockedAppEntity
 */
@Dao
interface BlockedAppDao {
    
    @Query("SELECT * FROM blocked_apps ORDER BY display_name ASC")
    fun getAllAppsFlow(): Flow<List<BlockedAppEntity>>
    
    @Query("SELECT * FROM blocked_apps WHERE is_blocked = 1 ORDER BY display_name ASC")
    fun getBlockedAppsFlow(): Flow<List<BlockedAppEntity>>
    
    @Query("SELECT * FROM blocked_apps WHERE package_name = :packageName")
    suspend fun getAppByPackageName(packageName: String): BlockedAppEntity?
    
    @Query("SELECT * FROM blocked_apps WHERE is_blocked = 1")
    suspend fun getBlockedApps(): List<BlockedAppEntity>
    
    @Query("SELECT package_name FROM blocked_apps WHERE is_blocked = 1")
    suspend fun getBlockedPackageNames(): List<String>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: BlockedAppEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<BlockedAppEntity>)
    
    @Update
    suspend fun updateApp(app: BlockedAppEntity)
    
    @Query("UPDATE blocked_apps SET is_blocked = :isBlocked WHERE package_name = :packageName")
    suspend fun updateBlockingStatus(packageName: String, isBlocked: Boolean)
    
    @Delete
    suspend fun deleteApp(app: BlockedAppEntity)
    
    @Query("DELETE FROM blocked_apps WHERE package_name = :packageName")
    suspend fun deleteAppByPackageName(packageName: String)
    
    @Query("DELETE FROM blocked_apps")
    suspend fun deleteAllApps()
    
    @Query("SELECT COUNT(*) FROM blocked_apps WHERE is_blocked = 1")
    suspend fun getBlockedAppsCount(): Int
}