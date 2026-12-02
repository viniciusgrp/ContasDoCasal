package com.viniciusgrp.lume.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.viniciusgrp.lume.data.local.dao.*
import com.viniciusgrp.lume.data.local.entity.*

/**
 * Database principal do Lume usando Room
 * Arquitetura local-first: todas as operações passam pelo Room primeiro,
 * que sincroniza com Supabase em background
 */
@Database(
    entities = [
        UserProfile::class,
        UserPreferences::class,
        Account::class,
        Category::class,
        Transaction::class,
        TransactionSplit::class,
        PiggyBankEntity::class,
        HouseBillEntity::class,
        CapturedNotificationEntity::class,
        NotificationRuleEntity::class,
        MonitoredBankEntity::class,
        SubscriptionEntity::class,
        PiggyDepositEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class LumeDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun userPreferencesDao(): UserPreferencesDao
    abstract fun accountDao(): AccountDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun transactionSplitDao(): TransactionSplitDao
    abstract fun piggyBankDao(): PiggyBankDao
    abstract fun houseBillDao(): HouseBillDao
    abstract fun capturedNotificationDao(): CapturedNotificationDao
    abstract fun notificationRuleDao(): NotificationRuleDao
    abstract fun monitoredBankDao(): MonitoredBankDao
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun piggyDepositDao(): PiggyDepositDao
}
