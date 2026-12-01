package com.viniciusgrp.lume.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

/**
 * Barra de navegação flutuante do Lume
 * Design fiel ao protótipo com cantos arredondados e elevação
 */
@Composable
fun LumeBottomNavBar(
    currentRoute: String,
    familyModeEnabled: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 3.dp,
        shadowElevation = 8.dp
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.height(64.dp)
        ) {
            NavigationBarItem(
                selected = currentRoute == "home",
                onClick = { onNavigate("home") },
                icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                label = { Text("Início", style = MaterialTheme.typography.labelSmall) }
            )
            if (familyModeEnabled) {
                NavigationBarItem(
                    selected = currentRoute == "settlement",
                    onClick = { onNavigate("settlement") },
                    icon = { Icon(Icons.Default.People, contentDescription = "Acerto") },
                    label = { Text("Acerto", style = MaterialTheme.typography.labelSmall) }
                )
            }
            NavigationBarItem(
                selected = false, // FAB central
                onClick = { onNavigate("new_transaction") },
                icon = {
                    FloatingActionButton(
                        onClick = { onNavigate("new_transaction") },
                        modifier = Modifier.size(56.dp),
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Novo", tint = Color.White)
                    }
                },
                label = {}
            )
            NavigationBarItem(
                selected = currentRoute == "family",
                onClick = { onNavigate("family") },
                icon = { Icon(Icons.Default.Group, contentDescription = "Família") },
                label = { Text("Família", style = MaterialTheme.typography.labelSmall) }
            )
            NavigationBarItem(
                selected = currentRoute == "customization",
                onClick = { onNavigate("customization") },
                icon = { Icon(Icons.Default.Settings, contentDescription = "Config") },
                label = { Text("Ajustes", style = MaterialTheme.typography.labelSmall) }
            )
        }
    }
}

@Composable
fun DiscreetModeButton(
    hidden: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onToggle, modifier = modifier) {
        Icon(
            imageVector = if (hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            contentDescription = if (hidden) "Mostrar valores" else "Ocultar valores",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Formatador de moeda com suporte a ocultar valores
 */
@Composable
fun MoneyText(
    amount: Double,
    hideValue: Boolean = false,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    }
    
    Text(
        text = if (hideValue) "R$ •••,••" else currencyFormat.format(amount),
        style = style.copy(
            fontFeatureSettings = "tnum" // Números tabulares
        ),
        color = color,
        modifier = modifier
    )
}

/**
 * Card de progresso animado para cofrinhos
 */
@Composable
fun ProgressCard(
    title: String,
    current: Double,
    target: Double,
    icon: ImageVector,
    color: Color,
    hideValue: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = (current / target).coerceIn(0.0, 1.0).toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(),
        label = "progress_animation"
    )
    
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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
                        icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = color
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = color,
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MoneyText(
                    amount = current,
                    hideValue = hideValue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MoneyText(
                    amount = target,
                    hideValue = hideValue,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Badge com animação para status (Auto, Pago, etc.)
 */
@Composable
fun StatusBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Card de cartão de crédito com barra de uso do limite
 */
@Composable
fun CreditCardCard(
    name: String,
    lastDigits: String,
    currentBalance: Double,
    limit: Double,
    closingDay: Int,
    hideValue: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val usagePercent = (currentBalance / limit).coerceIn(0.0, 1.0).toFloat()
    val animatedUsage by animateFloatAsState(
        targetValue = usagePercent,
        animationSpec = spring(),
        label = "usage_animation"
    )
    
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "•••• $lastDigits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
                Text(
                    text = "Fecha dia $closingDay",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            MoneyText(
                amount = currentBalance,
                hideValue = hideValue,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = { animatedUsage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (usagePercent > 0.8f) 
                    MaterialTheme.colorScheme.error 
                else 
                    MaterialTheme.colorScheme.primary,
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = if (hideValue) "Limite: R$ •••,••" 
                      else "Limite: ${NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(limit)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
            )
        }
    }
}
