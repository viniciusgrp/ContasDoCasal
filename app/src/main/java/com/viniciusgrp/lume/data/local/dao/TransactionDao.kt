package com.viniciusgrp.lume.data.local.dao

import androidx.room.*
import com.viniciusgrp.lume.data.local.entity.Transaction
import com.viniciusgrp.lume.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    
    @Query("""
        SELECT * FROM transactions 
        WHERE user_id = :userId 
        AND transaction_date BETWEEN :startDate AND :endDate
        ORDER BY transaction_date DESC, created_at DESC
    """)
    fun getTransactionsFlow(
        userId: String,
        startDate: Long,
        endDate: Long
    ): Flow<List<Transaction>>
    
    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    suspend fun getTransaction(transactionId: String): Transaction?
    
    @Query("""
        SELECT * FROM transactions 
        WHERE user_id = :userId 
        AND transaction_type = :type
        AND transaction_date BETWEEN :startDate AND :endDate
        ORDER BY transaction_date DESC
    """)
    suspend fun getTransactionsByType(
        userId: String,
        type: TransactionType,
        startDate: Long,
        endDate: Long
    ): List<Transaction>
    
    @Query("""
        SELECT SUM(amount) FROM transactions 
        WHERE user_id = :userId 
        AND transaction_type = :type
        AND status = 'COMPLETED'
        AND transaction_date BETWEEN :startDate AND :endDate
    """)
    suspend fun getTotalByType(
        userId: String,
        type: TransactionType,
        startDate: Long,
        endDate: Long
    ): Double?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)
    
    @Update
    suspend fun updateTransaction(transaction: Transaction)
    
    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE user_id = :userId ORDER BY transaction_date DESC")
    suspend fun list(userId: String): List<Transaction>
}
