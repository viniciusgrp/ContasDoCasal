package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade Room para perfis de usuário
 * Espelha a tabela lume_profiles do Supabase
 */
@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey
    val id: String,
    
    @ColumnInfo(name = "display_name")
    val displayName: String? = null,
    
    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String? = null,

    @ColumnInfo(name = "pix_key")
    val pixKey: String? = null,

    @ColumnInfo(name = "pix_merchant_name")
    val pixMerchantName: String? = null,

    @ColumnInfo(name = "pix_city")
    val pixCity: String? = null,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
