package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.domain.format.BrazilZone
import com.viniciusgrp.lume.domain.summary.MonthlySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class MonthlySummaryViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {
    val hideValues = AppPreferencesStore.hideValues
    private val currentMonth = YearMonth.now(BrazilZone)

    private val _month = MutableStateFlow(currentMonth)
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    private val _summary = MutableStateFlow<MonthlySummary?>(null)
    val summary: StateFlow<MonthlySummary?> = _summary.asStateFlow()

    init {
        refresh()
    }

    fun previousMonth() {
        _month.value = _month.value.minusMonths(1)
        refresh()
    }

    fun nextMonth() {
        if (_month.value < currentMonth) {
            _month.value = _month.value.plusMonths(1)
            refresh()
        }
    }

    fun canGoForward(): Boolean = _month.value < currentMonth

    private fun refresh() {
        viewModelScope.launch {
            _summary.value = financeRepository.monthlySummary(_month.value)
        }
    }
}
