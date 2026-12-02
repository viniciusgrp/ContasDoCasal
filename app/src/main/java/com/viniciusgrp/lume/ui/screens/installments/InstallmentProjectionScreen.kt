package com.viniciusgrp.lume.ui.screens.installments

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.domain.format.BrMonth
import com.viniciusgrp.lume.domain.installment.MonthProjection
import com.viniciusgrp.lume.domain.installment.PurchaseProjection
import com.viniciusgrp.lume.domain.installment.centsToDecimal
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.viewmodel.InstallmentProjectionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstallmentProjectionScreen(
    initialCardId: String?,
    onNavigateBack: () -> Unit,
    viewModel: InstallmentProjectionViewModel = hiltViewModel()
) {
    val months by viewModel.months.collectAsState()
    val cardId by viewModel.cardId.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val projection by viewModel.projection.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()

    LaunchedEffect(initialCardId) {
        viewModel.start(initialCardId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Projeção de parcelamentos") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onNavigateBack) {
                        androidx.compose.material3.Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = months == 6,
                        onClick = { viewModel.setMonths(6) },
                        label = { Text("6 meses") }
                    )
                    FilterChip(
                        selected = months == 12,
                        onClick = { viewModel.setMonths(12) },
                        label = { Text("12 meses") }
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = cardId == null,
                        onClick = { viewModel.setCard(null) },
                        label = { Text("Todos os cartões") }
                    )
                    cards.forEach { (id, name) ->
                        FilterChip(
                            selected = cardId == id,
                            onClick = { viewModel.setCard(id) },
                            label = { Text(name) }
                        )
                    }
                }
            }
            item {
                ProjectionChart(months = projection.months, hideValues = hideValues)
            }
            item {
                Text("Mês a mês", style = MaterialTheme.typography.titleMedium)
            }
            items(projection.months) { month ->
                MonthDetailCard(month = month, hideValues = hideValues)
            }
            item {
                Text("Compras parceladas", style = MaterialTheme.typography.titleMedium)
            }
            if (projection.purchases.isEmpty()) {
                item {
                    Text(
                        text = "Nenhum parcelamento comprometido neste período.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(projection.purchases) { purchase ->
                PurchaseCard(purchase = purchase, hideValues = hideValues)
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ProjectionChart(months: List<MonthProjection>, hideValues: Boolean) {
    val max = months.maxOfOrNull { it.totalCents }?.coerceAtLeast(1L) ?: 1L
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Total comprometido", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                months.forEach { month ->
                    val fraction = month.totalCents.toFloat() / max.toFloat()
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height((100f * fraction).dp.coerceAtLeast(if (month.totalCents > 0) 4.dp else 0.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(BrMonth.tick(month.month), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (hideValues) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Valores ocultos", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun MonthDetailCard(month: MonthProjection, hideValues: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(BrMonth.full(month.month).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleSmall)
                MoneyText(
                    amount = month.totalCents.centsToDecimal().toDouble(),
                    hideValue = hideValues,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            month.byCard.forEach { card ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(card.cardName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    MoneyText(
                        amount = card.totalCents.centsToDecimal().toDouble(),
                        hideValue = hideValues,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchaseCard(purchase: PurchaseProjection, hideValues: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(purchase.description, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${purchase.cardName} · ${purchase.label}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Comprometido", style = MaterialTheme.typography.bodySmall)
                MoneyText(purchase.committedCents.centsToDecimal().toDouble(), hideValues, MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Já passou", style = MaterialTheme.typography.bodySmall)
                MoneyText(purchase.paidCents.centsToDecimal().toDouble(), hideValues, MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ainda vem", style = MaterialTheme.typography.bodySmall)
                MoneyText(purchase.remainingCents.centsToDecimal().toDouble(), hideValues, MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
