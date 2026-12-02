package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "user_id")
    val userId: String,
    @ColumnInfo(name = "household_id")
    val householdId: String? = null,
    val scope: String,
    val name: String,
    val merchant: String,
    @ColumnInfo(name = "billing_day")
    val billingDay: Int,
    @ColumnInfo(name = "current_amount")
    val currentAmount: BigDecimal,
    @ColumnInfo(name = "previous_amount")
    val previousAmount: BigDecimal? = null,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "subcategory_name")
    val subcategoryName: String,
    val status: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "piggy_deposits")
data class PiggyDepositEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "piggy_id")
    val piggyId: String,
    @ColumnInfo(name = "user_id")
    val userId: String,
    val amount: BigDecimal,
    @ColumnInfo(name = "deposited_at")
    val depositedAt: Long
)
