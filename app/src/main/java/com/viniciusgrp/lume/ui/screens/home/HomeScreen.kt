package com.viniciusgrp.lume.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.ui.theme.MoneyTextStyle
import com.viniciusgrp.lume.ui.viewmodel.HomeViewModel
import java.text.NumberFormat
import java.util.Locale

/**
 * Tela Home com alternância animada entre modo Pessoal e Família
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToTransactions: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val familyModeEnabled by viewModel.familyModeEnabled.collectAsState()
    val currentMode by viewModel.currentMode.collectAsState()
    val monthSummary by viewModel.monthSummary.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Lume")
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Configurações")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToTransactions,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Novo Lançamento") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }
            
            // Toggle Pessoal / Família (se modo família estiver habilitado)
            if (familyModeEnabled) {
                item {
                    ModeToggle(
                        currentMode = currentMode,
                        onModeChange = { viewModel.switchMode(it) }
                    )
                }
            }
            
            // Card de Resumo
            item {
                AnimatedContent(
                    targetState = currentMode,
                    transitionSpec = {
                        slideInHorizontally(
                            animationSpec = spring(),
                            initialOffsetX = { if (targetState == HomeMode.PERSONAL) -it else it }
                        ) + fadeIn() togetherWith
                                slideOutHorizontally(
                                    animationSpec = spring(),
                                    targetOffsetX = { if (targetState == HomeMode.PERSONAL) it else -it }
                                ) + fadeOut()
                    },
                    label = "mode_transition"
                ) { mode ->
                    SummaryCard(
                        mode = mode,
                        income = monthSummary.income,
                        expenses = monthSummary.expenses,
                        balance = monthSummary.balance
                    )
                }
            }
            
            // Acerto do Casal (apenas no modo Família)
            if (familyModeEnabled && currentMode == HomeMode.FAMILY) {
                item {
                    CoupleSettlementCard()
                }
            }
            
            // Cartões
            item {
                QuickAccessCard(
                    title = "Cartões",
                    icon = Icons.Default.CreditCard,
                    onClick = { /* TODO */ }
                )
            }
            
            // Cofrinhos
            item {
                QuickAccessCard(
                    title = "Cofrinhos",
                    icon = Icons.Default.Savings,
                    onClick = { /* TODO */ }
                )
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun ModeToggle(
    currentMode: HomeMode,
    onModeChange: (HomeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeButton(
                text = "Pessoal",
                isSelected = currentMode == HomeMode.PERSONAL,
                onClick = { onModeChange(HomeMode.PERSONAL) },
                modifier = Modifier.weight(1f)
            )
            ModeButton(
                text = "Família",
                isSelected = currentMode == HomeMode.FAMILY,
                onClick = { onModeChange(HomeMode.FAMILY) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ModeButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
        label = "background_color"
    )
    
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        label = "content_color"
    )
    
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = if (isSelected) ButtonDefaults.buttonElevation(2.dp) else null
    ) {
        Text(text)
    }
}

@Composable
fun SummaryCard(
    mode: HomeMode,
    income: Double,
    expenses: Double,
    balance: Double
) {
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "Resumo do Mês",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (mode == HomeMode.PERSONAL) "Pessoal" else "Família",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = currencyFormat.format(balance),
                style = MoneyTextStyle,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Receitas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = currencyFormat.format(income),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Despesas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    Text(
                        text = currencyFormat.format(expenses),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
fun CoupleSettlementCard() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Acerto do Casal",
                    style = MaterialTheme.typography.titleMedium
                )
                Icon(
                    Icons.Default.People,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Nenhum acerto pendente",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QuickAccessCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

enum class HomeMode {
    PERSONAL,
    FAMILY
}
