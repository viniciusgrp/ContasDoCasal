package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.data.repository.FinanceRepository
import com.viniciusgrp.lume.data.repository.FinanceSnapshot
import com.viniciusgrp.lume.domain.calculator.SettlementCalculator
import com.viniciusgrp.lume.ui.screens.home.BankNotification
import com.viniciusgrp.lume.ui.screens.home.CreditCardData
import com.viniciusgrp.lume.ui.screens.home.HomeMode
import com.viniciusgrp.lume.ui.screens.home.HouseExpense
import com.viniciusgrp.lume.ui.screens.home.PersonalPiggyBank
import com.viniciusgrp.lume.ui.screens.home.PersonalSummary
import com.viniciusgrp.lume.ui.screens.home.PiggyBank
import com.viniciusgrp.lume.ui.screens.home.RecentTransaction
import com.viniciusgrp.lume.ui.screens.home.SettlementSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

data class MonthSummary(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val balance: Double = 0.0
)

/**
 * ViewModel da Home. Os lançamentos, contas, cofrinhos, contas da casa
 * e a fila de notificações vêm do Room e recalculam o acerto na hora.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    val familyModeEnabled = AppPreferencesStore.familyModeEnabled
    val hideValues = AppPreferencesStore.hideValues
    val visibleModules = AppPreferencesStore.visibleModules

    private val _currentMode = MutableStateFlow(HomeMode.PERSONAL)
    val currentMode: StateFlow<HomeMode> = _currentMode.asStateFlow()

    private val _monthSummary = MutableStateFlow(MonthSummary())
    val monthSummary: StateFlow<MonthSummary> = _monthSummary.asStateFlow()

    private val _personalSummary = MutableStateFlow(
        PersonalSummary(0.0, 0.0, 0.0, 0.0)
    )
    val personalSummary: StateFlow<PersonalSummary> = _personalSummary.asStateFlow()

    private val _creditCards = MutableStateFlow<List<CreditCardData>>(emptyList())
    val creditCards: StateFlow<List<CreditCardData>> = _creditCards.asStateFlow()

    private val _personalPiggyBanks = MutableStateFlow<List<PersonalPiggyBank>>(emptyList())
    val personalPiggyBanks: StateFlow<List<PersonalPiggyBank>> = _personalPiggyBanks.asStateFlow()

    private val _recentTransactions = MutableStateFlow<List<RecentTransaction>>(emptyList())
    val recentTransactions: StateFlow<List<RecentTransaction>> = _recentTransactions.asStateFlow()

    private val _settlementSummary = MutableStateFlow(
        SettlementSummary("Ana pagou", 0.0, "Você pagou", 0.0, "", "", 0.0)
    )
    val settlementSummary: StateFlow<SettlementSummary> = _settlementSummary.asStateFlow()

    private val _bankNotifications = MutableStateFlow<List<BankNotification>>(emptyList())
    val bankNotifications: StateFlow<List<BankNotification>> = _bankNotifications.asStateFlow()

    private val _houseExpenses = MutableStateFlow<List<HouseExpense>>(emptyList())
    val houseExpenses: StateFlow<List<HouseExpense>> = _houseExpenses.asStateFlow()

    private val _familyPiggyBanks = MutableStateFlow<List<PiggyBank>>(emptyList())
    val familyPiggyBanks: StateFlow<List<PiggyBank>> = _familyPiggyBanks.asStateFlow()

    private val _subscriptionMonthly = MutableStateFlow(0.0)
    val subscriptionMonthly: StateFlow<Double> = _subscriptionMonthly.asStateFlow()

    private val _subscriptionAnnual = MutableStateFlow(0.0)
    val subscriptionAnnual: StateFlow<Double> = _subscriptionAnnual.asStateFlow()

    private val _subscriptionAlerts = MutableStateFlow(0)
    val subscriptionAlerts: StateFlow<Int> = _subscriptionAlerts.asStateFlow()

    private val _subscriptionUpcoming = MutableStateFlow(0)
    val subscriptionUpcoming: StateFlow<Int> = _subscriptionUpcoming.asStateFlow()

    init {
        viewModelScope.launch {
            financeRepository.observeSnapshot().collect { applySnapshot(it) }
        }
        viewModelScope.launch {
            familyModeEnabled.collect { enabled ->
                if (!enabled) {
                    _currentMode.value = HomeMode.PERSONAL
                }
            }
        }
    }

    fun switchMode(mode: HomeMode) {
        if (!familyModeEnabled.value && mode == HomeMode.FAMILY) return
        _currentMode.value = mode
    }

    fun approveNotification(id: String) {
        viewModelScope.launch { financeRepository.approveNotification(id, null) }
    }

    fun divideNotification(id: String) {
        viewModelScope.launch { financeRepository.approveNotification(id, SplitType.EQUAL) }
    }

    fun ignoreNotification(id: String) {
        viewModelScope.launch { financeRepository.ignoreNotification(id) }
    }

    fun markExpensePaid(id: String) {
        viewModelScope.launch { financeRepository.markBillPaid(id) }
    }

    fun addToFamilyPiggy(id: String, amount: Double = 50.0) {
        viewModelScope.launch { financeRepository.addToPiggy(id, BigDecimal.valueOf(amount)) }
    }

    fun addToPersonalPiggy(id: String, amount: Double = 100.0) {
        viewModelScope.launch { financeRepository.addToPiggy(id, BigDecimal.valueOf(amount)) }
    }

    private fun applySnapshot(snapshot: FinanceSnapshot) {
        val couple = snapshot.expenses.filter { it.type == "expense" && it.payerName.isNotBlank() }
        val anaPaid = couple.filter { it.payerName == "Ana" }.sumOf { it.amount }
        val vocePaid = couple.filter { it.payerName == "Você" }.sumOf { it.amount }
        val total = anaPaid + vocePaid
        val half = total / 2.0
        val result = SettlementCalculator.calculateSettlement(
            BigDecimal.valueOf(anaPaid),
            BigDecimal.valueOf(vocePaid),
            BigDecimal.valueOf(half),
            BigDecimal.valueOf(half)
        )
        val payer = if (result.payerId == "member1") "Ana" else "Você"
        val receiver = if (result.receiverId == "member1") "Ana" else "Você"
        _settlementSummary.value = SettlementSummary(
            member1Name = "Ana pagou",
            member1Paid = anaPaid,
            member2Name = "Você pagou",
            member2Paid = vocePaid,
            payerName = if (result.hasSettlement) payer else "",
            receiverName = if (result.hasSettlement) receiver else "",
            amountToTransfer = result.amount.toDouble()
        )
        val invoice = snapshot.currentInvoice
        val houseShare = half
        _personalSummary.value = PersonalSummary(
            accountsBalance = snapshot.accountsBalance,
            currentInvoice = invoice,
            houseExpensesShare = houseShare,
            netBalance = snapshot.accountsBalance - invoice - houseShare
        )
        _creditCards.value = snapshot.cards.map {
            CreditCardData(it.id, it.name, it.lastDigits, it.currentBalance, it.limit, it.closingDay)
        }
        _personalPiggyBanks.value = snapshot.piggies.filter { !it.family }.map {
            PersonalPiggyBank(it.id, it.name, it.current, it.target)
        }
        _familyPiggyBanks.value = snapshot.piggies.filter { it.family }.map {
            PiggyBank(it.id, it.name, it.icon, it.current, it.target)
        }
        _houseExpenses.value = snapshot.bills.map {
            HouseExpense(it.id, it.name, it.amount, it.dueDay, it.isPaid)
        }
        _bankNotifications.value = snapshot.notifications.map {
            BankNotification(it.id, it.bankName, it.merchant, it.amount, it.installmentLabel)
        }
        _subscriptionMonthly.value = snapshot.subscriptionMonthly
        _subscriptionAnnual.value = snapshot.subscriptionAnnual
        _subscriptionAlerts.value = snapshot.subscriptionAlerts
        _subscriptionUpcoming.value = snapshot.subscriptionUpcoming
        val movements = snapshot.expenses.filter { it.type != "transfer" }
        val income = movements.filter { it.type == "income" }.sumOf { it.amount }
        val expenses = movements.filter { it.type == "expense" }.sumOf { it.amount }
        _monthSummary.value = MonthSummary(income, expenses, income - expenses)
        _recentTransactions.value = movements.take(8).map {
            RecentTransaction(it.id, it.description, it.amount, it.category, it.subcategory, it.type, it.automatic)
        }
    }
}
