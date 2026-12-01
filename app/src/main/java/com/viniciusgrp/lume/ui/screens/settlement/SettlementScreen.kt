package com.viniciusgrp.lume.ui.screens.settlement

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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.data.preferences.AppPreferencesStore
import com.viniciusgrp.lume.domain.pix.PixBrCodeGenerator
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.viewmodel.SettlementViewModel
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Tela de Acerto do Casal
 * Com seletor 50/50 vs Proporcional e detalhamento de despesas
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettlementScreen(
    onNavigateBack: () -> Unit,
    onConfigurePix: () -> Unit = {},
    viewModel: SettlementViewModel = hiltViewModel()
) {
    val splitMode by viewModel.splitMode.collectAsState()
    val member1Data by viewModel.member1Data.collectAsState()
    val member2Data by viewModel.member2Data.collectAsState()
    val settlementResult by viewModel.settlementResult.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()
    val showConfirmation by viewModel.showConfirmation.collectAsState()
    val ownPixKey by AppPreferencesStore.ownPixKey.collectAsState()
    val ownPixName by AppPreferencesStore.ownPixName.collectAsState()
    val ownPixCity by AppPreferencesStore.ownPixCity.collectAsState()
    val partnerPixKey by AppPreferencesStore.partnerPixKey.collectAsState()
    val partnerPixName by AppPreferencesStore.partnerPixName.collectAsState()
    val partnerPixCity by AppPreferencesStore.partnerPixCity.collectAsState()
    val clipboard = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showQr by remember { mutableStateOf(false) }
    val pix = remember(
        settlementResult, ownPixKey, ownPixName, ownPixCity, partnerPixKey, partnerPixName, partnerPixCity
    ) {
        buildPixPayload(
            result = settlementResult,
            ownKey = ownPixKey,
            ownName = ownPixName,
            ownCity = ownPixCity,
            partnerKey = partnerPixKey,
            partnerName = partnerPixName,
            partnerCity = partnerPixCity
        )
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Acerto do Casal") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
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
            
            // Seletor de modo de divisão
            item {
                SplitModeSelector(
                    currentMode = splitMode,
                    onModeChange = { viewModel.switchSplitMode(it) }
                )
            }
            
            // Card de resultado do acerto
            item {
                settlementResult?.let { result ->
                    SettlementResultCard(
                        result = result,
                        hideValues = hideValues
                    )
                }
            }

            if (settlementResult?.hasSettlement == true) {
                item {
                    val code = pix
                    if (code != null) {
                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(code))
                                scope.launch { snackbarHostState.showSnackbar("Pix copiado") }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copiar Pix (${formatBrl(settlementResult?.amount ?: 0.0)})")
                        }
                    }
                }
                item {
                    if (pix != null) {
                        OutlinedButton(
                            onClick = { showQr = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ver QR Code")
                        }
                    } else {
                        Button(
                            onClick = onConfigurePix,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val who = settlementResult?.receiverName ?: "o parceiro"
                            Text("Cadastrar Pix de $who")
                        }
                    }
                }
            }
            
            // Detalhamento de cada membro
            item {
                MemberDetailsCard(
                    memberName = member1Data.name,
                    totalPaid = member1Data.totalPaid,
                    shouldPay = member1Data.shouldPay,
                    income = member1Data.income,
                    hideValues = hideValues
                )
            }
            
            item {
                MemberDetailsCard(
                    memberName = member2Data.name,
                    totalPaid = member2Data.totalPaid,
                    shouldPay = member2Data.shouldPay,
                    income = member2Data.income,
                    hideValues = hideValues
                )
            }
            
            // Lista de transações
            item {
                Text(
                    text = "Despesas do mês",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            items(transactions) { transaction ->
                TransactionItem(
                    transaction = transaction,
                    hideValues = hideValues
                )
            }
            
            // Botão de registrar quitação
            if (settlementResult?.hasSettlement == true) {
                item {
                    Button(
                        onClick = { viewModel.showConfirmationDialog() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Registrar quitação")
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
    
    // Dialog de confirmação
    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.hideConfirmationDialog() },
            title = { Text("Confirmar quitação") },
            text = {
                Column {
                    Text("Deseja registrar que o acerto foi quitado?")
                    Spacer(modifier = Modifier.height(8.dp))
                    settlementResult?.let { result ->
                        Text(
                            "${result.payerName} transferiu R$ ${String.format("%.2f", result.amount)} para ${result.receiverName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.registerSettlement() }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideConfirmationDialog() }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val qrPayload = pix
    if (showQr && qrPayload != null) {
        AlertDialog(
            onDismissRequest = { showQr = false },
            title = { Text("QR Code Pix") },
            text = { PixQrImage(payload = qrPayload) },
            confirmButton = {
                TextButton(onClick = { showQr = false }) { Text("Fechar") }
            }
        )
    }
}

private fun buildPixPayload(
    result: SettlementResult?,
    ownKey: String,
    ownName: String,
    ownCity: String,
    partnerKey: String,
    partnerName: String,
    partnerCity: String
): String? {
    if (result == null || !result.hasSettlement) return null
    val forSelf = result.receiverName == "Você"
    val key = if (forSelf) ownKey else partnerKey
    if (key.isBlank()) return null
    return PixBrCodeGenerator.generate(
        PixBrCodeGenerator.Request(
            pixKey = key,
            merchantName = (if (forSelf) ownName else partnerName).ifBlank { result.receiverName },
            merchantCity = (if (forSelf) ownCity else partnerCity).ifBlank { "BRASIL" },
            amount = BigDecimal.valueOf(result.amount),
            description = "Acerto Lume"
        )
    )
}

private fun formatBrl(amount: Double): String {
    val symbols = DecimalFormatSymbols(Locale("pt", "BR"))
    val format = DecimalFormat("#,##0.00", symbols)
    return "R$ ${format.format(amount)}"
}

@Composable
fun SplitModeSelector(
    currentMode: SplitType,
    onModeChange: (SplitType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SplitModeButton(
                text = "50/50",
                isSelected = currentMode == SplitType.EQUAL,
                onClick = { onModeChange(SplitType.EQUAL) },
                modifier = Modifier.weight(1f)
            )
            SplitModeButton(
                text = "Proporcional",
                isSelected = currentMode == SplitType.PROPORTIONAL,
                onClick = { onModeChange(SplitType.PROPORTIONAL) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SplitModeButton(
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
fun SettlementResultCard(
    result: SettlementResult,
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (result.hasSettlement) {
                Icon(
                    Icons.Default.SwapHoriz,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "${result.payerName} transfere",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                MoneyText(
                    amount = result.amount.toDouble(),
                    hideValue = hideValues,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "para ${result.receiverName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Acerto em dia",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Nenhuma transferência pendente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun MemberDetailsCard(
    memberName: String,
    totalPaid: Double,
    shouldPay: Double,
    income: Double?,
    hideValues: Boolean
) {
    val balance = totalPaid - shouldPay
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = memberName,
                style = MaterialTheme.typography.titleMedium
            )
            
            if (income != null) {
                Text(
                    text = "Renda: ${if (hideValues) "R$ •••,••" else String.format("R$ %.2f", income)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Pagou",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    MoneyText(
                        amount = totalPaid,
                        hideValue = hideValues,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Deveria pagar",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    MoneyText(
                        amount = shouldPay,
                        hideValue = hideValues,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Divider()
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saldo",
                    style = MaterialTheme.typography.labelMedium
                )
                MoneyText(
                    amount = balance,
                    hideValue = hideValues,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (balance > 0) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: SettlementTransaction,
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
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${transaction.category} • ${transaction.paidBy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            MoneyText(
                amount = transaction.amount,
                hideValue = hideValues,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

// Data classes
data class SettlementResult(
    val payerName: String,
    val receiverName: String,
    val amount: Double,
    val hasSettlement: Boolean
)

data class MemberData(
    val name: String,
    val totalPaid: Double,
    val shouldPay: Double,
    val income: Double?
)

data class SettlementTransaction(
    val id: String,
    val description: String,
    val amount: Double,
    val category: String,
    val paidBy: String
)
