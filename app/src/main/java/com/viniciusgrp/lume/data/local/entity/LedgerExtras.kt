package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(tableName = "piggy_banks")
data class PiggyBankEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    val name: String,
    val icon: String = "💰",
    @ColumnInfo(name = "current_amount") val currentAmount: BigDecimal,
    @ColumnInfo(name = "target_amount") val targetAmount: BigDecimal,
    @ColumnInfo(name = "is_family") val isFamily: Boolean = false
)

@Entity(tableName = "house_bills")
data class HouseBillEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    val name: String,
    val amount: BigDecimal,
    @ColumnInfo(name = "due_day") val dueDay: Int,
    @ColumnInfo(name = "is_paid") val isPaid: Boolean = false
)

@Entity(tableName = "captured_notifications")
data class CapturedNotificationEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "bank_name") val bankName: String,
    val merchant: String,
    val amount: BigDecimal,
    @ColumnInfo(name = "package_name") val packageName: String,
    val status: String = "pending",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "installment_number") val installmentNumber: Int? = null,
    @ColumnInfo(name = "installments_count") val installmentsCount: Int? = null,
    @ColumnInfo(name = "installment_per_parcel") val installmentPerParcel: Boolean? = null
)

@Entity(tableName = "notification_rules")
data class NotificationRuleEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "merchant_contains") val merchantContains: String,
    @ColumnInfo(name = "category_name") val categoryName: String,
    @ColumnInfo(name = "subcategory_name") val subcategoryName: String,
    @ColumnInfo(name = "auto_approve") val autoApprove: Boolean,
    @ColumnInfo(name = "split_with_family") val splitWithFamily: Boolean,
    @ColumnInfo(name = "split_type") val splitType: String? = null,
    val enabled: Boolean = true
)

@Entity(tableName = "monitored_banks")
data class MonitoredBankEntity(
    @PrimaryKey @ColumnInfo(name = "package_name") val packageName: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    val enabled: Boolean = true
)
