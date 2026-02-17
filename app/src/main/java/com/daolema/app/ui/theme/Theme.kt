package com.daolema.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = NightBlack,
    primaryContainer = SurfaceLight,
    onPrimaryContainer = GoldLight,
    secondary = TealAccent,
    onSecondary = NightBlack,
    secondaryContainer = SurfaceLight,
    onSecondaryContainer = TealAccent,
    tertiary = ZenPurple,
    onTertiary = TextPrimary,
    background = NightBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondary,
    outline = TextSecondary.copy(alpha = 0.4f)
)

private val LightColorScheme = lightColorScheme(
    primary = DeepIndigo, // Keep generic light theme distinct but related
    secondary = TealDark,
    tertiary = GoldDark,
    background = Color(0xFFF5F5F7),
    surface = Color.White,
)

@Composable
fun DaoLeMaTheme(
    darkTheme: Boolean = true, // Force dark theme by default for "Zen" feel
    dynamicColor: Boolean = false, // Disable dynamic color to enforce brand consistency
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
        typography = AppTypography,
        content = content
    )
}
