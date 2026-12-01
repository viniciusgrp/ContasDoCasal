package com.viniciusgrp.lume.data.local.dao

import androidx.room.*
import com.viniciusgrp.lume.data.local.entity.Account
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    
    @Query("SELECT * FROM accounts WHERE user_id = :userId AND is_active = 1 ORDER BY name ASC")
    fun getAccountsFlow(userId: String): Flow<List<Account>>
    
    @Query("SELECT * FROM accounts WHERE id = :accountId")
    suspend fun getAccount(accountId: String): Account?
    
    @Query("SELECT * FROM accounts WHERE user_id = :userId AND is_active = 1 ORDER BY name ASC")
    suspend fun getAccounts(userId: String): List<Account>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account)
    
    @Update
    suspend fun updateAccount(account: Account)
    
    @Delete
    suspend fun deleteAccount(account: Account)
    
    @Query("UPDATE accounts SET is_active = 0 WHERE id = :accountId")
    suspend fun deactivateAccount(accountId: String)

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun count(): Int

    @Query("SELECT * FROM accounts WHERE user_id = :userId")
    suspend fun list(userId: String): List<Account>

    @Query("SELECT * FROM accounts WHERE user_id = :userId AND name = :name LIMIT 1")
    suspend fun findByName(userId: String, name: String): Account?
}
