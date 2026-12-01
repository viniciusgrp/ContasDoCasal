package com.viniciusgrp.lume.data.preferences

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Preferências em memória compartilhadas por todas as telas.
 * Espelha os campos de lume_user_preferences e mantém Tema, cor,
 * Modo Família, módulos e máscaras consistentes sem esperar o Room.
 */
object AppPreferencesStore {
    private val _themeMode = MutableStateFlow("system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _accentColor = MutableStateFlow("esmeralda")
    val accentColor: StateFlow<String> = _accentColor.asStateFlow()

    private val _familyModeEnabled = MutableStateFlow(false)
    val familyModeEnabled: StateFlow<Boolean> = _familyModeEnabled.asStateFlow()

    private val _visibleModules = MutableStateFlow(
        listOf(
            "couple_settlement",
            "cards",
            "piggy_banks",
            "reminders",
            "notification_capture"
        )
    )
    val visibleModules: StateFlow<List<String>> = _visibleModules.asStateFlow()

    private val _compactCorners = MutableStateFlow(false)
    val compactCorners: StateFlow<Boolean> = _compactCorners.asStateFlow()

    private val _hideValues = MutableStateFlow(false)
    val hideValues: StateFlow<Boolean> = _hideValues.asStateFlow()

    private val _pendingInviteCode = MutableStateFlow<String?>(null)
    val pendingInviteCode: StateFlow<String?> = _pendingInviteCode.asStateFlow()

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
    }

    fun setAccentColor(color: String) {
        _accentColor.value = color
    }

    fun setFamilyMode(enabled: Boolean) {
        _familyModeEnabled.value = enabled
    }

    fun setVisibleModules(modules: List<String>) {
        _visibleModules.value = modules
    }

    fun toggleModule(moduleId: String) {
        val current = _visibleModules.value.toMutableList()
        if (!current.remove(moduleId)) {
            current.add(moduleId)
        }
        _visibleModules.value = current
    }

    fun setCompactCorners(enabled: Boolean) {
        _compactCorners.value = enabled
    }

    fun setHideValues(enabled: Boolean) {
        _hideValues.value = enabled
    }

    fun setPendingInvite(code: String?) {
        _pendingInviteCode.value = code?.takeIf { it.isNotBlank() }
    }

    fun reset() {
        _themeMode.value = "system"
        _accentColor.value = "esmeralda"
        _familyModeEnabled.value = false
        _visibleModules.value = listOf(
            "couple_settlement",
            "cards",
            "piggy_banks",
            "reminders",
            "notification_capture"
        )
        _compactCorners.value = false
        _hideValues.value = false
        _pendingInviteCode.value = null
    }
}
