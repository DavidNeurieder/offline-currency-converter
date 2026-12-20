package com.offlinecurrencyconverter.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Teal200,
    onPrimary = Teal700,
    primaryContainer = Teal700,
    onPrimaryContainer = Teal200,
    secondary = Amber200,
    onSecondary = Amber700,
    secondaryContainer = Amber700,
    onSecondaryContainer = Amber200,
    background = DarkBackground,
    surface = DarkSurface,
    onSurfaceVariant = Color(0xFFD6D2DC),
    surfaceVariant = Color(0xFF2B292E),
    surfaceContainerLowest = Color(0xFF0E0D0F),
    surfaceContainerLow = Color(0xFF141315),
    surfaceContainer = Color(0xFF19181B),
    surfaceContainerHigh = Color(0xFF201F22),
    surfaceContainerHighest = Color(0xFF2A292D),
    outline = Color(0xFF9C99A3),
    outlineVariant = Color(0xFF57545C)
)

private val LightColorScheme = lightColorScheme(
    primary = Teal500,
    onPrimary = Color.White,
    primaryContainer = Teal200,
    onPrimaryContainer = Teal700,
    secondary = Amber500,
    onSecondary = Color.Black,
    secondaryContainer = Amber200,
    onSecondaryContainer = Amber700,
    background = LightBackground,
    surface = LightSurface
)

private val HighContrastDarkColorScheme = darkColorScheme(
    primary = Teal200,
    onPrimary = Color.Black,
    primaryContainer = Teal700,
    onPrimaryContainer = Color.White,
    secondary = Amber200,
    onSecondary = Color.Black,
    secondaryContainer = Amber700,
    onSecondaryContainer = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color.Black,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C1C),
    onSurfaceVariant = Color(0xFFF2F2F2),
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF323232),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0D0D0D),
    surfaceContainer = Color(0xFF151515),
    surfaceContainerHigh = Color(0xFF1D1D1D),
    surfaceContainerHighest = Color(0xFF262626),
    outline = Color(0xFFD0D0D0),
    outlineVariant = Color(0xFF9E9E9E),
    error = Color(0xFFFFB4AB),
    onError = Color.Black,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFE6E1E5),
    inverseOnSurface = Color(0xFF1C1B1F),
    inversePrimary = Teal700,
    scrim = Color.Black
)

private val HighContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF005046),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA7F2E4),
    onPrimaryContainer = Color(0xFF00201B),
    secondary = Color(0xFF6B4A00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDFA0),
    onSecondaryContainer = Color(0xFF221A00),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE8E8E8),
    onSurfaceVariant = Color(0xFF1A1A1A),
    surfaceDim = Color(0xFFD6D6D6),
    surfaceBright = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F5F5),
    surfaceContainer = Color(0xFFEFEFEF),
    surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE0E0E0),
    outline = Color(0xFF333333),
    outlineVariant = Color(0xFF6B6B6B),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Color(0xFF303030),
    inverseOnSurface = Color(0xFFF2F2F2),
    inversePrimary = Teal200,
    scrim = Color.Black
)

/**
 * Raises text contrast and darkens card surfaces for wallpaper-derived dark schemes,
 * which can otherwise pair light grey text with a mid-grey card.
 */
internal fun enhanceDarkContrast(scheme: ColorScheme): ColorScheme = scheme.copy(
    onSurface = lerp(scheme.onSurface, Color.White, 0.15f),
    onSurfaceVariant = lerp(scheme.onSurfaceVariant, Color.White, 0.35f),
    outline = lerp(scheme.outline, Color.White, 0.25f),
    outlineVariant = lerp(scheme.outlineVariant, Color.White, 0.2f),
    surfaceVariant = lerp(scheme.surfaceVariant, Color.Black, 0.25f),
    surfaceContainerLowest = lerp(scheme.surfaceContainerLowest, Color.Black, 0.2f),
    surfaceContainerLow = lerp(scheme.surfaceContainerLow, Color.Black, 0.2f),
    surfaceContainer = lerp(scheme.surfaceContainer, Color.Black, 0.2f),
    surfaceContainerHigh = lerp(scheme.surfaceContainerHigh, Color.Black, 0.2f),
    surfaceContainerHighest = lerp(scheme.surfaceContainerHighest, Color.Black, 0.2f)
)

@Composable
fun OfflineCurrencyConverterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val isHighContrast = themeMode == "high_contrast"
    val isDark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> darkTheme
    }

    val colorScheme = when {
        isHighContrast -> if (isDark) HighContrastDarkColorScheme else HighContrastLightColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) enhanceDarkContrast(dynamicDarkColorScheme(context))
            else dynamicLightColorScheme(context)
        }
        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        @Suppress("DEPRECATION")
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
