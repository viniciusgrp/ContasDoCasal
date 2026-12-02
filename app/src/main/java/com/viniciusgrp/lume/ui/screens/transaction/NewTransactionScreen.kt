package com.viniciusgrp.lume.ui.screens.transaction

import androidx.compose.animation.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.data.local.entity.SplitType
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.viewmodel.TransactionViewModel
import kotlin.math.roundToInt

/**
 * Tela de Novo Gasto/Receita
 * Modal Bottom Sheet com divisão familiar opcional
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTransactionScreen(
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val amount by viewModel.amount.collectAsState()
    val description by viewModel.description.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedSubcategory by viewModel.selectedSubcategory.collectAsState()
    val selectedAccount by viewModel.selectedAccount.collectAsState()
    val divideWithFamily by viewModel.divideWithFamily.collectAsState()
    val splitType by viewModel.splitType.collectAsState()
    val splitPreview by viewModel.splitPreview.collectAsState()
    val familyModeEnabled by viewModel.familyModeEnabled.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val creditCard by viewModel.creditCardPayment.collectAsState()
    val installmentCount by viewModel.installmentCount.collectAsState()
    val installmentAmount by viewModel.installmentAmount.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxHeight(0.9f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Novo gasto",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Input de Valor (grande, destaque)
            OutlinedTextField(
                value = amount,
                onValueChange = { viewModel.setAmount(it) },
                label = { Text("Valor") },
                leadingIcon = { Text("R$", style = MaterialTheme.typography.titleLarge) },
                textStyle = MaterialTheme.typography.displaySmall.copy(
                    fontFeatureSettings = "tnum"
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Descrição
            OutlinedTextField(
                value = description,
                onValueChange = { viewModel.setDescription(it) },
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Seletor de Categoria e Subcategoria
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Categoria
                OutlinedButton(
                    onClick = { /* TODO: Open category picker */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(selectedCategory ?: "Categoria")
                }
                
                // Subcategoria
                if (selectedCategory != null) {
                    OutlinedButton(
                        onClick = { /* TODO: Open subcategory picker */ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(selectedSubcategory ?: "Subcategoria")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Seletor de Conta/Cartão
            OutlinedButton(
                onClick = { /* TODO: Open account picker */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(selectedAccount ?: "Selecionar conta/cartão")
            }

            if (accounts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accounts.forEach { account ->
                        FilterChip(
                            selected = selectedAccount == account.name,
                            onClick = { viewModel.selectAccount(account) },
                            label = { Text(if (account.credit) "${account.name} · crédito" else account.name) }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pagar no cartão de crédito")
                    Switch(checked = creditCard, onCheckedChange = viewModel::setCreditCardPayment)
                }
            }

            if (creditCard) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Parcelamento", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (installmentCount <= 1) "À vista" else "${installmentCount}x",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = installmentCount.toFloat(),
                    onValueChange = { viewModel.setInstallmentCount(it.roundToInt()) },
                    valueRange = 1f..24f,
                    steps = 22
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 3, 6, 10, 12, 18, 24).forEach { option ->
                        FilterChip(
                            selected = installmentCount == option,
                            onClick = { viewModel.setInstallmentCount(option) },
                            label = { Text(if (option == 1) "À vista" else "${option}x") }
                        )
                    }
                }
                val parcel = installmentAmount
                if (parcel != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Primeira parcela", style = MaterialTheme.typography.labelLarge)
                    MoneyText(
                        amount = parcel.toDouble(),
                        hideValue = hideValues,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "As próximas parcelas entram na projeção do cartão.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Divisão Familiar (apenas se Modo Família estiver ativo)
            if (familyModeEnabled) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Divider()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dividir com a família",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Switch(
                        checked = divideWithFamily,
                        onCheckedChange = { viewModel.setDivideWithFamily(it) }
                    )
                }
                
                AnimatedVisibility(
                    visible = divideWithFamily,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Opções de divisão
                        Text(
                            text = "Como dividir",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = splitType == SplitType.EQUAL,
                                onClick = { viewModel.setSplitType(SplitType.EQUAL) },
                                label = { Text("50/50") }
                            )
                            FilterChip(
                                selected = splitType == SplitType.PROPORTIONAL,
                                onClick = { viewModel.setSplitType(SplitType.PROPORTIONAL) },
                                label = { Text("Proporcional") }
                            )
                            FilterChip(
                                selected = splitType == SplitType.FULL,
                                onClick = { viewModel.setSplitType(SplitType.FULL) },
                                label = { Text("100% de um") }
                            )
                        }
                        
                        // Prévia da divisão
                        val preview = splitPreview
                        if (preview != null && amount.isNotBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            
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
                                    Text(
                                        text = "Divisão",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = preview.member1Name,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            MoneyText(
                                                amount = preview.member1Amount,
                                                hideValue = false,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                        
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = preview.member2Name,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            MoneyText(
                                                amount = preview.member2Amount,
                                                hideValue = false,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Botão Salvar
            Button(
                onClick = {
                    viewModel.saveTransaction()
                    onSaved()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && amount.isNotBlank() && selectedAccount != null
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Adicionar R$ $amount")
                }
            }
        }
    }
}

data class SplitPreview(
    val member1Name: String,
    val member1Amount: Double,
    val member2Name: String,
    val member2Amount: Double
)
