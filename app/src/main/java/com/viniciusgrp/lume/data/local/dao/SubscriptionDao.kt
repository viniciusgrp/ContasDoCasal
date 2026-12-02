package com.viniciusgrp.lume.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.viniciusgrp.lume.data.local.entity.PiggyDepositEntity
import com.viniciusgrp.lume.data.local.entity.SubscriptionEntity

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions WHERE user_id = :userId ORDER BY name COLLATE NOCASE")
    suspend fun list(userId: String): List<SubscriptionEntity>

    @Query("SELECT * FROM subscriptions WHERE id = :id")
    suspend fun get(id: String): SubscriptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SubscriptionEntity)
}

@Dao
interface PiggyDepositDao {
    @Query(
        """
        SELECT * FROM piggy_deposits
        WHERE user_id = :userId AND deposited_at BETWEEN :start AND :end
        """
    )
    suspend fun between(userId: String, start: Long, end: Long): List<PiggyDepositEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PiggyDepositEntity)
}
