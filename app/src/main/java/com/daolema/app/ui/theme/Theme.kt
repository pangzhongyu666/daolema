package com.daolema.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AppColors.BgElevated,
    onPrimaryContainer = AppColors.AccentTertiary,
    secondary = AppColors.AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = AppColors.BgTertiary,
    onSecondaryContainer = AppColors.AccentPrimary,
    tertiary = AppColors.AccentTertiary,
    onTertiary = AppColors.BgPrimary,
    tertiaryContainer = AppColors.BgSecondary,
    onTertiaryContainer = AppColors.AccentTertiary,
    background = AppColors.BgPrimary,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.BgSecondary,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.BgTertiary,
    onSurfaceVariant = AppColors.TextSecondary,
    surfaceTint = AppColors.AccentPrimary,
    inverseSurface = AppColors.TextPrimary,
    inverseOnSurface = AppColors.BgPrimary,
    error = AppColors.Danger,
    onError = Color.White,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = AppColors.TextMuted,
    outlineVariant = AppColors.BgElevated,
    scrim = AppColors.BgPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0EDFF),
    onPrimaryContainer = AppColors.AccentPrimary,
    secondary = AppColors.AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = AppColors.AccentSecondary,
    tertiary = AppColors.AccentTertiary,
    onTertiary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF1E293B),
    surface = Color.White,
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569)
)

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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = AppColors.BgPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
