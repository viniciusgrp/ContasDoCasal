package com.viniciusgrp.lume.ui.theme

import androidx.compose.ui.graphics.Color

// Paletas de cores de destaque elegantes

// Blue (Padrão)
val BluePrimary = Color(0xFF6366F1)
val BlueContainer = Color(0xFFE0E7FF)
val BlueDark = Color(0xFF4F46E5)

// Purple
val PurplePrimary = Color(0xFF9333EA)
val PurpleContainer = Color(0xFFF3E8FF)
val PurpleDark = Color(0xFF7E22CE)

// Green
val GreenPrimary = Color(0xFF10B981)
val GreenContainer = Color(0xFFD1FAE5)
val GreenDark = Color(0xFF059669)

// Orange
val OrangePrimary = Color(0xFFF59E0B)
val OrangeContainer = Color(0xFFFEF3C7)
val OrangeDark = Color(0xFFD97706)

// Pink
val PinkPrimary = Color(0xFFEC4899)
val PinkContainer = Color(0xFFFCE7F3)
val PinkDark = Color(0xFFDB2777)

// Teal
val TealPrimary = Color(0xFF06B6D4)
val TealContainer = Color(0xFFCFFAFE)
val TealDark = Color(0xFF0891B2)

// Cores neutras
val Gray50 = Color(0xFFF9FAFB)
val Gray100 = Color(0xFFF3F4F6)
val Gray200 = Color(0xFFE5E7EB)
val Gray300 = Color(0xFFD1D5DB)
val Gray400 = Color(0xFF9CA3AF)
val Gray500 = Color(0xFF6B7280)
val Gray600 = Color(0xFF4B5563)
val Gray700 = Color(0xFF374151)
val Gray800 = Color(0xFF1F2937)
val Gray900 = Color(0xFF111827)

// Cores de erro
val ErrorLight = Color(0xFFEF4444)
val ErrorDark = Color(0xFFF87171)

// Cores de sucesso
val SuccessLight = Color(0xFF10B981)
val SuccessDark = Color(0xFF34D399)

/**
 * Retorna a paleta de cores para um accent color
 */
data class AccentColorPalette(
    val primary: Color,
    val container: Color,
    val dark: Color
)

fun getAccentColorPalette(accentColor: String): AccentColorPalette {
    return when (accentColor.lowercase()) {
        "purple" -> AccentColorPalette(PurplePrimary, PurpleContainer, PurpleDark)
        "green" -> AccentColorPalette(GreenPrimary, GreenContainer, GreenDark)
        "orange" -> AccentColorPalette(OrangePrimary, OrangeContainer, OrangeDark)
        "pink" -> AccentColorPalette(PinkPrimary, PinkContainer, PinkDark)
        "teal" -> AccentColorPalette(TealPrimary, TealContainer, TealDark)
        else -> AccentColorPalette(BluePrimary, BlueContainer, BlueDark) // blue é o padrão
    }
}
