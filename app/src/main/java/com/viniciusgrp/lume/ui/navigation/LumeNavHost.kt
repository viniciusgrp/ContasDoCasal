package com.viniciusgrp.lume.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.ui.components.LumeBottomNavBar
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.viniciusgrp.lume.ui.components.DiscreetModeButton
import com.viniciusgrp.lume.ui.screens.auth.LoginScreen
import com.viniciusgrp.lume.ui.screens.family.FamilyScreen
import com.viniciusgrp.lume.ui.screens.home.HomeFamilyContent
import com.viniciusgrp.lume.ui.screens.home.HomeMode
import com.viniciusgrp.lume.ui.screens.home.HomePersonalContent
import com.viniciusgrp.lume.ui.screens.home.ModeToggle
import com.viniciusgrp.lume.ui.screens.installments.InstallmentProjectionScreen
import com.viniciusgrp.lume.ui.screens.settlement.SettlementScreen
import com.viniciusgrp.lume.ui.screens.settings.CustomizationScreen
import com.viniciusgrp.lume.ui.screens.settings.NotificationCaptureScreen
import com.viniciusgrp.lume.ui.screens.subscriptions.SubscriptionRadarScreen
import com.viniciusgrp.lume.ui.screens.summary.MonthlySummaryScreen
import com.viniciusgrp.lume.ui.screens.transaction.NewTransactionScreen
import com.viniciusgrp.lume.ui.viewmodel.AuthViewModel
import com.viniciusgrp.lume.ui.viewmodel.HomeViewModel

/**
 * Navegação principal do Lume com barra flutuante e todas as 7 telas
 */
@Composable
fun LumeNavHost(
    inviteCode: String? = null,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    
    val startDestination = if (isAuthenticated) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }
    
    // Processar convite se houver
    LaunchedEffect(inviteCode, isAuthenticated) {
        if (!inviteCode.isNullOrBlank() && isAuthenticated) {
            navController.navigate(Screen.Family.route) {
                launchSingleTop = true
            }
        }
    }
    
    val familyModeEnabled by AppPreferencesStore.familyModeEnabled.collectAsState()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    LaunchedEffect(familyModeEnabled, currentRoute) {
        if (!familyModeEnabled && currentRoute == Screen.Settlement.route) {
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.Home.route) { inclusive = true }
            }
        }
    }

    // Mostrar BottomNavBar apenas em telas principais
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Settlement.route,
        Screen.Family.route,
        Screen.Customization.route
    )
    
    var showNewTransaction by remember { mutableStateOf(false) }
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                LumeBottomNavBar(
                    currentRoute = currentRoute ?: Screen.Home.route,
                    familyModeEnabled = familyModeEnabled,
                    onNavigate = { route ->
                        if (route == "new_transaction") {
                            showNewTransaction = true
                        } else {
                            navController.navigate(route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                // Autenticação
                composable(Screen.Login.route) {
                    LoginScreen(
                        onNavigateToHome = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    )
                }
                
                // Home (com alternância Pessoal/Família)
                composable(Screen.Home.route) {
                    LumeHomeScreen(
                        onNavigateToSettlement = {
                            navController.navigate(Screen.Settlement.route)
                        },
                        onOpenCard = { cardId ->
                            navController.navigate(Screen.Installments.destination(cardId))
                        },
                        onOpenSubscriptions = {
                            navController.navigate(Screen.Subscriptions.route)
                        },
                        onOpenMonthlySummary = {
                            navController.navigate(Screen.MonthlySummary.route)
                        }
                    )
                }
                
                // Acerto do Casal
                composable(Screen.Settlement.route) {
                    SettlementScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onConfigurePix = { navController.navigate(Screen.Customization.route) }
                    )
                }
                
                // Família & Convite
                composable(Screen.Family.route) {
                    FamilyScreen(
                        onNavigateBack = { navController.popBackStack() },
                        initialInviteCode = inviteCode
                    )
                }
                
                // Personalização
                composable(Screen.Customization.route) {
                    CustomizationScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onOpenNotifications = { navController.navigate(Screen.Notifications.route) }
                    )
                }

                composable(Screen.Notifications.route) {
                    NotificationCaptureScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.Installments.route,
                    arguments = listOf(
                        navArgument("cardId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { entry ->
                    InstallmentProjectionScreen(
                        initialCardId = entry.arguments?.getString("cardId"),
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Subscriptions.route) {
                    SubscriptionRadarScreen(onNavigateBack = { navController.popBackStack() })
                }

                composable(Screen.MonthlySummary.route) {
                    MonthlySummaryScreen(onNavigateBack = { navController.popBackStack() })
                }
            }
        }
        
        // Modal de Novo Gasto
        if (showNewTransaction) {
            NewTransactionScreen(
                onDismiss = { showNewTransaction = false },
                onSaved = {
                    showNewTransaction = false
                    // Refresh Home data
                }
            )
        }
    }
}

/**
 * Home unificada. O switcher Família | Pessoal só aparece
 * com o Modo Família ligado.
 */
@Composable
fun LumeHomeScreen(
    onNavigateToSettlement: () -> Unit,
    onOpenCard: (String?) -> Unit,
    onOpenSubscriptions: () -> Unit,
    onOpenMonthlySummary: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val currentMode by viewModel.currentMode.collectAsState()
    val familyModeEnabled by viewModel.familyModeEnabled.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()
    val visibleModules by viewModel.visibleModules.collectAsState()
    val monthSummary by viewModel.monthSummary.collectAsState()
    val personalSummary by viewModel.personalSummary.collectAsState()
    val creditCards by viewModel.creditCards.collectAsState()
    val personalPiggyBanks by viewModel.personalPiggyBanks.collectAsState()
    val recentTransactions by viewModel.recentTransactions.collectAsState()
    val settlementSummary by viewModel.settlementSummary.collectAsState()
    val bankNotifications by viewModel.bankNotifications.collectAsState()
    val houseExpenses by viewModel.houseExpenses.collectAsState()
    val familyPiggyBanks by viewModel.familyPiggyBanks.collectAsState()
    val subscriptionMonthly by viewModel.subscriptionMonthly.collectAsState()
    val subscriptionAnnual by viewModel.subscriptionAnnual.collectAsState()
    val subscriptionAlerts by viewModel.subscriptionAlerts.collectAsState()
    val subscriptionUpcoming by viewModel.subscriptionUpcoming.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (familyModeEnabled) {
                ModeToggle(
                    currentMode = currentMode,
                    onModeChange = { viewModel.switchMode(it) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "Pessoal",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
            }
            DiscreetModeButton(
                hidden = hideValues,
                onToggle = { AppPreferencesStore.toggleHideValues() }
            )
        }

        when (if (familyModeEnabled) currentMode else HomeMode.PERSONAL) {
            HomeMode.FAMILY -> HomeFamilyContent(
                monthSummary = monthSummary,
                settlementSummary = if (visibleModules.contains("couple_settlement")) settlementSummary else null,
                bankNotifications = if (visibleModules.contains("notification_capture")) bankNotifications else emptyList(),
                houseExpenses = if (visibleModules.contains("reminders")) houseExpenses else emptyList(),
                piggyBanks = if (visibleModules.contains("piggy_banks")) familyPiggyBanks else emptyList(),
                hideValues = hideValues,
                onNavigateToSettlement = onNavigateToSettlement,
                onApproveNotification = viewModel::approveNotification,
                onDivideNotification = viewModel::divideNotification,
                onIgnoreNotification = viewModel::ignoreNotification,
                onMarkExpenseAsPaid = viewModel::markExpensePaid,
                onAddToPiggyBank = { viewModel.addToFamilyPiggy(it) },
                onOpenMonthlySummary = onOpenMonthlySummary,
                onOpenSubscriptions = onOpenSubscriptions,
                showMonthlySummary = visibleModules.contains("monthly_summary"),
                showSubscriptions = visibleModules.contains("subscription_radar"),
                subscriptionMonthly = subscriptionMonthly,
                subscriptionAnnual = subscriptionAnnual,
                subscriptionAlerts = subscriptionAlerts,
                subscriptionUpcoming = subscriptionUpcoming
            )
            HomeMode.PERSONAL -> HomePersonalContent(
                summary = personalSummary,
                creditCards = creditCards,
                piggyBanks = personalPiggyBanks,
                recentTransactions = recentTransactions,
                hideValues = hideValues,
                visibleModules = visibleModules,
                onNavigateToAccounts = {},
                onOpenCard = onOpenCard,
                onOpenProjection = { onOpenCard(null) },
                onOpenSubscriptions = onOpenSubscriptions,
                onOpenMonthlySummary = onOpenMonthlySummary,
                subscriptionMonthly = subscriptionMonthly,
                subscriptionAnnual = subscriptionAnnual,
                subscriptionAlerts = subscriptionAlerts,
                subscriptionUpcoming = subscriptionUpcoming,
                onAddToPiggyBank = { viewModel.addToPersonalPiggy(it) },
                onNavigateToTransactions = {}
            )
        }
    }
}

/**
 * Sealed class para definir as rotas de navegação
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Settlement : Screen("settlement")
    object Family : Screen("family")
    object Customization : Screen("customization")
    object Notifications : Screen("notifications")
    object Installments : Screen("installments?cardId={cardId}") {
        fun destination(cardId: String?) = if (cardId.isNullOrBlank()) {
            "installments?cardId="
        } else {
            "installments?cardId=$cardId"
        }
    }
    object Subscriptions : Screen("subscriptions")
    object MonthlySummary : Screen("monthly_summary")
}
