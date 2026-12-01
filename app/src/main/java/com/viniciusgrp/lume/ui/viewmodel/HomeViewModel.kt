package com.viniciusgrp.lume.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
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
import javax.inject.Inject

data class MonthSummary(
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val balance: Double = 0.0
)

/**
 * ViewModel da Home. Lê preferências do store compartilhado
 * para o Modo Família, módulos visíveis e ocultar valores
 * refletirem a Personalização na hora.
 */
@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    val familyModeEnabled = AppPreferencesStore.familyModeEnabled
    val hideValues = AppPreferencesStore.hideValues
    val visibleModules = AppPreferencesStore.visibleModules

    private val _currentMode = MutableStateFlow(HomeMode.PERSONAL)
    val currentMode: StateFlow<HomeMode> = _currentMode.asStateFlow()

    private val _monthSummary = MutableStateFlow(
        MonthSummary(income = 5000.0, expenses = 3200.0, balance = 1800.0)
    )
    val monthSummary: StateFlow<MonthSummary> = _monthSummary.asStateFlow()

    private val _personalSummary = MutableStateFlow(
        PersonalSummary(
            accountsBalance = 12480.32,
            currentInvoice = 2318.90,
            houseExpensesShare = 2500.0,
            netBalance = 7661.42
        )
    )
    val personalSummary: StateFlow<PersonalSummary> = _personalSummary.asStateFlow()

    private val _creditCards = MutableStateFlow(
        listOf(
            CreditCardData("1", "Nubank Ultravioleta", "4921", 2318.90, 14000.0, 8),
            CreditCardData("2", "Itaú Click", "1184", 640.00, 8000.0, 12)
        )
    )
    val creditCards: StateFlow<List<CreditCardData>> = _creditCards.asStateFlow()

    private val _personalPiggyBanks = MutableStateFlow(
        listOf(PersonalPiggyBank("p1", "Reserva de Emergência", 21000.0, 30000.0))
    )
    val personalPiggyBanks: StateFlow<List<PersonalPiggyBank>> = _personalPiggyBanks.asStateFlow()

    private val _recentTransactions = MutableStateFlow(
        listOf(
            RecentTransaction("t1", "Supermercado Zona Sul", 148.90, "Alimentação", "Mercado", "expense", true),
            RecentTransaction("t2", "Salário", 9000.0, "Receita", "Salário", "income", false),
            RecentTransaction("t3", "Uber", 32.40, "Transporte", "App", "expense", true)
        )
    )
    val recentTransactions: StateFlow<List<RecentTransaction>> = _recentTransactions.asStateFlow()

    private val _settlementSummary = MutableStateFlow(
        SettlementSummary(
            member1Name = "Ana pagou",
            member1Paid = 2840.0,
            member2Name = "Você pagou",
            member2Paid = 2160.0,
            payerName = "Você",
            receiverName = "Ana",
            amountToTransfer = 340.0
        )
    )
    val settlementSummary: StateFlow<SettlementSummary> = _settlementSummary.asStateFlow()

    private val _bankNotifications = MutableStateFlow(
        listOf(
            BankNotification("n1", "Nubank", "Supermercado Zona Sul", 148.90)
        )
    )
    val bankNotifications: StateFlow<List<BankNotification>> = _bankNotifications.asStateFlow()

    private val _houseExpenses = MutableStateFlow(
        listOf(
            HouseExpense("h1", "Aluguel", 2400.0, 5, false),
            HouseExpense("h2", "Condomínio", 620.0, 10, true)
        )
    )
    val houseExpenses: StateFlow<List<HouseExpense>> = _houseExpenses.asStateFlow()

    private val _familyPiggyBanks = MutableStateFlow(
        listOf(PiggyBank("f1", "Viagem de fim de ano", "🏖️", 4200.0, 8000.0))
    )
    val familyPiggyBanks: StateFlow<List<PiggyBank>> = _familyPiggyBanks.asStateFlow()

    init {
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
        _bankNotifications.value = _bankNotifications.value.filterNot { it.id == id }
    }

    fun ignoreNotification(id: String) {
        _bankNotifications.value = _bankNotifications.value.filterNot { it.id == id }
    }

    fun markExpensePaid(id: String) {
        _houseExpenses.value = _houseExpenses.value.map {
            if (it.id == id) it.copy(isPaid = true) else it
        }
    }

    fun addToFamilyPiggy(id: String, amount: Double = 50.0) {
        _familyPiggyBanks.value = _familyPiggyBanks.value.map {
            if (it.id == id) it.copy(current = (it.current + amount).coerceAtMost(it.target)) else it
        }
    }

    fun addToPersonalPiggy(id: String, amount: Double = 100.0) {
        _personalPiggyBanks.value = _personalPiggyBanks.value.map {
            if (it.id == id) it.copy(current = (it.current + amount).coerceAtMost(it.target)) else it
        }
    }
}
