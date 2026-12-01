package com.viniciusgrp.lume.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.viniciusgrp.lume.ui.screens.auth.LoginScreen
import com.viniciusgrp.lume.ui.screens.home.HomeScreen
import com.viniciusgrp.lume.ui.viewmodel.AuthViewModel

/**
 * Navegação principal do Lume
 */
@Composable
fun LumeNavHost(
    navController: NavHostController = rememberNavController(),
    inviteCode: String? = null,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    
    val startDestination = if (isAuthenticated) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }
    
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
        
        // Home
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToTransactions = {
                    // TODO: Implementar navegação
                },
                onNavigateToSettings = {
                    // TODO: Implementar navegação
                }
            )
        }
        
        // Outras telas serão adicionadas aqui
    }
}

/**
 * Sealed class para definir as rotas de navegação
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object NewTransaction : Screen("new_transaction")
    object TransactionList : Screen("transactions")
    object Accounts : Screen("accounts")
    object Family : Screen("family")
    object FamilyInvite : Screen("family_invite/{code}") {
        fun createRoute(code: String) = "family_invite/$code"
    }
    object Settings : Screen("settings")
    object Customization : Screen("customization")
}
