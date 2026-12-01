package com.viniciusgrp.lume.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.notification.NotificationPermissionHelper
import com.viniciusgrp.lume.ui.viewmodel.NotificationCaptureViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCaptureScreen(
    onNavigateBack: () -> Unit,
    viewModel: NotificationCaptureViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var permissionGranted by remember { mutableStateOf(hasListenerPermission(context)) }
    val banks by viewModel.banks.collectAsState()
    val rules by viewModel.rules.collectAsState()
    var merchant by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Alimentação") }
    var subcategory by remember { mutableStateOf("Mercado") }
    var autoApprove by remember { mutableStateOf(true) }
    var splitFamily by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Captura de notificações") },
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
            item { Spacer(modifier = Modifier.height(8.dp)) }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (permissionGranted) "Permissão ativa" else "Permissão desligada",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "O Lume lê só os bancos marcados abaixo e descarta o texto da notificação depois de extrair o valor.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = {
                                NotificationPermissionHelper.openNotificationSettings(context)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Abrir ajustes de notificação")
                        }
                        OutlinedButton(
                            onClick = { permissionGranted = hasListenerPermission(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Atualizar status")
                        }
                    }
                }
            }
            item {
                Text("Bancos monitorados", style = MaterialTheme.typography.titleMedium)
            }
            items(banks, key = { it.packageName }) { bank ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(bank.displayName, style = MaterialTheme.typography.titleSmall)
                            Text(bank.packageName, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = bank.enabled,
                            onCheckedChange = { viewModel.setBankEnabled(bank.packageName, it) }
                        )
                    }
                }
            }
            item {
                Text("Regras automáticas", style = MaterialTheme.typography.titleMedium)
            }
            items(rules, key = { it.id }) { rule ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Se contiver “${rule.merchantContains}”")
                        Text("${rule.categoryName} › ${rule.subcategoryName}")
                        Text(
                            buildString {
                                if (rule.autoApprove) append("Aprova sozinho")
                                if (rule.splitWithFamily) append(" · divide 50/50")
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = { viewModel.deleteRule(rule.id) }) {
                            Text("Excluir")
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Nova regra", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = merchant,
                            onValueChange = { merchant = it },
                            label = { Text("Estabelecimento contém") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = { Text("Categoria") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = subcategory,
                            onValueChange = { subcategory = it },
                            label = { Text("Subcategoria") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Aprovar automaticamente", modifier = Modifier.weight(1f))
                            Switch(checked = autoApprove, onCheckedChange = { autoApprove = it })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Dividir 50/50 com a família", modifier = Modifier.weight(1f))
                            Switch(checked = splitFamily, onCheckedChange = { splitFamily = it })
                        }
                        Button(
                            onClick = {
                                viewModel.saveRule(merchant, category, subcategory, autoApprove, splitFamily)
                                merchant = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Salvar regra")
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

private fun hasListenerPermission(context: Context): Boolean =
    NotificationPermissionHelper.hasNotificationPermission(context)
