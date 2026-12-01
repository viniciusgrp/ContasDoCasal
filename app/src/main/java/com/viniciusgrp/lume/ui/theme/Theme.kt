package com.viniciusgrp.lume.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Tema do Lume com suporte a:
 * - Modo claro/escuro/sistema
 * - Cores de destaque customizáveis
 * - Material 3 com tipografia elegante
 */
@Composable
fun LumeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentColor: String = "esmeralda",
    dynamicColor: Boolean = false, // Material You (Android 12+)
    content: @Composable () -> Unit
) {
    val palette = getAccentColorPalette(accentColor)
    
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) 
            else dynamicLightColorScheme(context)
        }
        
        darkTheme -> darkColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.dark,
            onPrimaryContainer = Color.White,
            
            secondary = palette.primary.copy(alpha = 0.8f),
            onSecondary = Color.White,
            secondaryContainer = palette.container,
            onSecondaryContainer = Gray900,
            
            tertiary = palette.primary,
            onTertiary = Color.White,
            tertiaryContainer = palette.dark,
            onTertiaryContainer = Color.White,
            
            error = ErrorDark,
            onError = Color.White,
            errorContainer = ErrorLight,
            onErrorContainer = Color.White,
            
            background = Gray900,
            onBackground = Gray50,
            surface = Gray800,
            onSurface = Gray50,
            surfaceVariant = Gray700,
            onSurfaceVariant = Gray200,
            
            outline = Gray600,
            outlineVariant = Gray700,
            scrim = Color.Black,
            inverseSurface = Gray100,
            inverseOnSurface = Gray900,
            inversePrimary = palette.dark
        )
        
        else -> lightColorScheme(
            primary = palette.primary,
            onPrimary = Color.White,
            primaryContainer = palette.container,
            onPrimaryContainer = Gray900,
            
            secondary = palette.primary.copy(alpha = 0.8f),
            onSecondary = Color.White,
            secondaryContainer = palette.container,
            onSecondaryContainer = Gray900,
            
            tertiary = palette.primary,
            onTertiary = Color.White,
            tertiaryContainer = palette.container,
            onTertiaryContainer = Gray900,
            
            error = ErrorLight,
            onError = Color.White,
            errorContainer = ErrorLight.copy(alpha = 0.1f),
            onErrorContainer = ErrorLight,
            
            background = Gray50,
            onBackground = Gray900,
            surface = Color.White,
            onSurface = Gray900,
            surfaceVariant = Gray100,
            onSurfaceVariant = Gray700,
            
            outline = Gray300,
            outlineVariant = Gray200,
            scrim = Color.Black,
            inverseSurface = Gray800,
            inverseOnSurface = Gray50,
            inversePrimary = palette.container
        )
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = LumeTypography,
        content = content
    )
}
