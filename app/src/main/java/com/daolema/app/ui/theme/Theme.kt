package com.daolema.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.Dark.AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AppColors.Dark.BgElevated,
    onPrimaryContainer = AppColors.Dark.AccentTertiary,
    secondary = AppColors.Dark.AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = AppColors.Dark.BgTertiary,
    onSecondaryContainer = AppColors.Dark.AccentPrimary,
    tertiary = AppColors.Dark.AccentTertiary,
    onTertiary = AppColors.Dark.BgPrimary,
    tertiaryContainer = AppColors.Dark.BgSecondary,
    onTertiaryContainer = AppColors.Dark.AccentTertiary,
    background = AppColors.Dark.BgPrimary,
    onBackground = AppColors.Dark.TextPrimary,
    surface = AppColors.Dark.BgSecondary,
    onSurface = AppColors.Dark.TextPrimary,
    surfaceVariant = AppColors.Dark.BgTertiary,
    onSurfaceVariant = AppColors.Dark.TextSecondary,
    surfaceTint = AppColors.Dark.AccentPrimary,
    inverseSurface = AppColors.Dark.TextPrimary,
    inverseOnSurface = AppColors.Dark.BgPrimary,
    error = AppColors.Dark.Danger,
    onError = Color.White,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = AppColors.Dark.TextMuted,
    outlineVariant = AppColors.Dark.BgElevated,
    scrim = AppColors.Dark.BgPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.Light.AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0EDFF),
    onPrimaryContainer = AppColors.Light.AccentPrimary,
    secondary = AppColors.Light.AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = AppColors.Light.AccentSecondary,
    tertiary = AppColors.Light.AccentTertiary,
    onTertiary = Color.White,
    background = AppColors.Light.BgPrimary,
    onBackground = AppColors.Light.TextPrimary,
    surface = AppColors.Light.BgSecondary,
    onSurface = AppColors.Light.TextPrimary,
    surfaceVariant = AppColors.Light.BgTertiary,
    onSurfaceVariant = AppColors.Light.TextSecondary,
    surfaceTint = AppColors.Light.AccentPrimary,
    inverseSurface = AppColors.Light.TextPrimary,
    inverseOnSurface = AppColors.Light.BgPrimary,
    error = AppColors.Light.Danger,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = AppColors.Light.TextMuted,
    outlineVariant = AppColors.Light.BgElevated,
    scrim = AppColors.Light.BgPrimary
)

val LocalAppColors = staticCompositionLocalOf { ThemeColors.ColorSet(
    bgPrimary = Color(0xFF0B0F18),
    bgSecondary = Color(0xFF131A26),
    bgTertiary = Color(0xFF1A2236),
    bgElevated = Color(0xFF1E2A3A),
    accentPrimary = Color(0xFF4F8EF7),
    accentSecondary = Color(0xFF7C3AED),
    accentTertiary = Color(0xFF22D3EE),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171),
    info = Color(0xFF60A5FA),
    textPrimary = Color(0xFFEEF2FF),
    textSecondary = Color(0xFF9CA3AF),
    textMuted = Color(0xFF6B7280),
    textDisabled = Color(0xFF4B5563),
    borderDefault = Color(0x0FFFFFFF),
    borderSubtle = Color(0x08FFFFFF),
    borderAccent = Color(0x1A4F8EF7),
    surfaceCard = Color(0xFF111827),
    surfaceOverlay = Color(0xFF0F1624),
    moodVeryBad = Color(0xFFF87171),
    moodBad = Color(0xFFFB923C),
    moodNeutral = Color(0xFF9CA3AF),
    moodGood = Color(0xFF34D399),
    moodVeryGood = Color(0xFF22D3EE),
    riskHigh = Color(0xFFF87171),
    riskMedium = Color(0xFFFBBF24),
    riskLow = Color(0xFF34D399),
    heatmapLevel0 = Color(0xFF1E1E32),
    heatmapLevel1 = Color(0xFF4C1D95),
    heatmapLevel2 = Color(0xFF7C3AED),
    heatmapLevel3 = Color(0xFFA78BFA),
    heatmapLevel4 = Color(0xFF22D3EE),
    primaryGradient = AppColors.Dark.PrimaryGradient,
    accentGradient = AppColors.Dark.AccentGradient,
    backgroundGradient = AppColors.Dark.BackgroundGradient
) }

@Composable
fun DaoLeMaTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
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

    val colors = ThemeColors.getColors(isDark = darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = colors.bgPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}

@Composable
fun appColors(): ThemeColors.ColorSet {
    return LocalAppColors.current
}
