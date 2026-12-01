package com.viniciusgrp.lume.data.local.dao

import androidx.room.*
import com.viniciusgrp.lume.data.local.entity.TransactionSplit
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionSplitDao {
    
    @Query("SELECT * FROM transaction_splits WHERE transaction_id = :transactionId")
    fun getSplitsFlow(transactionId: String): Flow<List<TransactionSplit>>
    
    @Query("SELECT * FROM transaction_splits WHERE transaction_id = :transactionId")
    suspend fun getSplits(transactionId: String): List<TransactionSplit>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplit(split: TransactionSplit)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplits(splits: List<TransactionSplit>)
    
    @Query("DELETE FROM transaction_splits WHERE transaction_id = :transactionId")
    suspend fun deleteSplitsByTransaction(transactionId: String)
}
