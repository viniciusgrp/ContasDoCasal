package com.viniciusgrp.lume.ui.screens.subscriptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.domain.format.BrMoney
import com.viniciusgrp.lume.domain.subscription.SubscriptionRecord
import com.viniciusgrp.lume.domain.subscription.SubscriptionScope
import com.viniciusgrp.lume.domain.subscription.SubscriptionStatus
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.viewmodel.SubscriptionRadarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionRadarScreen(
    onNavigateBack: () -> Unit,
    viewModel: SubscriptionRadarViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()
    var editing by remember { mutableStateOf<SubscriptionRecord?>(null) }
    var creating by remember { mutableStateOf(false) }
    val data = state

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Radar de assinaturas") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }) {
                Icon(Icons.Default.Add, contentDescription = "Nova assinatura")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (data != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Total em assinaturas", style = MaterialTheme.typography.titleMedium)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Por mês")
                                MoneyText(data.radar.monthlyTotal.toDouble(), hideValues, MaterialTheme.typography.titleMedium)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Por ano")
                                MoneyText(data.radar.annualTotal.toDouble(), hideValues, MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                if (data.radar.upcoming.isNotEmpty()) {
                    item { Text("Próximos 7 dias", style = MaterialTheme.typography.titleMedium) }
                    items(data.radar.upcoming) { charge ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(charge.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (charge.daysUntil == 0) "Cobra hoje" else "Em ${charge.daysUntil} dias",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                MoneyText(charge.amount.toDouble(), hideValues, MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
                if (data.radar.adjustments.isNotEmpty()) {
                    item { Text("Reajustes", style = MaterialTheme.typography.titleMedium) }
                    items(data.radar.adjustments) { adjustment ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (hideValues) "${adjustment.name} teve reajuste" else adjustment.message,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (hideValues) {
                                    MoneyText(adjustment.current.toDouble(), true, MaterialTheme.typography.titleSmall)
                                }
                                Button(onClick = { viewModel.applyAdjustment(adjustment.subscriptionId, adjustment.current) }) {
                                    Text("Atualizar valor")
                                }
                            }
                        }
                    }
                }
                if (data.radar.suggestions.isNotEmpty()) {
                    item { Text("Parece assinatura", style = MaterialTheme.typography.titleMedium) }
                    items(data.radar.suggestions) { suggestion ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(suggestion.merchant, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Cobrança parecida em ${suggestion.months.size} meses, todo dia ${suggestion.billingDay}.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                MoneyText(suggestion.typicalAmount.toDouble(), hideValues, MaterialTheme.typography.titleSmall)
                                Button(onClick = { viewModel.accept(suggestion) }) {
                                    Text("Cadastrar")
                                }
                            }
                        }
                    }
                }
                item { Text("Suas assinaturas", style = MaterialTheme.typography.titleMedium) }
                if (data.subscriptions.isEmpty()) {
                    item {
                        Text(
                            "Nenhuma assinatura cadastrada.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(data.subscriptions, key = { it.id }) { subscription ->
                    SubscriptionCard(
                        subscription = subscription,
                        hideValues = hideValues,
                        onEdit = { editing = subscription },
                        onToggle = {
                            val next = if (subscription.status == SubscriptionStatus.ACTIVE) {
                                SubscriptionStatus.PAUSED
                            } else {
                                SubscriptionStatus.ACTIVE
                            }
                            viewModel.setStatus(subscription.id, next)
                        }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(88.dp)) }
        }
    }

    if (creating || editing != null) {
        SubscriptionDialog(
            current = editing,
            onDismiss = {
                creating = false
                editing = null
            },
            onSave = { name, merchant, day, amount, category, subcategory, scope ->
                val draft = viewModel.draftFrom(
                    editing?.id, name, merchant, day, amount, category, subcategory, scope
                )
                if (draft != null) viewModel.save(draft)
                creating = false
                editing = null
            }
        )
    }
}

@Composable
private fun SubscriptionCard(
    subscription: SubscriptionRecord,
    hideValues: Boolean,
    onEdit: () -> Unit,
    onToggle: () -> Unit
) {
    val paused = subscription.status == SubscriptionStatus.PAUSED
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(subscription.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${subscription.categoryName} › ${subscription.subcategoryName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MoneyText(subscription.currentAmount.toDouble(), hideValues, MaterialTheme.typography.titleMedium)
            }
            Text(
                text = buildString {
                    append(if (subscription.scope == SubscriptionScope.FAMILY) "Família" else "Pessoal")
                    append(" · dia ")
                    append(subscription.billingDay)
                    append(if (paused) " · pausada" else " · ativa")
                },
                style = MaterialTheme.typography.bodySmall
            )
            if (subscription.previousAmount != null) {
                Text(
                    text = subscription.previousAmount?.let { previous ->
                        if (hideValues) "Valor anterior oculto" else "Antes: ${BrMoney.format(previous)}"
                    }.orEmpty(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit) { Text("Editar") }
                OutlinedButton(onClick = onToggle) { Text(if (paused) "Retomar" else "Pausar") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionDialog(
    current: SubscriptionRecord?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, SubscriptionScope) -> Unit
) {
    var name by remember(current) { mutableStateOf(current?.name.orEmpty()) }
    var merchant by remember(current) { mutableStateOf(current?.merchant.orEmpty()) }
    var day by remember(current) { mutableStateOf(current?.billingDay?.toString() ?: "5") }
    var amount by remember(current) { mutableStateOf(current?.currentAmount?.toPlainString().orEmpty()) }
    var category by remember(current) { mutableStateOf(current?.categoryName ?: "Assinaturas") }
    var subcategory by remember(current) { mutableStateOf(current?.subcategoryName ?: "Streaming") }
    var scope by remember(current) { mutableStateOf(current?.scope ?: SubscriptionScope.PERSONAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (current == null) "Nova assinatura" else "Editar assinatura") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true)
                OutlinedTextField(merchant, { merchant = it }, label = { Text("Comerciante") }, singleLine = true)
                OutlinedTextField(
                    day,
                    { day = it.filter(Char::isDigit).take(2) },
                    label = { Text("Dia da cobrança") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    amount,
                    { amount = it },
                    label = { Text("Valor atual") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(category, { category = it }, label = { Text("Categoria") }, singleLine = true)
                OutlinedTextField(subcategory, { subcategory = it }, label = { Text("Subcategoria") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = scope == SubscriptionScope.PERSONAL,
                        onClick = { scope = SubscriptionScope.PERSONAL },
                        label = { Text("Pessoal") }
                    )
                    FilterChip(
                        selected = scope == SubscriptionScope.FAMILY,
                        onClick = { scope = SubscriptionScope.FAMILY },
                        label = { Text("Família") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, merchant, day, amount, category, subcategory, scope) }) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
