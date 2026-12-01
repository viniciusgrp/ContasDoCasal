package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.domain.installment.InstallmentProjection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InstallmentProjectionViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {
    val hideValues = AppPreferencesStore.hideValues

    private val _months = MutableStateFlow(12)
    val months: StateFlow<Int> = _months.asStateFlow()

    private val _cardId = MutableStateFlow<String?>(null)
    val cardId: StateFlow<String?> = _cardId.asStateFlow()

    private val _cards = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val cards: StateFlow<List<Pair<String, String>>> = _cards.asStateFlow()

    private val _projection = MutableStateFlow(InstallmentProjection(emptyList(), emptyList()))
    val projection: StateFlow<InstallmentProjection> = _projection.asStateFlow()
    private var loadJob: Job? = null

    fun start(initialCardId: String?) {
        _cardId.value = initialCardId?.takeIf { it.isNotBlank() }
        refresh()
    }

    fun setMonths(value: Int) {
        _months.value = if (value <= 6) 6 else 12
        refresh()
    }

    fun setCard(id: String?) {
        _cardId.value = id
        refresh()
    }

    private fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val snapshot = financeRepository.installmentProjection(null, 12)
            _cards.value = snapshot.purchases
                .mapNotNull { purchase -> purchase.cardId?.let { it to purchase.cardName } }
                .distinct()
            _projection.value = financeRepository.installmentProjection(_cardId.value, _months.value)
        }
    }
}
