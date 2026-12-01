package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.local.entity.SplitType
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
    // TODO: Inject repositories
) : ViewModel() {
    
    private val _splitMode = MutableStateFlow(SplitType.EQUAL)
    val splitMode: StateFlow<SplitType> = _splitMode.asStateFlow()
    
    private val _member1Data = MutableStateFlow(
        MemberData("Ana", 1800.0, 1400.0, 6000.0)
    )
    val member1Data: StateFlow<MemberData> = _member1Data.asStateFlow()
    
    private val _member2Data = MutableStateFlow(
        MemberData("Vinícius", 1000.0, 1400.0, 4000.0)
    )
    val member2Data: StateFlow<MemberData> = _member2Data.asStateFlow()
    
    private val _settlementResult = MutableStateFlow<SettlementResult?>(null)
    val settlementResult: StateFlow<SettlementResult?> = _settlementResult.asStateFlow()
    
    private val _transactions = MutableStateFlow<List<SettlementTransaction>>(emptyList())
    val transactions: StateFlow<List<SettlementTransaction>> = _transactions.asStateFlow()
    
    private val _hideValues = MutableStateFlow(false)
    val hideValues: StateFlow<Boolean> = _hideValues.asStateFlow()
    
    private val _showConfirmation = MutableStateFlow(false)
    val showConfirmation: StateFlow<Boolean> = _showConfirmation.asStateFlow()
    
    init {
        loadMockData()
        calculateSettlement()
    }
    
    private fun loadMockData() {
        _transactions.value = listOf(
            SettlementTransaction("1", "Supermercado", 450.0, "Alimentação", "Ana"),
            SettlementTransaction("2", "Condomínio", 800.0, "Moradia", "Ana"),
            SettlementTransaction("3", "Internet", 120.0, "Moradia", "Vinícius"),
            SettlementTransaction("4", "Farmácia", 180.0, "Saúde", "Ana"),
            SettlementTransaction("5", "Conta de luz", 250.0, "Moradia", "Vinícius")
        )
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
            
            _settlementResult.value = SettlementResult(
                payerName = result.payerId ?: "",
                receiverName = result.receiverId ?: "",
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
            // TODO: Save settlement to database
            _showConfirmation.value = false
            // Reset values after settlement
        }
    }
}
