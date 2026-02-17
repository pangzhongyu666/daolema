package com.daolema.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Midnight Zen Palette
val MidnightBlue = Color(0xFF1A237E)
val DeepIndigo = Color(0xFF283593)
val ZenPurple = Color(0xFF311B92)
val NightBlack = Color(0xFF121212)

val GoldAccent = Color(0xFFFFD700)
val GoldLight = Color(0xFFFFE082)
val GoldDark = Color(0xFFC6A700)

val TealAccent = Color(0xFF64FFDA)
val TealDark = Color(0xFF1DE9B6)

val SurfaceDark = Color(0xFF1E1E2C)
val SurfaceLight = Color(0xFF2D2D44)

val TextPrimary = Color(0xFFECEFF1)
val TextSecondary = Color(0xFFB0BEC5)

// Gradients
val MainBackgroundGradient = Brush.verticalGradient(
    colors = listOf(MidnightBlue, NightBlack)
)

val CardGradient = Brush.linearGradient(
    colors = listOf(SurfaceLight.copy(alpha = 0.9f), SurfaceDark.copy(alpha = 0.95f))
)

val GoldGradient = Brush.horizontalGradient(
    colors = listOf(GoldLight, GoldAccent)
)

// Legacy Colors (keeping for compatibility if needed, but discouraged)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

// Status Colors
val RiskLow = Color(0xFF4DB6AC) // Teal 300
val RiskMedium = Color(0xFFFFB74D) // Orange 300
val RiskHigh = Color(0xFFE57373) // Red 300

// Heatmap
val HeatmapLevel0 = Color(0xFF263238)
val HeatmapLevel1 = Color(0xFF3949AB)
val HeatmapLevel2 = Color(0xFF5C6BC0)
val HeatmapLevel3 = Color(0xFF7986CB)
val HeatmapLevel4 = Color(0xFFFFD700)
