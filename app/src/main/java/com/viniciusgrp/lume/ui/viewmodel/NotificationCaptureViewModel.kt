package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.local.entity.MonitoredBankEntity
import com.viniciusgrp.lume.data.local.entity.NotificationRuleEntity
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.data.repository.LocalUser
import com.viniciusgrp.lume.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NotificationCaptureViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val _banks = MutableStateFlow<List<MonitoredBankEntity>>(emptyList())
    val banks: StateFlow<List<MonitoredBankEntity>> = _banks.asStateFlow()

    private val _rules = MutableStateFlow<List<NotificationRuleEntity>>(emptyList())
    val rules: StateFlow<List<NotificationRuleEntity>> = _rules.asStateFlow()

    private val userId = MutableStateFlow(LocalUser.ID)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            financeRepository.ensureSeed()
            _banks.value = notificationRepository.banks()
            _rules.value = notificationRepository.rules()
            userId.value = _rules.value.firstOrNull()?.userId ?: LocalUser.ID
        }
    }

    fun setBankEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            notificationRepository.setBankEnabled(packageName, enabled)
            _banks.value = notificationRepository.banks()
        }
    }

    fun saveRule(
        merchant: String,
        category: String,
        subcategory: String,
        autoApprove: Boolean,
        splitWithFamily: Boolean
    ) {
        if (merchant.isBlank() || category.isBlank()) return
        viewModelScope.launch {
            notificationRepository.saveRule(
                NotificationRuleEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId.value,
                    merchantContains = merchant.trim(),
                    categoryName = category.trim(),
                    subcategoryName = subcategory.trim().ifBlank { category.trim() },
                    autoApprove = autoApprove,
                    splitWithFamily = splitWithFamily,
                    splitType = if (splitWithFamily) SplitType.EQUAL.name else null
                )
            )
            _rules.value = notificationRepository.rules()
        }
    }

    fun deleteRule(id: String) {
        viewModelScope.launch {
            notificationRepository.deleteRule(id)
            _rules.value = notificationRepository.rules()
        }
    }
}
