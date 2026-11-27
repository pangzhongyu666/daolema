package com.daolema.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.daolema.app.ui.theme.ThemeColors.ColorSet

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.Dark.AccentPrimary,
    onPrimary = Color(0xFF0B1F16),
    primaryContainer = AppColors.Dark.AccentPrimary.copy(alpha = 0.16f),
    onPrimaryContainer = AppColors.Dark.TextPrimary,
    secondary = AppColors.Dark.AccentSecondary,
    onSecondary = Color(0xFF1F1607),
    secondaryContainer = AppColors.Dark.AccentSecondary.copy(alpha = 0.16f),
    onSecondaryContainer = AppColors.Dark.TextPrimary,
    tertiary = AppColors.Dark.AccentTertiary,
    onTertiary = Color(0xFF0A1B24),
    tertiaryContainer = AppColors.Dark.AccentTertiary.copy(alpha = 0.16f),
    onTertiaryContainer = AppColors.Dark.TextPrimary,
    error = AppColors.Dark.Danger,
    onError = Color.White,
    errorContainer = AppColors.Dark.Danger.copy(alpha = 0.16f),
    onErrorContainer = AppColors.Dark.Danger,
    background = AppColors.Dark.BgPrimary,
    onBackground = AppColors.Dark.TextPrimary,
    surface = AppColors.Dark.BgSecondary,
    onSurface = AppColors.Dark.TextPrimary,
    surfaceVariant = AppColors.Dark.BgTertiary,
    onSurfaceVariant = AppColors.Dark.TextSecondary,
    outline = AppColors.Dark.BorderDefault,
    outlineVariant = AppColors.Dark.BorderSubtle,
    inverseSurface = AppColors.Dark.BgElevated,
    inverseOnSurface = AppColors.Dark.TextPrimary,
    inversePrimary = AppColors.Dark.AccentPrimary,
    surfaceTint = Color.Transparent,
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.Light.AccentPrimary,
    onPrimary = Color.White,
    primaryContainer = AppColors.Light.AccentPrimary.copy(alpha = 0.12f),
    onPrimaryContainer = AppColors.Light.TextPrimary,
    secondary = AppColors.Light.AccentSecondary,
    onSecondary = Color.White,
    secondaryContainer = AppColors.Light.AccentSecondary.copy(alpha = 0.12f),
    onSecondaryContainer = AppColors.Light.TextPrimary,
    tertiary = AppColors.Light.AccentTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AppColors.Light.AccentTertiary.copy(alpha = 0.12f),
    onTertiaryContainer = AppColors.Light.TextPrimary,
    error = AppColors.Light.Danger,
    onError = Color.White,
    errorContainer = AppColors.Light.Danger.copy(alpha = 0.12f),
    onErrorContainer = AppColors.Light.Danger,
    background = AppColors.Light.BgPrimary,
    onBackground = AppColors.Light.TextPrimary,
    surface = AppColors.Light.BgSecondary,
    onSurface = AppColors.Light.TextPrimary,
    surfaceVariant = AppColors.Light.BgTertiary,
    onSurfaceVariant = AppColors.Light.TextSecondary,
    outline = AppColors.Light.BorderDefault,
    outlineVariant = AppColors.Light.BorderSubtle,
    inverseSurface = AppColors.Light.BgElevated,
    inverseOnSurface = AppColors.Light.TextPrimary,
    inversePrimary = AppColors.Light.AccentPrimary,
    surfaceTint = Color.Transparent,
)

val LocalAppColors = staticCompositionLocalOf { ThemeColors.getColors(true) }

@Composable
@ReadOnlyComposable
fun appColors(): ColorSet = LocalAppColors.current

@Composable
fun DaoLeMaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val appColorSet = ThemeColors.getColors(darkTheme)

    CompositionLocalProvider(LocalAppColors provides appColorSet) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
