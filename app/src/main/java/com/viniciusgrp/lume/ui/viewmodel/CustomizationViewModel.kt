package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Personalização ao vivo. As alterações vão para o store compartilhado
 * e as outras telas observam os mesmos StateFlows.
 */
@HiltViewModel
class CustomizationViewModel @Inject constructor() : ViewModel() {

    val themeMode = AppPreferencesStore.themeMode
    val accentColor = AppPreferencesStore.accentColor
    val visibleModules = AppPreferencesStore.visibleModules
    val compactCorners = AppPreferencesStore.compactCorners
    val hideValues = AppPreferencesStore.hideValues
    val biometricLock = AppPreferencesStore.biometricLock
    val ownPixKey = AppPreferencesStore.ownPixKey
    val ownPixName = AppPreferencesStore.ownPixName
    val ownPixCity = AppPreferencesStore.ownPixCity
    val partnerPixKey = AppPreferencesStore.partnerPixKey
    val partnerPixName = AppPreferencesStore.partnerPixName
    val partnerPixCity = AppPreferencesStore.partnerPixCity

    fun setThemeMode(mode: String) {
        AppPreferencesStore.setThemeMode(mode)
    }

    fun setAccentColor(color: String) {
        AppPreferencesStore.setAccentColor(color)
    }

    fun toggleModule(moduleId: String) {
        AppPreferencesStore.toggleModule(moduleId)
    }

    fun setCompactCorners(enabled: Boolean) {
        AppPreferencesStore.setCompactCorners(enabled)
    }

    fun setHideValues(enabled: Boolean) {
        AppPreferencesStore.setHideValues(enabled)
    }

    fun setBiometricLock(enabled: Boolean) {
        AppPreferencesStore.setBiometricLock(enabled)
    }

    fun setOwnPix(key: String, name: String, city: String) {
        AppPreferencesStore.setOwnPix(key, name, city)
    }

    fun setPartnerPix(key: String, name: String, city: String) {
        AppPreferencesStore.setPartnerPix(key, name, city)
    }
}
