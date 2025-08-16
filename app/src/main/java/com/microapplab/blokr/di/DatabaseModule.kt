package com.microapplab.blokr.di

import android.content.Context
import com.microapplab.blokr.data.database.BlokrDatabase
import com.microapplab.blokr.data.database.dao.BlockedAppDao
import com.microapplab.blokr.data.database.dao.BlockingScheduleDao
import com.microapplab.blokr.data.database.dao.FocusSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for database dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideBlokrDatabase(@ApplicationContext context: Context): BlokrDatabase {
        return BlokrDatabase.getDatabase(context)
    }
    
    @Provides
    fun provideBlockedAppDao(database: BlokrDatabase): BlockedAppDao {
        return database.blockedAppDao()
    }
    
    @Provides
    fun provideBlockingScheduleDao(database: BlokrDatabase): BlockingScheduleDao {
        return database.blockingScheduleDao()
    }
    
    @Provides
    fun provideFocusSessionDao(database: BlokrDatabase): FocusSessionDao {
        return database.focusSessionDao()
    }
}