package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.AccountChoice
import com.viniciusgrp.lume.data.repository.ExpenseDraft
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.domain.calculator.SettlementCalculator
import com.viniciusgrp.lume.domain.installment.InstallmentPlanner
import com.viniciusgrp.lume.ui.screens.transaction.SplitPreview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {
    
    private val _amount = MutableStateFlow("")
    val amount: StateFlow<String> = _amount.asStateFlow()
    
    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()
    
    private val _selectedSubcategory = MutableStateFlow<String?>(null)
    val selectedSubcategory: StateFlow<String?> = _selectedSubcategory.asStateFlow()
    
    private val _selectedAccount = MutableStateFlow<String?>("Conta Principal")
    val selectedAccount: StateFlow<String?> = _selectedAccount.asStateFlow()

    private val _accounts = MutableStateFlow<List<AccountChoice>>(emptyList())
    val accounts: StateFlow<List<AccountChoice>> = _accounts.asStateFlow()

    private val _creditCard = MutableStateFlow(false)
    val creditCardPayment: StateFlow<Boolean> = _creditCard.asStateFlow()

    private val _installmentCount = MutableStateFlow(1)
    val installmentCount: StateFlow<Int> = _installmentCount.asStateFlow()

    private val _installmentAmount = MutableStateFlow<BigDecimal?>(null)
    val installmentAmount: StateFlow<BigDecimal?> = _installmentAmount.asStateFlow()
    
    private val _divideWithFamily = MutableStateFlow(false)
    val divideWithFamily: StateFlow<Boolean> = _divideWithFamily.asStateFlow()
    
    private val _splitType = MutableStateFlow(SplitType.EQUAL)
    val splitType: StateFlow<SplitType> = _splitType.asStateFlow()
    
    private val _splitPreview = MutableStateFlow<SplitPreview?>(null)
    val splitPreview: StateFlow<SplitPreview?> = _splitPreview.asStateFlow()
    
    val familyModeEnabled = AppPreferencesStore.familyModeEnabled
    val hideValues = AppPreferencesStore.hideValues
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            financeRepository.observeSnapshot().collect { snapshot ->
                _accounts.value = snapshot.accounts
                val selected = _selectedAccount.value
                val match = snapshot.accounts.firstOrNull { it.name == selected }
                if (match != null) {
                    _creditCard.value = match.credit
                } else if (snapshot.accounts.isNotEmpty() && selected == "Conta Principal") {
                    val first = snapshot.accounts.first()
                    _selectedAccount.value = first.name
                    _creditCard.value = first.credit
                }
                refreshInstallment()
            }
        }
    }
    
    fun setAmount(value: String) {
        _amount.value = value
        calculateSplitPreview()
        refreshInstallment()
    }

    fun selectAccount(choice: AccountChoice) {
        _selectedAccount.value = choice.name
        setCreditCardPayment(choice.credit)
    }

    fun setCreditCardPayment(enabled: Boolean) {
        _creditCard.value = enabled
        if (!enabled) _installmentCount.value = 1
        refreshInstallment()
    }

    fun setInstallmentCount(count: Int) {
        _installmentCount.value = count.coerceIn(1, InstallmentPlanner.MAX_COUNT)
        refreshInstallment()
    }
    
    fun setDescription(value: String) {
        _description.value = value
    }
    
    fun setDivideWithFamily(divide: Boolean) {
        _divideWithFamily.value = divide
        if (divide) {
            calculateSplitPreview()
        } else {
            _splitPreview.value = null
        }
    }
    
    fun setSplitType(type: SplitType) {
        _splitType.value = type
        calculateSplitPreview()
    }
    
    private fun calculateSplitPreview() {
        if (!_divideWithFamily.value || _amount.value.isBlank()) {
            _splitPreview.value = null
            return
        }

        val totalAmount = _amount.value.replace(",", ".").toDoubleOrNull() ?: return

        val member1Income = BigDecimal("6000")
        val member2Income = BigDecimal("4000")

        val split = SettlementCalculator.calculateSplit(
            totalAmount = BigDecimal(totalAmount),
            splitType = _splitType.value,
            member1Income = member1Income,
            member2Income = member2Income
        )

        _splitPreview.value = SplitPreview(
            member1Name = "Você",
            member1Amount = split.member1Amount.toDouble(),
            member2Name = "Parceiro(a)",
            member2Amount = split.member2Amount.toDouble()
        )
    }

    private fun refreshInstallment() {
        if (!_creditCard.value || _installmentCount.value <= 1) {
            _installmentAmount.value = null
            return
        }
        val parsed = _amount.value.replace(",", ".").toBigDecimalOrNull() ?: run {
            _installmentAmount.value = null
            return
        }
        _installmentAmount.value = InstallmentPlanner.split(parsed, _installmentCount.value).firstOrNull()
    }
    
    fun saveTransaction() {
        viewModelScope.launch {
            _isLoading.value = true
            val parsed = _amount.value.replace(",", ".").toBigDecimalOrNull()
            if (parsed != null) {
                financeRepository.saveExpense(
                    ExpenseDraft(
                        amount = parsed,
                        description = _description.value,
                        accountName = _selectedAccount.value,
                        categoryName = _selectedCategory.value,
                        subcategoryName = _selectedSubcategory.value,
                        splitType = if (_divideWithFamily.value) _splitType.value else null,
                        installmentsCount = if (_creditCard.value) _installmentCount.value else 1
                    )
                )
            }
            _isLoading.value = false
        }
    }
}
