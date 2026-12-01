package com.viniciusgrp.lume.ui.theme

import androidx.compose.ui.graphics.Color

// Paletas de cores de destaque do protótipo Lume

// Esmeralda (Verde - Padrão)
val EsmeraldaPrimary = Color(0xFF0F9D7A)
val EsmeraldaContainer = Color(0xFFD1FAE5)
val EsmeraldaDark = Color(0xFF059669)

// Índigo (Azul/Roxo)
val IndigoPrimary = Color(0xFF4F46E5)
val IndigoContainer = Color(0xFFE0E7FF)
val IndigoDark = Color(0xFF4338CA)

// Terracota (Laranja)
val TerracotaPrimary = Color(0xFFD96B43)
val TerracotaContainer = Color(0xFFFED7AA)
val TerracotaDark = Color(0xFFC2410C)

// Ametista (Roxo)
val AmetistaPrimary = Color(0xFF7C3AED)
val AmetistaContainer = Color(0xFFF3E8FF)
val AmetistaDark = Color(0xFF6D28D9)

// Grafite (Cinza/Escuro)
val GrafitePrimary = Color(0xFF334155)
val GrafiteContainer = Color(0xFFE2E8F0)
val GrafiteDark = Color(0xFF1E293B)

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
        "esmeralda" -> AccentColorPalette(EsmeraldaPrimary, EsmeraldaContainer, EsmeraldaDark)
        "indigo" -> AccentColorPalette(IndigoPrimary, IndigoContainer, IndigoDark)
        "terracota" -> AccentColorPalette(TerracotaPrimary, TerracotaContainer, TerracotaDark)
        "ametista" -> AccentColorPalette(AmetistaPrimary, AmetistaContainer, AmetistaDark)
        "grafite" -> AccentColorPalette(GrafitePrimary, GrafiteContainer, GrafiteDark)
        else -> AccentColorPalette(EsmeraldaPrimary, EsmeraldaContainer, EsmeraldaDark) // esmeralda é o padrão
    }
}
