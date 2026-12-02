package com.viniciusgrp.lume.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.components.StatusBadge
import com.viniciusgrp.lume.ui.viewmodel.MonthSummary
import java.text.NumberFormat
import java.util.Locale

/**
 * Tela Home - Modo Família
 * Com Acerto do mês, Notificações bancárias, Contas da casa, Cofrinhos
 */
@Composable
fun HomeFamilyContent(
    monthSummary: MonthSummary,
    settlementSummary: SettlementSummary?,
    bankNotifications: List<BankNotification>,
    houseExpenses: List<HouseExpense>,
    piggyBanks: List<PiggyBank>,
    hideValues: Boolean,
    onNavigateToSettlement: () -> Unit,
    onApproveNotification: (String) -> Unit,
    onDivideNotification: (String) -> Unit,
    onIgnoreNotification: (String) -> Unit,
    onMarkExpenseAsPaid: (String) -> Unit,
    onAddToPiggyBank: (String) -> Unit,
    onOpenMonthlySummary: () -> Unit = {},
    onOpenSubscriptions: () -> Unit = {},
    showMonthlySummary: Boolean = true,
    showSubscriptions: Boolean = true,
    subscriptionMonthly: Double = 0.0,
    subscriptionAnnual: Double = 0.0,
    subscriptionAlerts: Int = 0,
    subscriptionUpcoming: Int = 0,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        if (showMonthlySummary) {
            item {
                ShortcutCard(title = "Resumo mensal", subtitle = "Compare com o mês anterior", onClick = onOpenMonthlySummary)
            }
        }
        if (showSubscriptions) {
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
        
        // Card de Acerto do Mês
        item {
            settlementSummary?.let {
                SettlementCard(
                    summary = it,
                    hideValues = hideValues,
                    onClick = onNavigateToSettlement
                )
            }
        }
        
        // Notificações Bancárias Capturadas
        if (bankNotifications.isNotEmpty()) {
            items(bankNotifications) { notification ->
                BankNotificationCard(
                    notification = notification,
                    hideValues = hideValues,
                    onApprove = { onApproveNotification(notification.id) },
                    onDivide = { onDivideNotification(notification.id) },
                    onIgnore = { onIgnoreNotification(notification.id) }
                )
            }
        }
        
        // Contas da Casa
        item {
            Text(
                text = "Contas da casa",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        
        items(houseExpenses) { expense ->
            HouseExpenseCard(
                expense = expense,
                hideValues = hideValues,
                onMarkAsPaid = { onMarkExpenseAsPaid(expense.id) }
            )
        }
        
        // Cofrinho do Casal
        item {
            Text(
                text = "Cofrinho do casal",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        
        items(piggyBanks) { piggyBank ->
            PiggyBankCard(
                piggyBank = piggyBank,
                hideValues = hideValues,
                onAddAmount = { onAddToPiggyBank(piggyBank.id) }
            )
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun SettlementCard(
    summary: SettlementSummary,
    hideValues: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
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
                    text = "Acerto do mês",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = summary.member1Name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    MoneyText(
                        amount = summary.member1Paid,
                        hideValue = hideValues,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = summary.member2Name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                    MoneyText(
                        amount = summary.member2Paid,
                        hideValue = hideValues,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (summary.amountToTransfer > 0) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${summary.payerName} transfere ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        MoneyText(
                            amount = summary.amountToTransfer,
                            hideValue = hideValues,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = " para ${summary.receiverName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            } else {
                Text(
                    text = "✓ Acerto em dia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun BankNotificationCard(
    notification: BankNotification,
    hideValues: Boolean,
    onApprove: () -> Unit,
    onDivide: () -> Unit,
    onIgnore: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = notification.bankName,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                StatusBadge(
                    text = "Nova",
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = notification.description,
                style = MaterialTheme.typography.bodyMedium
            )
            if (!notification.installmentLabel.isNullOrBlank()) {
                Text(
                    text = notification.installmentLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            MoneyText(
                amount = notification.amount,
                hideValue = hideValues,
                style = MaterialTheme.typography.titleLarge
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onIgnore,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ignorar")
                }
                OutlinedButton(
                    onClick = onDivide,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Dividir")
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Aprovar")
                }
            }
        }
    }
}

@Composable
fun HouseExpenseCard(
    expense: HouseExpense,
    hideValues: Boolean,
    onMarkAsPaid: () -> Unit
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
                    text = expense.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Vence dia ${expense.dueDay}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                MoneyText(
                    amount = expense.amount,
                    hideValue = hideValues,
                    style = MaterialTheme.typography.titleMedium
                )
                if (!expense.isPaid) {
                    TextButton(onClick = onMarkAsPaid) {
                        Text("Marcar paga")
                    }
                } else {
                    StatusBadge(
                        text = "✓ Paga",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun PiggyBankCard(
    piggyBank: PiggyBank,
    hideValues: Boolean,
    onAddAmount: () -> Unit
) {
    val progress = (piggyBank.current / piggyBank.target).coerceIn(0.0, 1.0).toFloat()
    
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = piggyBank.icon,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = piggyBank.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    MoneyText(
                        amount = piggyBank.current,
                        hideValue = hideValues,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    MoneyText(
                        amount = piggyBank.target,
                        hideValue = hideValues,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                OutlinedButton(onClick = onAddAmount) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Aportar")
                }
            }
        }
    }
}

@Composable
fun ShortcutCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SubscriptionHomeCard(
    monthly: Double,
    annual: Double,
    alerts: Int,
    upcoming: Int,
    hideValues: Boolean,
    onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Radar de assinaturas", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Por mês")
                MoneyText(monthly, hideValues, MaterialTheme.typography.titleMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Por ano")
                MoneyText(annual, hideValues, MaterialTheme.typography.titleSmall)
            }
            if (upcoming > 0) {
                Text(
                    if (upcoming == 1) "1 cobrança nos próximos 7 dias" else "$upcoming cobranças nos próximos 7 dias",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (alerts > 0) {
                Text(
                    if (alerts == 1) "1 reajuste para revisar" else "$alerts reajustes para revisar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// Data classes
data class SettlementSummary(
    val member1Name: String,
    val member1Paid: Double,
    val member2Name: String,
    val member2Paid: Double,
    val payerName: String,
    val receiverName: String,
    val amountToTransfer: Double
)

data class BankNotification(
    val id: String,
    val bankName: String,
    val description: String,
    val amount: Double,
    val installmentLabel: String? = null
)

data class HouseExpense(
    val id: String,
    val name: String,
    val amount: Double,
    val dueDay: Int,
    val isPaid: Boolean
)

data class PiggyBank(
    val id: String,
    val name: String,
    val icon: String,
    val current: Double,
    val target: Double
)
