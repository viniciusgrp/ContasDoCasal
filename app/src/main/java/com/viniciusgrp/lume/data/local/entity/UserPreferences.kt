package com.viniciusgrp.lume.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entidade Room para preferências do usuário
 * Espelha a tabela lume_user_preferences do Supabase
 */
@Entity(
    tableName = "user_preferences",
    foreignKeys = [
        ForeignKey(
            entity = UserProfile::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserPreferences(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,
    
    @ColumnInfo(name = "theme_mode")
    val themeMode: String = "system", // system, light, dark
    
    @ColumnInfo(name = "accent_color")
    val accentColor: String = "esmeralda", // esmeralda, indigo, terracota, ametista, grafite
    
    @ColumnInfo(name = "family_mode_enabled")
    val familyModeEnabled: Boolean = false,
    
    @ColumnInfo(name = "visible_home_modules")
    val visibleHomeModules: String = "couple_settlement,cards,piggy_banks,reminders,notification_capture,installment_projection,subscription_radar,monthly_summary",
    
    @ColumnInfo(name = "compact_corners")
    val compactCorners: Boolean = false,
    
    @ColumnInfo(name = "hide_values")
    val hideValues: Boolean = false,

    @ColumnInfo(name = "biometric_lock", defaultValue = "0")
    val biometricLock: Boolean = false,

    @ColumnInfo(name = "partner_pix_key")
    val partnerPixKey: String? = null,

    @ColumnInfo(name = "partner_pix_name")
    val partnerPixName: String? = null,

    @ColumnInfo(name = "partner_pix_city")
    val partnerPixCity: String? = null,
    
    @ColumnInfo(name = "currency_code")
    val currencyCode: String = "BRL",
    
    @ColumnInfo(name = "closing_day")
    val closingDay: Int = 1,
    
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getVisibleModulesList(): List<String> {
        return visibleHomeModules.split(",").filter { it.isNotBlank() }
    }
    
    fun withUpdatedModules(modules: List<String>): UserPreferences {
        return copy(
            visibleHomeModules = modules.joinToString(","),
            updatedAt = System.currentTimeMillis()
        )
    }
}
