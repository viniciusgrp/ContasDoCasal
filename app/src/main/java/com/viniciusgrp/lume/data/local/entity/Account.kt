package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.math.BigDecimal

/**
 * Entidade Room para contas e cartões
 * Espelha a tabela lume_accounts_cards do Supabase
 */
@Entity(
    tableName = "accounts",
    foreignKeys = [
        ForeignKey(
            entity = UserProfile::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Account(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "user_id")
    val userId: String,
    
    @ColumnInfo(name = "household_id")
    val householdId: String? = null,
    
    val name: String,
    
    @ColumnInfo(name = "account_type")
    val accountType: AccountType,
    
    val icon: String? = null,
    
    val color: String = "#6366f1",
    
    val balance: BigDecimal = BigDecimal.ZERO,
    
    @ColumnInfo(name = "credit_limit")
    val creditLimit: BigDecimal? = null,
    
    @ColumnInfo(name = "closing_day")
    val closingDay: Int? = null,
    
    @ColumnInfo(name = "due_day")
    val dueDay: Int? = null,
    
    @ColumnInfo(name = "is_shared")
    val isShared: Boolean = false,
    
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

enum class AccountType {
    CHECKING,
    SAVINGS,
    CREDIT_CARD,
    MEAL_VOUCHER,
    CASH
}
