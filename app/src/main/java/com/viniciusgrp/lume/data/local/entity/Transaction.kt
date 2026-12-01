package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.math.BigDecimal

/**
 * Entidade Room para transações
 * Espelha a tabela lume_transactions do Supabase
 */
@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = UserProfile::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class Transaction(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "user_id")
    val userId: String,
    
    @ColumnInfo(name = "household_id")
    val householdId: String? = null,
    
    @ColumnInfo(name = "account_id")
    val accountId: String? = null,
    
    @ColumnInfo(name = "category_id")
    val categoryId: String? = null,
    
    @ColumnInfo(name = "transaction_type")
    val transactionType: TransactionType,
    
    val amount: BigDecimal,
    
    val description: String? = null,
    
    val notes: String? = null,
    
    @ColumnInfo(name = "transaction_date")
    val transactionDate: Long,
    
    val status: TransactionStatus = TransactionStatus.COMPLETED,
    
    @ColumnInfo(name = "is_recurring")
    val isRecurring: Boolean = false,
    
    @ColumnInfo(name = "recurrence_rule")
    val recurrenceRule: String? = null,
    
    @ColumnInfo(name = "installment_number")
    val installmentNumber: Int? = null,
    
    @ColumnInfo(name = "installment_total")
    val installmentTotal: Int? = null,

    @ColumnInfo(name = "installments_count", defaultValue = "1")
    val installmentsCount: Int = 1,

    @ColumnInfo(name = "installment_group_id")
    val installmentGroupId: String? = null,
    
    @ColumnInfo(name = "parent_transaction_id")
    val parentTransactionId: String? = null,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

enum class TransactionType {
    EXPENSE,
    INCOME,
    TRANSFER
}

enum class TransactionStatus {
    PENDING,
    COMPLETED,
    CANCELLED
}
