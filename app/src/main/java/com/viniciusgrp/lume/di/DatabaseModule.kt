package com.viniciusgrp.lume.di

import android.content.Context
import androidx.room.Room
import com.viniciusgrp.lume.data.local.LumeDatabase
import com.viniciusgrp.lume.data.local.LumeMigrations
import com.viniciusgrp.lume.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt para prover o banco de dados Room e seus DAOs
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideLumeDatabase(
        @ApplicationContext context: Context
    ): LumeDatabase {
        return Room.databaseBuilder(
            context,
            LumeDatabase::class.java,
            "lume_database"
        )
            .addMigrations(LumeMigrations.MIGRATION_3_4)
            .build()
    }
    
    @Provides
    fun provideUserProfileDao(database: LumeDatabase): UserProfileDao {
        return database.userProfileDao()
    }
    
    @Provides
    fun provideUserPreferencesDao(database: LumeDatabase): UserPreferencesDao {
        return database.userPreferencesDao()
    }
    
    @Provides
    fun provideAccountDao(database: LumeDatabase): AccountDao {
        return database.accountDao()
    }
    
    @Provides
    fun provideCategoryDao(database: LumeDatabase): CategoryDao {
        return database.categoryDao()
    }
    
    @Provides
    fun provideTransactionDao(database: LumeDatabase): TransactionDao {
        return database.transactionDao()
    }
    
    @Provides
    fun provideTransactionSplitDao(database: LumeDatabase): TransactionSplitDao {
        return database.transactionSplitDao()
    }
}
