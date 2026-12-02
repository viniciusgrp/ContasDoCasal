package com.viniciusgrp.lume.ui.screens.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.viniciusgrp.lume.ui.components.CreditCardCard
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.components.ProgressCard
import com.viniciusgrp.lume.ui.components.StatusBadge

/**
 * Tela Home - Modo Pessoal
 * Resumo consolidado, cartões, cofrinhos e últimos lançamentos
 */
@Composable
fun HomePersonalContent(
    summary: PersonalSummary,
    creditCards: List<CreditCardData>,
    piggyBanks: List<PersonalPiggyBank>,
    recentTransactions: List<RecentTransaction>,
    hideValues: Boolean,
    visibleModules: List<String>,
    onNavigateToAccounts: () -> Unit,
    onOpenCard: (String) -> Unit = { onNavigateToAccounts() },
    onOpenProjection: () -> Unit = {},
    onOpenSubscriptions: () -> Unit = {},
    onOpenMonthlySummary: () -> Unit = {},
    subscriptionMonthly: Double = 0.0,
    subscriptionAnnual: Double = 0.0,
    subscriptionAlerts: Int = 0,
    subscriptionUpcoming: Int = 0,
    onAddToPiggyBank: (String) -> Unit,
    onNavigateToTransactions: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        
        // Resumo Consolidado
        item {
            ConsolidatedSummaryCard(
                summary = summary,
                hideValues = hideValues
            )
        }
        
        // Carrossel de Cartões
        if (visibleModules.contains("cards") && creditCards.isNotEmpty()) {
            item {
                Text(
                    text = "Seus cartões",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    creditCards.forEach { card ->
                        CreditCardCard(
                            name = card.name,
                            lastDigits = card.lastDigits,
                            currentBalance = card.currentBalance,
                            limit = card.limit,
                            closingDay = card.closingDay,
                            hideValue = hideValues,
                            onClick = { onOpenCard(card.id) },
                            modifier = Modifier.width(280.dp)
                        )
                    }
                }
            }
            if (visibleModules.contains("installment_projection")) {
                item {
                    TextButton(onClick = onOpenProjection) {
                        Text("Ver projeção de parcelamentos")
                    }
                }
            }
        }

        if (visibleModules.contains("monthly_summary")) {
            item {
                ShortcutCard(
                    title = "Resumo mensal",
                    subtitle = "Pessoal, família e o mês anterior",
                    onClick = onOpenMonthlySummary
                )
            }
        }

        if (visibleModules.contains("subscription_radar")) {
            item {
                SubscriptionHomeCard(
                    monthly = subscriptionMonthly,
                    annual = subscriptionAnnual,
                    alerts = subscriptionAlerts,
                    upcoming = subscriptionUpcoming,
                    hideValues = hideValues,
                    onClick = onOpenSubscriptions
                )
            }
        }
        
        // Cofrinhos Pessoais
        if (visibleModules.contains("piggy_banks") && piggyBanks.isNotEmpty()) {
            item {
                Text(
                    text = "Cofrinhos e poupanças",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            items(piggyBanks) { piggyBank ->
                ProgressCard(
                    title = piggyBank.name,
                    current = piggyBank.current,
                    target = piggyBank.target,
                    icon = Icons.Default.Savings,
                    color = MaterialTheme.colorScheme.primary,
                    hideValue = hideValues,
                    onClick = { onAddToPiggyBank(piggyBank.id) }
                )
            }
        }
        
        // Últimos Lançamentos
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Últimos lançamentos",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onNavigateToTransactions) {
                    Text("Ver todos")
                }
            }
        }
        
        items(recentTransactions) { transaction ->
            RecentTransactionCard(
                transaction = transaction,
                hideValues = hideValues
            )
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun ConsolidatedSummaryCard(
    summary: PersonalSummary,
    hideValues: Boolean
) {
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
                text = "Resumo geral",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Saldo em Contas
            SummaryRow(
                label = "Saldo em contas",
                amount = summary.accountsBalance,
                icon = Icons.Default.AccountBalance,
                hideValue = hideValues
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Fatura dos Cartões
            SummaryRow(
                label = "Fatura atual",
                amount = summary.currentInvoice,
                icon = Icons.Default.CreditCard,
                hideValue = hideValues,
                isNegative = true
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Sua parte das contas da casa
            if (summary.houseExpensesShare > 0) {
                SummaryRow(
                    label = "Sua parte da casa",
                    amount = summary.houseExpensesShare,
                    icon = Icons.Default.Home,
                    hideValue = hideValues,
                    isNegative = true
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Saldo Líquido
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saldo líquido",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                MoneyText(
                    amount = summary.netBalance,
                    hideValue = hideValues,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun SummaryRow(
    label: String,
    amount: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    hideValue: Boolean,
    isNegative: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
        }
        MoneyText(
            amount = amount,
            hideValue = hideValue,
            style = MaterialTheme.typography.titleMedium,
            color = if (isNegative)
                MaterialTheme.colorScheme.error
            else
                MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun RecentTransactionCard(
    transaction: RecentTransaction,
    hideValues: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.bodyLarge
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${transaction.category} › ${transaction.subcategory}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (transaction.isAutomatic) {
                        StatusBadge(
                            text = "Auto · Notificação",
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
            
            MoneyText(
                amount = transaction.amount,
                hideValue = hideValues,
                style = MaterialTheme.typography.titleMedium,
                color = if (transaction.type == "expense") 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.primary
            )
        }
    }
}

// Data classes
data class PersonalSummary(
    val accountsBalance: Double,
    val currentInvoice: Double,
    val houseExpensesShare: Double,
    val netBalance: Double
)

data class CreditCardData(
    val id: String,
    val name: String,
    val lastDigits: String,
    val currentBalance: Double,
    val limit: Double,
    val closingDay: Int
)

data class PersonalPiggyBank(
    val id: String,
    val name: String,
    val current: Double,
    val target: Double
)

data class RecentTransaction(
    val id: String,
    val description: String,
    val amount: Double,
    val category: String,
    val subcategory: String,
    val type: String, // "expense" or "income"
    val isAutomatic: Boolean
)
