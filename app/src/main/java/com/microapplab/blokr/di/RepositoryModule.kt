package com.microapplab.blokr.di

import com.microapplab.blokr.data.repositories.BlockedAppsRepositoryImpl
import com.microapplab.blokr.domain.repositories.BlockedAppsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for repository bindings
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindBlockedAppsRepository(
        blockedAppsRepositoryImpl: BlockedAppsRepositoryImpl
    ): BlockedAppsRepository
}