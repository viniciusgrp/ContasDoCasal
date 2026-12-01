package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomizationViewModel @Inject constructor(
    // TODO: Inject PreferencesRepository
) : ViewModel() {
    
    private val _themeMode = MutableStateFlow("system")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()
    
    private val _accentColor = MutableStateFlow("esmeralda")
    val accentColor: StateFlow<String> = _accentColor.asStateFlow()
    
    private val _visibleModules = MutableStateFlow(
        listOf("couple_settlement", "cards", "piggy_banks", "reminders", "notification_capture")
    )
    val visibleModules: StateFlow<List<String>> = _visibleModules.asStateFlow()
    
    private val _compactCorners = MutableStateFlow(false)
    val compactCorners: StateFlow<Boolean> = _compactCorners.asStateFlow()
    
    private val _hideValues = MutableStateFlow(false)
    val hideValues: StateFlow<Boolean> = _hideValues.asStateFlow()
    
    init {
        loadPreferences()
    }
    
    private fun loadPreferences() {
        viewModelScope.launch {
            // TODO: Load from Room/DataStore
            // For now, using default values
        }
    }
    
    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            _themeMode.value = mode
            savePreferences()
        }
    }
    
    fun setAccentColor(color: String) {
        viewModelScope.launch {
            _accentColor.value = color
            savePreferences()
        }
    }
    
    fun toggleModule(moduleId: String) {
        viewModelScope.launch {
            val currentModules = _visibleModules.value.toMutableList()
            if (currentModules.contains(moduleId)) {
                currentModules.remove(moduleId)
            } else {
                currentModules.add(moduleId)
            }
            _visibleModules.value = currentModules
            savePreferences()
        }
    }
    
    fun setCompactCorners(enabled: Boolean) {
        viewModelScope.launch {
            _compactCorners.value = enabled
            savePreferences()
        }
    }
    
    fun setHideValues(enabled: Boolean) {
        viewModelScope.launch {
            _hideValues.value = enabled
            savePreferences()
        }
    }
    
    private suspend fun savePreferences() {
        // TODO: Save to Room/DataStore
        // This should update UserPreferences in the database
        // and trigger UI updates throughout the app
    }
}
