package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entidade Room para categorias
 * Espelha a tabela lume_categories do Supabase
 * Suporta hierarquia (categoria/subcategoria) via parent_id
 */
@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = UserProfile::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["parent_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Category(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "user_id")
    val userId: String? = null,
    
    @ColumnInfo(name = "household_id")
    val householdId: String? = null,
    
    @ColumnInfo(name = "parent_id")
    val parentId: String? = null,
    
    val name: String,
    
    val icon: String? = null,
    
    val color: String = "#6366f1",
    
    @ColumnInfo(name = "category_type")
    val categoryType: CategoryType,
    
    @ColumnInfo(name = "is_system")
    val isSystem: Boolean = false,
    
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

enum class CategoryType {
    EXPENSE,
    INCOME
}
