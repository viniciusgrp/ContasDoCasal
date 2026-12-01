package com.viniciusgrp.lume.data.preferences

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private val defaultHomeModules = listOf(
    "couple_settlement",
    "cards",
    "piggy_banks",
    "reminders",
    "notification_capture",
    "installment_projection",
    "subscription_radar",
    "monthly_summary"
)

/**
 * Preferências em memória compartilhadas por todas as telas.
 * O AppStartup grava cada alteração no Room e, com sessão, no Supabase.
 */
object AppPreferencesStore {
    private val _themeMode = MutableStateFlow("system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _accentColor = MutableStateFlow("esmeralda")
    val accentColor: StateFlow<String> = _accentColor.asStateFlow()

    private val _familyModeEnabled = MutableStateFlow(false)
    val familyModeEnabled: StateFlow<Boolean> = _familyModeEnabled.asStateFlow()

    private val _visibleModules = MutableStateFlow(defaultHomeModules)
    val visibleModules: StateFlow<List<String>> = _visibleModules.asStateFlow()

    private val _compactCorners = MutableStateFlow(false)
    val compactCorners: StateFlow<Boolean> = _compactCorners.asStateFlow()

    private val _hideValues = MutableStateFlow(false)
    val hideValues: StateFlow<Boolean> = _hideValues.asStateFlow()

    private val _biometricLock = MutableStateFlow(false)
    val biometricLock: StateFlow<Boolean> = _biometricLock.asStateFlow()

    private val _pendingInviteCode = MutableStateFlow<String?>(null)
    val pendingInviteCode: StateFlow<String?> = _pendingInviteCode.asStateFlow()

    private val _ownPixKey = MutableStateFlow("")
    val ownPixKey: StateFlow<String> = _ownPixKey.asStateFlow()

    private val _ownPixName = MutableStateFlow("")
    val ownPixName: StateFlow<String> = _ownPixName.asStateFlow()

    private val _ownPixCity = MutableStateFlow("")
    val ownPixCity: StateFlow<String> = _ownPixCity.asStateFlow()

    private val _partnerPixKey = MutableStateFlow("")
    val partnerPixKey: StateFlow<String> = _partnerPixKey.asStateFlow()

    private val _partnerPixName = MutableStateFlow("")
    val partnerPixName: StateFlow<String> = _partnerPixName.asStateFlow()

    private val _partnerPixCity = MutableStateFlow("")
    val partnerPixCity: StateFlow<String> = _partnerPixCity.asStateFlow()

    var onChanged: (() -> Unit)? = null
    private var silent = false

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        notifyChanged()
    }

    fun setAccentColor(color: String) {
        _accentColor.value = color
        notifyChanged()
    }

    fun setFamilyMode(enabled: Boolean) {
        _familyModeEnabled.value = enabled
        notifyChanged()
    }

    fun setVisibleModules(modules: List<String>) {
        _visibleModules.value = modules
        notifyChanged()
    }

    fun toggleModule(moduleId: String) {
        val current = _visibleModules.value.toMutableList()
        if (!current.remove(moduleId)) {
            current.add(moduleId)
        }
        _visibleModules.value = current
        notifyChanged()
    }

    fun setCompactCorners(enabled: Boolean) {
        _compactCorners.value = enabled
        notifyChanged()
    }

    fun setHideValues(enabled: Boolean) {
        _hideValues.value = enabled
        notifyChanged()
    }

    fun toggleHideValues() {
        setHideValues(!_hideValues.value)
    }

    fun setBiometricLock(enabled: Boolean) {
        _biometricLock.value = enabled
        notifyChanged()
    }

    fun setPendingInvite(code: String?) {
        _pendingInviteCode.value = code?.takeIf { it.isNotBlank() }
    }

    fun setOwnPix(key: String, name: String, city: String) {
        _ownPixKey.value = key
        _ownPixName.value = name
        _ownPixCity.value = city
        notifyChanged()
    }

    fun setPartnerPix(key: String, name: String, city: String) {
        _partnerPixKey.value = key
        _partnerPixName.value = name
        _partnerPixCity.value = city
        notifyChanged()
    }

    fun hydrate(
        themeMode: String,
        accentColor: String,
        familyModeEnabled: Boolean,
        visibleModules: List<String>,
        compactCorners: Boolean,
        hideValues: Boolean,
        ownPixKey: String,
        ownPixName: String,
        ownPixCity: String,
        partnerPixKey: String,
        partnerPixName: String,
        partnerPixCity: String,
        biometricLock: Boolean = false
    ) {
        silent = true
        _themeMode.value = themeMode
        _accentColor.value = accentColor
        _familyModeEnabled.value = familyModeEnabled
        _visibleModules.value = mergeNewHomeModules(visibleModules)
        _compactCorners.value = compactCorners
        _hideValues.value = hideValues
        _biometricLock.value = biometricLock
        _ownPixKey.value = ownPixKey
        _ownPixName.value = ownPixName
        _ownPixCity.value = ownPixCity
        _partnerPixKey.value = partnerPixKey
        _partnerPixName.value = partnerPixName
        _partnerPixCity.value = partnerPixCity
        silent = false
    }

    fun reset() {
        silent = true
        _themeMode.value = "system"
        _accentColor.value = "esmeralda"
        _familyModeEnabled.value = false
        _visibleModules.value = defaultHomeModules
        _compactCorners.value = false
        _hideValues.value = false
        _biometricLock.value = false
        _pendingInviteCode.value = null
        _ownPixKey.value = ""
        _ownPixName.value = ""
        _ownPixCity.value = ""
        _partnerPixKey.value = ""
        _partnerPixName.value = ""
        _partnerPixCity.value = ""
        silent = false
    }

    fun mergeNewHomeModules(modules: List<String>): List<String> {
        val legacy = listOf(
            "couple_settlement",
            "cards",
            "piggy_banks",
            "reminders",
            "notification_capture"
        )
        if (modules != legacy) return modules
        return modules + listOf(
            "installment_projection",
            "subscription_radar",
            "monthly_summary"
        )
    }

    private fun notifyChanged() {
        if (!silent) onChanged?.invoke()
    }
}
