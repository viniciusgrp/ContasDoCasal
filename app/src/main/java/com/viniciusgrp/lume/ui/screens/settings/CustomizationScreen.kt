package com.viniciusgrp.lume.ui.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.viniciusgrp.lume.ui.theme.*
import com.viniciusgrp.lume.ui.viewmodel.CustomizationViewModel

/**
 * Tela de Personalização
 * Troca ao vivo de tema, cor de destaque, módulos visíveis e opções extras
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationScreen(
    onNavigateBack: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    viewModel: CustomizationViewModel = hiltViewModel()
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val accentColor by viewModel.accentColor.collectAsState()
    val visibleModules by viewModel.visibleModules.collectAsState()
    val compactCorners by viewModel.compactCorners.collectAsState()
    val hideValues by viewModel.hideValues.collectAsState()
    val biometricLock by viewModel.biometricLock.collectAsState()
    val ownPixKey by viewModel.ownPixKey.collectAsState()
    val ownPixName by viewModel.ownPixName.collectAsState()
    val ownPixCity by viewModel.ownPixCity.collectAsState()
    val partnerPixKey by viewModel.partnerPixKey.collectAsState()
    val partnerPixName by viewModel.partnerPixName.collectAsState()
    val partnerPixCity by viewModel.partnerPixCity.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personalização") },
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
            
            // Seção de Tema
            item {
                Text(
                    text = "Tema",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            item {
                ThemeSelector(
                    currentTheme = themeMode,
                    onThemeSelected = { viewModel.setThemeMode(it) }
                )
            }
            
            // Seção de Cor de Destaque
            item {
                Text(
                    text = "Cor de destaque",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            item {
                AccentColorSelector(
                    currentColor = accentColor,
                    onColorSelected = { viewModel.setAccentColor(it) }
                )
            }
            
            // Seção de Módulos Visíveis
            item {
                Text(
                    text = "Módulos visíveis na Home",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            items(availableModules) { module ->
                ModuleToggleCard(
                    module = module,
                    isVisible = visibleModules.contains(module.id),
                    onToggle = { viewModel.toggleModule(module.id) }
                )
            }
            
            // Seção de Opções Extras
            item {
                Text(
                    text = "Opções extras",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            item {
                ExtraOptionCard(
                    title = "Cantos compactos",
                    description = "Bordas menos arredondadas em cards e botões",
                    icon = Icons.Default.RoundedCorner,
                    checked = compactCorners,
                    onCheckedChange = { viewModel.setCompactCorners(it) }
                )
            }
            
            item {
                ExtraOptionCard(
                    title = "Ocultar valores",
                    description = "Exibir R$ •••,•• em vez dos valores reais",
                    icon = Icons.Default.VisibilityOff,
                    checked = hideValues,
                    onCheckedChange = { viewModel.setHideValues(it) }
                )
            }

            item {
                ExtraOptionCard(
                    title = "Bloqueio por biometria ao abrir o app",
                    description = "Pede biometria ou a senha do aparelho ao abrir e ao voltar",
                    icon = Icons.Default.Fingerprint,
                    checked = biometricLock,
                    onCheckedChange = { viewModel.setBiometricLock(it) }
                )
            }
            
            item {
                Text(
                    text = "Pix",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            item {
                PixFields(
                    title = "Sua chave",
                    key = ownPixKey,
                    name = ownPixName,
                    city = ownPixCity,
                    onChange = viewModel::setOwnPix
                )
            }
            item {
                PixFields(
                    title = "Chave do parceiro",
                    key = partnerPixKey,
                    name = partnerPixName,
                    city = partnerPixCity,
                    onChange = viewModel::setPartnerPix
                )
            }
            item {
                Button(
                    onClick = onOpenNotifications,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Captura de notificações")
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun PixFields(
    title: String,
    key: String,
    name: String,
    city: String,
    onChange: (String, String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        OutlinedTextField(
            value = key,
            onValueChange = { onChange(it, name, city) },
            label = { Text("Chave Pix") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = name,
            onValueChange = { onChange(key, it, city) },
            label = { Text("Nome do recebedor") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = city,
            onValueChange = { onChange(key, name, it) },
            label = { Text("Cidade") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}

@Composable
fun ThemeSelector(
    currentTheme: String,
    onThemeSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ThemeOption(
            name = "Sistema",
            icon = Icons.Default.Brightness6,
            isSelected = currentTheme == "system",
            onClick = { onThemeSelected("system") },
            modifier = Modifier.weight(1f)
        )
        ThemeOption(
            name = "Claro",
            icon = Icons.Default.LightMode,
            isSelected = currentTheme == "light",
            onClick = { onThemeSelected("light") },
            modifier = Modifier.weight(1f)
        )
        ThemeOption(
            name = "Escuro",
            icon = Icons.Default.DarkMode,
            isSelected = currentTheme == "dark",
            onClick = { onThemeSelected("dark") },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ThemeOption(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
        animationSpec = spring(),
        label = "theme_bg"
    )
    
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = if (isSelected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                       else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AccentColorSelector(
    currentColor: String,
    onColorSelected: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AccentColorOption(
            name = "Esmeralda",
            color = EsmeraldaPrimary,
            isSelected = currentColor == "esmeralda",
            onClick = { onColorSelected("esmeralda") }
        )
        AccentColorOption(
            name = "Índigo",
            color = IndigoPrimary,
            isSelected = currentColor == "indigo",
            onClick = { onColorSelected("indigo") }
        )
        AccentColorOption(
            name = "Terracota",
            color = TerracotaPrimary,
            isSelected = currentColor == "terracota",
            onClick = { onColorSelected("terracota") }
        )
        AccentColorOption(
            name = "Ametista",
            color = AmetistaPrimary,
            isSelected = currentColor == "ametista",
            onClick = { onColorSelected("ametista") }
        )
        AccentColorOption(
            name = "Grafite",
            color = GrafitePrimary,
            isSelected = currentColor == "grafite",
            onClick = { onColorSelected("grafite") }
        )
    }
}

@Composable
fun AccentColorOption(
    name: String,
    color: Color,
    isSelected: Boolean,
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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = color
                )
            }
        }
    }
}

@Composable
fun ModuleToggleCard(
    module: HomeModule,
    isVisible: Boolean,
    onToggle: () -> Unit
) {
    Card(
        onClick = onToggle,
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
                    module.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = module.name,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = module.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = isVisible,
                onCheckedChange = { onToggle() }
            )
        }
    }
}

@Composable
fun ExtraOptionCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

// Data class
data class HomeModule(
    val id: String,
    val name: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

val availableModules = listOf(
    HomeModule(
        "couple_settlement",
        "Acerto do Casal",
        "Card de acerto na Home Família",
        Icons.Default.People
    ),
    HomeModule(
        "cards",
        "Cartões",
        "Carrossel de cartões de crédito",
        Icons.Default.CreditCard
    ),
    HomeModule(
        "piggy_banks",
        "Cofrinhos",
        "Cards de cofrinhos e metas",
        Icons.Default.Savings
    ),
    HomeModule(
        "reminders",
        "Lembretes",
        "Avisos de contas e vencimentos",
        Icons.Default.Notifications
    ),
    HomeModule(
        "notification_capture",
        "Captura de Notificações",
        "Sugestões de lançamentos automáticos",
        Icons.Default.NotificationsActive
    ),
    HomeModule(
        "installment_projection",
        "Parcelamentos",
        "Atalho da projeção de compras parceladas",
        Icons.Default.CreditScore
    ),
    HomeModule(
        "subscription_radar",
        "Radar de assinaturas",
        "Card de recorrências e reajustes",
        Icons.Default.Autorenew
    ),
    HomeModule(
        "monthly_summary",
        "Resumo mensal",
        "Comparativo com o mês anterior",
        Icons.Default.BarChart
    )
)
