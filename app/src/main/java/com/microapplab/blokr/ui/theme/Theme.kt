package com.microapplab.blokr.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Light color scheme - Focus-friendly design
private val LightColorScheme = lightColorScheme(
    primary = FocusBlue,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = FocusBlueLight,
    onPrimaryContainer = FocusBlueDark,
    
    secondary = SuccessGreen,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = SuccessGreenLight,
    onSecondaryContainer = SuccessGreenDark,
    
    tertiary = WarningOrange,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    tertiaryContainer = WarningOrangeLight,
    onTertiaryContainer = WarningOrangeDark,
    
    error = GentleRed,
    onError = androidx.compose.ui.graphics.Color.White,
    errorContainer = GentleRedLight,
    onErrorContainer = GentleRedDark,
    
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = NeutralGrayLight,
    onSurfaceVariant = NeutralGrayDark,
    
    outline = NeutralGray,
    outlineVariant = NeutralGrayLight,
    inverseSurface = OnSurfaceLight,
    inverseOnSurface = SurfaceLight,
    inversePrimary = FocusBlueLight,
    
    surfaceTint = FocusBlue,
    scrim = androidx.compose.ui.graphics.Color.Black,
)

// Dark color scheme - OLED optimized for battery saving
private val DarkColorScheme = darkColorScheme(
    primary = FocusBlueLight,
    onPrimary = FocusBlueDark,
    primaryContainer = FocusBlueDark,
    onPrimaryContainer = FocusBlueLight,
    
    secondary = SuccessGreenLight,
    onSecondary = SuccessGreenDark,
    secondaryContainer = SuccessGreenDark,
    onSecondaryContainer = SuccessGreenLight,
    
    tertiary = WarningOrangeLight,
    onTertiary = WarningOrangeDark,
    tertiaryContainer = WarningOrangeDark,
    onTertiaryContainer = WarningOrangeLight,
    
    error = GentleRedLight,
    onError = GentleRedDark,
    errorContainer = GentleRedDark,
    onErrorContainer = GentleRedLight,
    
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    
    outline = NeutralGray,
    outlineVariant = NeutralGrayDark,
    inverseSurface = OnSurfaceDark,
    inverseOnSurface = SurfaceDark,
    inversePrimary = FocusBlue,
    
    surfaceTint = FocusBlueLight,
    scrim = androidx.compose.ui.graphics.Color.Black,
)

/**
 * Blokr app theme with focus-oriented design principles
 * 
 * @param darkTheme Whether to use dark theme
 * @param dynamicColor Whether to use dynamic color (Android 12+)
 * @param content The composable content to apply the theme to
 */
@Composable
fun BlokrTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}