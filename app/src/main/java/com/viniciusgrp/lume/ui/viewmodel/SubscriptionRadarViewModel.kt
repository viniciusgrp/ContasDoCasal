package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.data.repository.SubscriptionDraft
import com.viniciusgrp.lume.domain.subscription.RecurringSuggestion
import com.viniciusgrp.lume.domain.subscription.SubscriptionScope
import com.viniciusgrp.lume.domain.subscription.SubscriptionScreenData
import com.viniciusgrp.lume.domain.subscription.SubscriptionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class SubscriptionRadarViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {
    val hideValues = AppPreferencesStore.hideValues

    private val _state = MutableStateFlow<SubscriptionScreenData?>(null)
    val state: StateFlow<SubscriptionScreenData?> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = financeRepository.subscriptionState()
        }
    }

    fun save(draft: SubscriptionDraft) {
        viewModelScope.launch {
            financeRepository.saveSubscription(draft)
            refresh()
        }
    }

    fun setStatus(id: String, status: SubscriptionStatus) {
        viewModelScope.launch {
            financeRepository.setSubscriptionStatus(id, status)
            refresh()
        }
    }

    fun accept(suggestion: RecurringSuggestion) {
        viewModelScope.launch {
            financeRepository.acceptSuggestion(suggestion)
            refresh()
        }
    }

    fun applyAdjustment(id: String, amount: BigDecimal) {
        viewModelScope.launch {
            financeRepository.applyPriceAdjustment(id, amount)
            refresh()
        }
    }

    fun draftFrom(
        id: String?,
        name: String,
        merchant: String,
        day: String,
        amount: String,
        category: String,
        subcategory: String,
        scope: SubscriptionScope
    ): SubscriptionDraft? {
        val parsed = amount.replace(",", ".").toBigDecimalOrNull() ?: return null
        return SubscriptionDraft(
            id = id,
            name = name.ifBlank { merchant },
            merchant = merchant.ifBlank { name },
            billingDay = day.toIntOrNull()?.coerceIn(1, 31) ?: 1,
            amount = parsed,
            categoryName = category,
            subcategoryName = subcategory,
            scope = scope
        )
    }
}
