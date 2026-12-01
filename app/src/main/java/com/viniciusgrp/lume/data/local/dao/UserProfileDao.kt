package com.viniciusgrp.lume.data.local.dao

import androidx.room.*
import com.viniciusgrp.lume.data.local.entity.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    
    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    fun getProfileFlow(userId: String): Flow<UserProfile?>
    
    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    suspend fun getProfile(userId: String): UserProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)
    
    @Update
    suspend fun updateProfile(profile: UserProfile)
    
    @Delete
    suspend fun deleteProfile(profile: UserProfile)
}
