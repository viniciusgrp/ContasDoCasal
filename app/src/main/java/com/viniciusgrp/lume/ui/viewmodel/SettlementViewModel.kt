package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.domain.calculator.SettlementCalculator
import com.viniciusgrp.lume.ui.screens.settlement.MemberData
import com.viniciusgrp.lume.ui.screens.settlement.SettlementResult
import com.viniciusgrp.lume.ui.screens.settlement.SettlementTransaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {
    
    private val _splitMode = MutableStateFlow(SplitType.EQUAL)
    val splitMode: StateFlow<SplitType> = _splitMode.asStateFlow()
    
    private val _member1Data = MutableStateFlow(
        MemberData("Ana", 0.0, 0.0, 6000.0)
    )
    val member1Data: StateFlow<MemberData> = _member1Data.asStateFlow()
    
    private val _member2Data = MutableStateFlow(
        MemberData("Você", 0.0, 0.0, 4000.0)
    )
    val member2Data: StateFlow<MemberData> = _member2Data.asStateFlow()
    
    private val _settlementResult = MutableStateFlow<SettlementResult?>(null)
    val settlementResult: StateFlow<SettlementResult?> = _settlementResult.asStateFlow()
    
    private val _transactions = MutableStateFlow<List<SettlementTransaction>>(emptyList())
    val transactions: StateFlow<List<SettlementTransaction>> = _transactions.asStateFlow()
    
    val hideValues = AppPreferencesStore.hideValues
    
    private val _showConfirmation = MutableStateFlow(false)
    val showConfirmation: StateFlow<Boolean> = _showConfirmation.asStateFlow()
    
    init {
        viewModelScope.launch {
            financeRepository.observeSnapshot().collect { snapshot ->
                val rows = snapshot.expenses
                    .filter { it.type == "expense" && it.payerName.isNotBlank() }
                    .map {
                        SettlementTransaction(
                            id = it.id,
                            description = it.description,
                            amount = it.amount,
                            category = it.category,
                            paidBy = it.payerName
                        )
                    }
                _transactions.value = rows
                _member1Data.value = MemberData(
                    name = "Ana",
                    totalPaid = rows.filter { it.paidBy == "Ana" }.sumOf { it.amount },
                    shouldPay = 0.0,
                    income = 6000.0
                )
                _member2Data.value = MemberData(
                    name = "Você",
                    totalPaid = rows.filter { it.paidBy == "Você" }.sumOf { it.amount },
                    shouldPay = 0.0,
                    income = 4000.0
                )
                calculateSettlement()
            }
        }
    }
    
    fun switchSplitMode(mode: SplitType) {
        _splitMode.value = mode
        calculateSettlement()
    }
    
    private fun calculateSettlement() {
        viewModelScope.launch {
            val member1 = _member1Data.value
            val member2 = _member2Data.value
            val totalExpenses = member1.totalPaid + member2.totalPaid
            
            val (m1Share, m2Share) = when (_splitMode.value) {
                SplitType.EQUAL -> {
                    val half = totalExpenses / 2
                    Pair(half, half)
                }
                SplitType.PROPORTIONAL -> {
                    val totalIncome = member1.income!! + member2.income!!
                    val m1Percentage = member1.income / totalIncome
                    val m1Share = totalExpenses * m1Percentage
                    Pair(m1Share, totalExpenses - m1Share)
                }
                else -> Pair(totalExpenses / 2, totalExpenses / 2)
            }
            
            _member1Data.value = member1.copy(shouldPay = m1Share)
            _member2Data.value = member2.copy(shouldPay = m2Share)
            
            val result = SettlementCalculator.calculateSettlement(
                BigDecimal.valueOf(member1.totalPaid),
                BigDecimal.valueOf(member2.totalPaid),
                BigDecimal.valueOf(m1Share),
                BigDecimal.valueOf(m2Share)
            )
            
            val payerName = when (result.payerId) {
                "member1" -> "Ana"
                "member2" -> "Você"
                else -> ""
            }
            val receiverName = when (result.receiverId) {
                "member1" -> "Ana"
                "member2" -> "Você"
                else -> ""
            }
            _settlementResult.value = SettlementResult(
                payerName = payerName,
                receiverName = receiverName,
                amount = result.amount.toDouble(),
                hasSettlement = result.hasSettlement
            )
        }
    }
    
    fun showConfirmationDialog() {
        _showConfirmation.value = true
    }
    
    fun hideConfirmationDialog() {
        _showConfirmation.value = false
    }
    
    fun registerSettlement() {
        viewModelScope.launch {
            val result = _settlementResult.value
            if (result != null && result.hasSettlement) {
                financeRepository.saveSettlement(
                    payer = result.payerName,
                    receiver = result.receiverName,
                    amount = BigDecimal.valueOf(result.amount)
                )
            }
            _showConfirmation.value = false
        }
    }
}
