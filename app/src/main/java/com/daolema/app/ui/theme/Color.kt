package com.daolema.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    
    // ─── Background Colors ─────────────────────────────────────────────────────
    val BgPrimary = Color(0xFF0B0F18)
    val BgSecondary = Color(0xFF131A26)
    val BgTertiary = Color(0xFF1A2236)
    val BgElevated = Color(0xFF1E2A3A)
    
    // ─── Accent Colors ──────────────────────────────────────────────────────────
    val AccentPrimary = Color(0xFF4F8EF7)
    val AccentSecondary = Color(0xFF7C3AED)
    val AccentTertiary = Color(0xFF22D3EE)
    
    // ─── Semantic Colors ────────────────────────────────────────────────────────
    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val Danger = Color(0xFFF87171)
    val Info = Color(0xFF60A5FA)
    
    // ─── Text Colors ────────────────────────────────────────────────────────────
    val TextPrimary = Color(0xFFEEF2FF)
    val TextSecondary = Color(0xFF9CA3AF)
    val TextMuted = Color(0xFF6B7280)
    val TextDisabled = Color(0xFF4B5563)
    
    // ─── Border Colors ──────────────────────────────────────────────────────────
    val BorderDefault = Color(0x0FFFFFFF)
    val BorderSubtle = Color(0x08FFFFFF)
    val BorderAccent = Color(0x1A4F8EF7)
    
    // ─── Surface Colors ─────────────────────────────────────────────────────────
    val SurfaceCard = Color(0xFF111827)
    val SurfaceOverlay = Color(0xFF0F1624)
    
    // ─── Mood Colors ────────────────────────────────────────────────────────────
    val MoodVeryBad = Color(0xFFF87171)
    val MoodBad = Color(0xFFFB923C)
    val MoodNeutral = Color(0xFF9CA3AF)
    val MoodGood = Color(0xFF34D399)
    val MoodVeryGood = Color(0xFF22D3EE)
    
    // ─── Risk Colors ────────────────────────────────────────────────────────────
    val RiskHigh = Danger
    val RiskMedium = Warning
    val RiskLow = Success
    
    // ─── Gradients ──────────────────────────────────────────────────────────────
    val PrimaryGradient = Brush.linearGradient(
        colors = listOf(AccentPrimary, Color(0xFF3B72E0))
    )
    
    val AccentGradient = Brush.linearGradient(
        colors = listOf(AccentSecondary, AccentTertiary)
    )
    
    val SuccessGradient = Brush.linearGradient(
        colors = listOf(Success, AccentTertiary)
    )
    
    val DangerGradient = Brush.linearGradient(
        colors = listOf(Danger, Color(0xFFF472B6))
    )
    
    val BackgroundGradient = Brush.radialGradient(
        0f to Color(0xFF0D1A35),
        0.55f to BgPrimary,
        radius = 1800f
    )
    
    // ─── Heatmap Colors ─────────────────────────────────────────────────────────
    val HeatmapLevel0 = Color(0xFF1E1E32)
    val HeatmapLevel1 = Color(0xFF4C1D95)
    val HeatmapLevel2 = Color(0xFF7C3AED)
    val HeatmapLevel3 = Color(0xFFA78BFA)
    val HeatmapLevel4 = Color(0xFF22D3EE)
}

// ─── Legacy Aliases (for backward compatibility) ──────────────────────────────
val DeepPurple = AppColors.BgPrimary
val MidnightBlue = AppColors.BgSecondary
val RoyalPurple = AppColors.AccentSecondary
val ElectricBlue = AppColors.AccentPrimary
val CyberPink = AppColors.Danger
val NeonCyan = AppColors.AccentTertiary
val GoldenYellow = AppColors.Warning
val AccentGradientStart = AppColors.AccentSecondary
val AccentGradientEnd = AppColors.AccentTertiary
val NightBlack = AppColors.BgPrimary
val RedAccent = AppColors.Danger
val SuccessGreen = AppColors.Success
val SurfaceDark = AppColors.BgTertiary
val SurfaceLight = AppColors.BgElevated
val SurfaceElevated = AppColors.BgElevated
val TextPrimaryLegacy = AppColors.TextPrimary
val TextSecondaryLegacy = AppColors.TextSecondary
val TextMutedLegacy = AppColors.TextMuted
val MainBackgroundGradient = AppColors.BackgroundGradient
val CardGradient = Brush.linearGradient(
    colors = listOf(
        AppColors.BgElevated.copy(alpha = 0.8f),
        AppColors.BgTertiary.copy(alpha = 0.9f)
    )
)
val PurpleGradient = Brush.horizontalGradient(
    colors = listOf(AppColors.AccentSecondary, AppColors.AccentPrimary)
)
val CyberGradient = Brush.horizontalGradient(
    colors = listOf(AppColors.Danger, AppColors.AccentTertiary)
)
val ForestGreen = AppColors.BgPrimary
val SageGreen = AppColors.AccentSecondary
val LeafGreen = AppColors.AccentPrimary
val LimeAccent = AppColors.AccentTertiary
val LimeLight = Color(0xFFE0F2FE)
val GreenGradient = PurpleGradient
val LimeGradient = AppColors.AccentGradient
val HeatmapLevel0Legacy = AppColors.HeatmapLevel0
val HeatmapLevel1Legacy = AppColors.HeatmapLevel1
val HeatmapLevel2Legacy = AppColors.HeatmapLevel2
val HeatmapLevel3Legacy = AppColors.HeatmapLevel3
val HeatmapLevel4Legacy = AppColors.HeatmapLevel4
val RiskHighLegacy = AppColors.RiskHigh
val RiskMediumLegacy = AppColors.RiskMedium
val RiskLowLegacy = AppColors.RiskLow
