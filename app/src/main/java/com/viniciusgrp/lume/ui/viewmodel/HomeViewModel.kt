package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.ui.screens.home.HomeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MonthSummary(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val balance: Double = 0.0
)

/**
 * ViewModel para a tela Home
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    // TODO: Inject repositories when implemented
) : ViewModel() {
    
    private val _familyModeEnabled = MutableStateFlow(false)
    val familyModeEnabled: StateFlow<Boolean> = _familyModeEnabled.asStateFlow()
    
    private val _currentMode = MutableStateFlow(HomeMode.PERSONAL)
    val currentMode: StateFlow<HomeMode> = _currentMode.asStateFlow()
    
    private val _monthSummary = MutableStateFlow(MonthSummary())
    val monthSummary: StateFlow<MonthSummary> = _monthSummary.asStateFlow()
    
    init {
        loadUserPreferences()
        loadMonthSummary()
    }
    
    private fun loadUserPreferences() {
        viewModelScope.launch {
            // TODO: Carregar preferências do usuário do banco
            // Por enquanto, valores mockados
            _familyModeEnabled.value = false
        }
    }
    
    private fun loadMonthSummary() {
        viewModelScope.launch {
            // TODO: Calcular resumo do mês do banco
            // Por enquanto, valores mockados para demonstração
            _monthSummary.value = MonthSummary(
                income = 5000.00,
                expenses = 3200.00,
                balance = 1800.00
            )
        }
    }
    
    fun switchMode(mode: HomeMode) {
        _currentMode.value = mode
        // Recarregar dados para o modo selecionado
        loadMonthSummary()
    }
}
