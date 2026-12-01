package com.viniciusgrp.lume.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.viniciusgrp.lume.ui.components.LumeBottomNavBar
import com.viniciusgrp.lume.ui.screens.auth.LoginScreen
import com.viniciusgrp.lume.ui.screens.family.FamilyScreen
import com.viniciusgrp.lume.ui.screens.home.*
import com.viniciusgrp.lume.ui.screens.settlement.SettlementScreen
import com.viniciusgrp.lume.ui.screens.settings.CustomizationScreen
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
    LaunchedEffect(inviteCode) {
        if (inviteCode != null && isAuthenticated) {
            navController.navigate(Screen.Family.route)
        }
    }
    
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    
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
                    val homeViewModel: HomeViewModel = hiltViewModel()
                    val currentMode by homeViewModel.currentMode.collectAsState()
                    val familyModeEnabled by homeViewModel.familyModeEnabled.collectAsState()
                    
                    HomeScreen(
                        currentMode = currentMode,
                        familyModeEnabled = familyModeEnabled,
                        onModeChange = { homeViewModel.switchMode(it) },
                        onNavigateToSettlement = {
                            navController.navigate(Screen.Settlement.route)
                        },
                        onNavigateToAccounts = {
                            // TODO: Navigate to accounts
                        },
                        onNavigateToPiggyBanks = {
                            // TODO: Navigate to piggy banks
                        },
                        onNavigateToTransactions = {
                            // TODO: Navigate to transactions
                        }
                    )
                }
                
                // Acerto do Casal
                composable(Screen.Settlement.route) {
                    SettlementScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                
                // Família & Convite
                composable(Screen.Family.route) {
                    FamilyScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                
                // Personalização
                composable(Screen.Customization.route) {
                    CustomizationScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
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
 * Tela Home unificada que alterna entre Pessoal e Família
 */
@Composable
fun HomeScreen(
    currentMode: HomeMode,
    familyModeEnabled: Boolean,
    onModeChange: (HomeMode) -> Unit,
    onNavigateToSettlement: () -> Unit,
    onNavigateToAccounts: () -> Unit,
    onNavigateToPiggyBanks: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    Column {
        // Switcher Família/Pessoal (apenas se Modo Família estiver ativo)
        if (familyModeEnabled) {
            ModeToggle(
                currentMode = currentMode,
                onModeChange = onModeChange
            )
        }
        
        // Conteúdo específico do modo
        when (currentMode) {
            HomeMode.FAMILY -> HomeFamilyContent(
                monthSummary = MonthSummary(), // Mock data
                settlementSummary = null,
                bankNotifications = emptyList(),
                houseExpenses = emptyList(),
                piggyBanks = emptyList(),
                hideValues = false,
                onNavigateToSettlement = onNavigateToSettlement,
                onApproveNotification = {},
                onDivideNotification = {},
                onIgnoreNotification = {},
                onMarkExpenseAsPaid = {},
                onAddToPiggyBank = {}
            )
            HomeMode.PERSONAL -> HomePersonalContent(
                summary = PersonalSummary(5000.0, 2500.0, 800.0, 1700.0),
                creditCards = emptyList(),
                piggyBanks = emptyList(),
                recentTransactions = emptyList(),
                hideValues = false,
                visibleModules = listOf("cards", "piggy_banks"),
                onNavigateToAccounts = onNavigateToAccounts,
                onNavigateToPiggyBanks = onNavigateToPiggyBanks,
                onNavigateToTransactions = onNavigateToTransactions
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
}
