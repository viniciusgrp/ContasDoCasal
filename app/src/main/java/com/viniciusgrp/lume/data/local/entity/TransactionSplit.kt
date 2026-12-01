package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.math.BigDecimal

/**
 * Entidade Room para divisões de transação no modo família
 * Espelha a tabela lume_transaction_splits do Supabase
 */
@Entity(
    tableName = "transaction_splits",
    foreignKeys = [
        ForeignKey(
            entity = Transaction::class,
            parentColumns = ["id"],
            childColumns = ["transaction_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TransactionSplit(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "transaction_id")
    val transactionId: String,
    
    @ColumnInfo(name = "member_id")
    val memberId: String,
    
    @ColumnInfo(name = "split_type")
    val splitType: SplitType,
    
    val amount: BigDecimal,
    
    val percentage: BigDecimal? = null,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Tipos de divisão de despesas no modo família
 */
enum class SplitType {
    EQUAL,         // Divisão igual 50/50
    PROPORTIONAL,  // Proporcional à renda de cada membro
    PERCENTAGE,    // Percentual personalizado
    FIXED_AMOUNT,  // Valor fixo para cada membro
    FULL           // 100% de um único membro
}
