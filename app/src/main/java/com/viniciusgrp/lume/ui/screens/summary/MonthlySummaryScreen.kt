package com.viniciusgrp.lume.ui.screens.summary

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.domain.format.BrMoney
import com.viniciusgrp.lume.domain.format.BrMonth
import com.viniciusgrp.lume.domain.summary.CategoryDelta
import com.viniciusgrp.lume.domain.summary.ScopeComparison
import com.viniciusgrp.lume.domain.summary.SummaryScope
import com.viniciusgrp.lume.ui.components.MoneyText
import com.viniciusgrp.lume.ui.viewmodel.MonthlySummaryViewModel
import java.math.BigDecimal

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MonthlySummaryScreen(
    onNavigateBack: () -> Unit,
    viewModel: MonthlySummaryViewModel = hiltViewModel()
) {
    val month by viewModel.month.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()
    val data = summary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resumo mensal") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = viewModel::previousMonth) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Mês anterior")
                    }
                    Text(
                        text = BrMonth.full(month).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium
                    )
                    IconButton(onClick = viewModel::nextMonth, enabled = viewModel.canGoForward()) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Próximo mês")
                    }
                }
            }
            if (data != null) {
                items(data.scopes) { scope ->
                    ScopeCard(scope = scope, hideValues = hideValues)
                }
                item { Text("O que subiu", style = MaterialTheme.typography.titleMedium) }
                if (data.increased.isEmpty()) {
                    item { EmptyLine("Nenhuma categoria gastou mais que no mês anterior.") }
                }
                items(data.increased) { delta ->
                    DeltaCard(delta = delta, hideValues = hideValues, up = true)
                }
                item { Text("O que economizou", style = MaterialTheme.typography.titleMedium) }
                if (data.saved.isEmpty()) {
                    item { EmptyLine("Nenhuma categoria ficou abaixo do mês anterior.") }
                }
                items(data.saved) { delta ->
                    DeltaCard(delta = delta, hideValues = hideValues, up = false)
                }
                item { Text("Cofrinhos no mês", style = MaterialTheme.typography.titleMedium) }
                if (data.piggies.isEmpty()) {
                    item { EmptyLine("Nenhum cofrinho por aqui ainda.") }
                }
                items(data.piggies) { piggy ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(piggy.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (piggy.family) "Família" else "Pessoal",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Guardado no mês")
                                MoneyText(piggy.savedInMonth.toDouble(), hideValues, MaterialTheme.typography.titleSmall)
                            }
                            LinearProgressIndicator(
                                progress = { piggy.progress.toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${(piggy.progress.toFloat() * 100).toInt()}% da meta",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ScopeCard(scope: ScopeComparison, hideValues: Boolean) {
    val title = when (scope.scope) {
        SummaryScope.PERSONAL -> "Pessoal"
        SummaryScope.FAMILY -> "Família"
        SummaryScope.CONSOLIDATED -> "Consolidado"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Este mês")
                MoneyText(scope.current.toDouble(), hideValues, MaterialTheme.typography.titleMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Mês anterior")
                MoneyText(scope.previous.toDouble(), hideValues, MaterialTheme.typography.bodyLarge)
            }
            Text(
                text = variationLabel(scope.delta, scope.percent, hideValues),
                style = MaterialTheme.typography.bodyMedium,
                color = if (scope.delta.signum() > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun DeltaCard(delta: CategoryDelta, hideValues: Boolean, up: Boolean) {
    val max = maxOf(delta.current.abs(), delta.previous.abs()).coerceAtLeast(BigDecimal.ONE)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(delta.label, style = MaterialTheme.typography.titleSmall)
            CompareBar("Este mês", delta.current, max, hideValues, up)
            CompareBar("Anterior", delta.previous, max, hideValues, up = false)
            Text(variationLabel(delta.delta, delta.percent, hideValues), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun CompareBar(label: String, amount: BigDecimal, max: BigDecimal, hideValues: Boolean, up: Boolean) {
    val fraction = amount.abs().divide(max, 4, java.math.RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            MoneyText(amount.toDouble(), hideValues, MaterialTheme.typography.labelLarge)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceAtLeast(0.02f))
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (up) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
private fun EmptyLine(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun variationLabel(delta: BigDecimal, percent: BigDecimal?, hideValues: Boolean): String {
    if (hideValues) return "Variação oculta"
    val money = BrMoney.format(delta.abs())
    val direction = if (delta.signum() > 0) "a mais" else if (delta.signum() < 0) "a menos" else "igual"
    val percentText = when {
        percent == null -> "sem mês anterior"
        else -> {
            val sign = if (percent.signum() > 0) "+" else ""
            "$sign${BrMoney.percent(percent)}"
        }
    }
    return "$money $direction · $percentText"
}
