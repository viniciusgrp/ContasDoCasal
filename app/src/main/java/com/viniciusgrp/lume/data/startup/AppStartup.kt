package com.viniciusgrp.lume.data.startup

import com.viniciusgrp.lume.data.local.LumeDatabase
import com.viniciusgrp.lume.data.local.entity.UserPreferences
import com.viniciusgrp.lume.data.local.entity.UserProfile
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.remote.SupabaseSync
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.data.repository.LocalUser
import io.github.jan.supabase.gotrue.Auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppStartup @Inject constructor(
    private val database: LumeDatabase,
    private val financeRepository: FinanceRepository,
    private val sync: SupabaseSync,
    private val auth: Auth
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun start() {
        AppPreferencesStore.onChanged = { scope.launch { persist() } }
        scope.launch {
            financeRepository.ensureSeed()
            hydrate()
            financeRepository.refreshFromRemote()
        }
    }

    private suspend fun hydrate() {
        val userId = currentUserId()
        val prefs = database.userPreferencesDao().getPreferences(userId)
        val profile = database.userProfileDao().getProfile(userId)
        AppPreferencesStore.hydrate(
            themeMode = prefs?.themeMode ?: "system",
            accentColor = prefs?.accentColor ?: "esmeralda",
            familyModeEnabled = prefs?.familyModeEnabled ?: false,
            visibleModules = prefs?.getVisibleModulesList() ?: AppPreferencesStore.visibleModules.value,
            compactCorners = prefs?.compactCorners ?: false,
            hideValues = prefs?.hideValues ?: false,
            ownPixKey = profile?.pixKey.orEmpty(),
            ownPixName = profile?.pixMerchantName.orEmpty(),
            ownPixCity = profile?.pixCity.orEmpty(),
            partnerPixKey = prefs?.partnerPixKey.orEmpty(),
            partnerPixName = prefs?.partnerPixName.orEmpty(),
            partnerPixCity = prefs?.partnerPixCity.orEmpty(),
            biometricLock = prefs?.biometricLock ?: false
        )
    }

    private suspend fun persist() {
        val userId = currentUserId()
        val existingProfile = database.userProfileDao().getProfile(userId)
            ?: UserProfile(id = userId, displayName = "Você")
        val profile = existingProfile.copy(
            pixKey = AppPreferencesStore.ownPixKey.value.ifBlank { null },
            pixMerchantName = AppPreferencesStore.ownPixName.value.ifBlank { null },
            pixCity = AppPreferencesStore.ownPixCity.value.ifBlank { null },
            updatedAt = System.currentTimeMillis()
        )
        database.userProfileDao().insertProfile(profile)
        val existing = database.userPreferencesDao().getPreferences(userId)
            ?: UserPreferences(userId = userId)
        database.userPreferencesDao().insertPreferences(
            existing.copy(
                themeMode = AppPreferencesStore.themeMode.value,
                accentColor = AppPreferencesStore.accentColor.value,
                familyModeEnabled = AppPreferencesStore.familyModeEnabled.value,
                visibleHomeModules = AppPreferencesStore.visibleModules.value.joinToString(","),
                compactCorners = AppPreferencesStore.compactCorners.value,
                hideValues = AppPreferencesStore.hideValues.value,
                partnerPixKey = AppPreferencesStore.partnerPixKey.value.ifBlank { null },
                partnerPixName = AppPreferencesStore.partnerPixName.value.ifBlank { null },
                partnerPixCity = AppPreferencesStore.partnerPixCity.value.ifBlank { null },
                biometricLock = AppPreferencesStore.biometricLock.value,
                updatedAt = System.currentTimeMillis()
            )
        )
        sync.pushProfilePix(profile)
    }

    private fun currentUserId(): String =
        runCatching { auth.currentUserOrNull()?.id }.getOrNull() ?: LocalUser.ID
}
