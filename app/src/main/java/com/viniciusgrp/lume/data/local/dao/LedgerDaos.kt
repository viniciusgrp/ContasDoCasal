package com.viniciusgrp.lume.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.viniciusgrp.lume.data.local.entity.CapturedNotificationEntity
import com.viniciusgrp.lume.data.local.entity.HouseBillEntity
import com.viniciusgrp.lume.data.local.entity.MonitoredBankEntity
import com.viniciusgrp.lume.data.local.entity.NotificationRuleEntity
import com.viniciusgrp.lume.data.local.entity.PiggyBankEntity

@Dao
interface PiggyBankDao {
    @Query("SELECT * FROM piggy_banks WHERE user_id = :userId")
    suspend fun list(userId: String): List<PiggyBankEntity>

    @Query("SELECT * FROM piggy_banks WHERE id = :id")
    suspend fun get(id: String): PiggyBankEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PiggyBankEntity)

    @Query("SELECT COUNT(*) FROM piggy_banks")
    suspend fun count(): Int
}

@Dao
interface HouseBillDao {
    @Query("SELECT * FROM house_bills WHERE user_id = :userId")
    suspend fun list(userId: String): List<HouseBillEntity>

    @Query("SELECT * FROM house_bills WHERE id = :id")
    suspend fun get(id: String): HouseBillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HouseBillEntity)
}

@Dao
interface CapturedNotificationDao {
    @Query("SELECT * FROM captured_notifications WHERE user_id = :userId AND status = 'pending' ORDER BY created_at DESC")
    suspend fun pending(userId: String): List<CapturedNotificationEntity>

    @Query("SELECT * FROM captured_notifications WHERE id = :id")
    suspend fun get(id: String): CapturedNotificationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CapturedNotificationEntity)

    @Query("DELETE FROM captured_notifications WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface NotificationRuleDao {
    @Query("SELECT * FROM notification_rules WHERE user_id = :userId")
    suspend fun list(userId: String): List<NotificationRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: NotificationRuleEntity)

    @Query("DELETE FROM notification_rules WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface MonitoredBankDao {
    @Query("SELECT * FROM monitored_banks")
    suspend fun list(): List<MonitoredBankEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MonitoredBankEntity)

    @Query("SELECT COUNT(*) FROM monitored_banks")
    suspend fun count(): Int
}
