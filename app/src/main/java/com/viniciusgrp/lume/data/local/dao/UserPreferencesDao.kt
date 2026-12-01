package com.viniciusgrp.lume.data.local.dao

import androidx.room.*
import com.viniciusgrp.lume.data.local.entity.UserPreferences
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferencesDao {
    
    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    fun getPreferencesFlow(userId: String): Flow<UserPreferences?>
    
    @Query("SELECT * FROM user_preferences WHERE user_id = :userId")
    suspend fun getPreferences(userId: String): UserPreferences?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreferences(preferences: UserPreferences)
    
    @Update
    suspend fun updatePreferences(preferences: UserPreferences)
}
