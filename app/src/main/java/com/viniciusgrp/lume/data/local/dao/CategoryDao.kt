package com.viniciusgrp.lume.data.local.dao

import androidx.room.*
import com.viniciusgrp.lume.data.local.entity.Category
import com.viniciusgrp.lume.data.local.entity.CategoryType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    
    @Query("""
        SELECT * FROM categories 
        WHERE (is_system = 1 OR user_id = :userId OR household_id = :householdId)
        AND is_active = 1
        AND category_type = :type
        ORDER BY is_system DESC, name ASC
    """)
    fun getCategoriesFlow(
        userId: String,
        householdId: String?,
        type: CategoryType
    ): Flow<List<Category>>
    
    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun getCategory(categoryId: String): Category?
    
    @Query("""
        SELECT * FROM categories 
        WHERE parent_id = :parentId 
        AND is_active = 1
        ORDER BY name ASC
    """)
    suspend fun getSubcategories(parentId: String): List<Category>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)
    
    @Update
    suspend fun updateCategory(category: Category)
    
    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM categories WHERE user_id = :userId OR is_system = 1")
    suspend fun listForUser(userId: String): List<Category>

    @Query("SELECT * FROM categories WHERE name = :name AND (user_id = :userId OR is_system = 1) LIMIT 1")
    suspend fun findByName(userId: String, name: String): Category?
}
