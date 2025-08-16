package com.microapplab.blokr.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.microapplab.blokr.data.database.converters.ListConverters
import com.microapplab.blokr.data.database.dao.BlockedAppDao
import com.microapplab.blokr.data.database.dao.BlockingScheduleDao
import com.microapplab.blokr.data.database.dao.FocusSessionDao
import com.microapplab.blokr.data.database.dao.UsageStatsDao
import com.microapplab.blokr.data.database.entities.BlockedAppEntity
import com.microapplab.blokr.data.database.entities.BlockingScheduleEntity
import com.microapplab.blokr.data.database.entities.FocusSessionEntity
import com.microapplab.blokr.data.database.entities.BlockingAttemptEntity
import com.microapplab.blokr.data.database.entities.AppUsageStatsEntity
import com.microapplab.blokr.data.database.entities.UsageSessionEntity
import com.microapplab.blokr.data.database.entities.UsageRecommendationEntity
import com.microapplab.blokr.data.database.entities.ScheduleTypeConverters

/**
 * Main Room database for Blokr app
 */
@Database(
    entities = [
        BlockedAppEntity::class,
        BlockingScheduleEntity::class,
        FocusSessionEntity::class,
        BlockingAttemptEntity::class,
        AppUsageStatsEntity::class,
        UsageSessionEntity::class,
        UsageRecommendationEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(ListConverters::class, ScheduleTypeConverters::class)
abstract class BlokrDatabase : RoomDatabase() {
    
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun blockingScheduleDao(): BlockingScheduleDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun usageStatsDao(): UsageStatsDao
    
    companion object {
        const val DATABASE_NAME = "blokr_database"
        
        @Volatile
        private var INSTANCE: BlokrDatabase? = null
        
        fun getDatabase(context: Context): BlokrDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BlokrDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration() // For development only
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}