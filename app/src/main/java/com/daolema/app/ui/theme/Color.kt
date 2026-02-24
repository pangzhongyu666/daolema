package com.daolema.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object AppColors {
    
    object Dark {
        val BgPrimary = Color(0xFF0B0F18)
        val BgSecondary = Color(0xFF131A26)
        val BgTertiary = Color(0xFF1A2236)
        val BgElevated = Color(0xFF1E2A3A)
        
        val AccentPrimary = Color(0xFF4F8EF7)
        val AccentSecondary = Color(0xFF7C3AED)
        val AccentTertiary = Color(0xFF22D3EE)
        
        val Success = Color(0xFF34D399)
        val Warning = Color(0xFFFBBF24)
        val Danger = Color(0xFFF87171)
        val Info = Color(0xFF60A5FA)
        
        val TextPrimary = Color(0xFFEEF2FF)
        val TextSecondary = Color(0xFF9CA3AF)
        val TextMuted = Color(0xFF6B7280)
        val TextDisabled = Color(0xFF4B5563)
        
        val BorderDefault = Color(0x0FFFFFFF)
        val BorderSubtle = Color(0x08FFFFFF)
        val BorderAccent = Color(0x1A4F8EF7)
        
        val SurfaceCard = Color(0xFF111827)
        val SurfaceOverlay = Color(0xFF0F1624)
        
        val MoodVeryBad = Color(0xFFF87171)
        val MoodBad = Color(0xFFFB923C)
        val MoodNeutral = Color(0xFF9CA3AF)
        val MoodGood = Color(0xFF34D399)
        val MoodVeryGood = Color(0xFF22D3EE)
        
        val RiskHigh = Danger
        val RiskMedium = Warning
        val RiskLow = Success
        
        val HeatmapLevel0 = Color(0xFF1E1E32)
        val HeatmapLevel1 = Color(0xFF4C1D95)
        val HeatmapLevel2 = Color(0xFF7C3AED)
        val HeatmapLevel3 = Color(0xFFA78BFA)
        val HeatmapLevel4 = Color(0xFF22D3EE)
        
        val PrimaryGradient = Brush.linearGradient(
            colors = listOf(AccentPrimary, Color(0xFF3B72E0))
        )
        
        val AccentGradient = Brush.linearGradient(
            colors = listOf(AccentSecondary, AccentTertiary)
        )
        
        val BackgroundGradient = Brush.radialGradient(
            0f to Color(0xFF0D1A35),
            0.55f to BgPrimary,
            radius = 1800f
        )
        
        val SuccessGradient = Brush.linearGradient(
            colors = listOf(Success, Color(0xFF10B981))
        )
        
        val CardGradient = Brush.linearGradient(
            colors = listOf(
                BgSecondary,
                BgTertiary.copy(alpha = 0.6f)
            )
        )
    }
    
    object Light {
        val BgPrimary = Color(0xFFF8FAFC)
        val BgSecondary = Color(0xFFFFFFFF)
        val BgTertiary = Color(0xFFF1F5F9)
        val BgElevated = Color(0xFFE2E8F0)
        
        val AccentPrimary = Color(0xFF2563EB)
        val AccentSecondary = Color(0xFF7C3AED)
        val AccentTertiary = Color(0xFF06B6D4)
        
        val Success = Color(0xFF10B981)
        val Warning = Color(0xFFF59E0B)
        val Danger = Color(0xFFEF4444)
        val Info = Color(0xFF3B82F6)
        
        val TextPrimary = Color(0xFF0F172A)
        val TextSecondary = Color(0xFF475569)
        val TextMuted = Color(0xFF94A3B8)
        val TextDisabled = Color(0xFFCBD5E1)
        
        val BorderDefault = Color(0x1A000000)
        val BorderSubtle = Color(0x08000000)
        val BorderAccent = Color(0x1A2563EB)
        
        val SurfaceCard = Color(0xFFFFFFFF)
        val SurfaceOverlay = Color(0xFFF8FAFC)
        
        val MoodVeryBad = Color(0xFFEF4444)
        val MoodBad = Color(0xFFF97316)
        val MoodNeutral = Color(0xFF64748B)
        val MoodGood = Color(0xFF10B981)
        val MoodVeryGood = Color(0xFF06B6D4)
        
        val RiskHigh = Danger
        val RiskMedium = Warning
        val RiskLow = Success
        
        val HeatmapLevel0 = Color(0xFFE2E8F0)
        val HeatmapLevel1 = Color(0xFFDDD6FE)
        val HeatmapLevel2 = Color(0xFFC4B5FD)
        val HeatmapLevel3 = Color(0xFFA78BFA)
        val HeatmapLevel4 = Color(0xFF06B6D4)
        
        val PrimaryGradient = Brush.linearGradient(
            colors = listOf(AccentPrimary, Color(0xFF3B82F6))
        )
        
        val AccentGradient = Brush.linearGradient(
            colors = listOf(AccentSecondary, AccentTertiary)
        )
        
        val BackgroundGradient = Brush.radialGradient(
            0f to Color(0xFFE0F2FE),
            0.55f to BgPrimary,
            radius = 1800f
        )
        
        val SuccessGradient = Brush.linearGradient(
            colors = listOf(Success, Color(0xFF059669))
        )
        
        val CardGradient = Brush.linearGradient(
            colors = listOf(
                BgSecondary,
                BgTertiary.copy(alpha = 0.4f)
            )
        )
    }
    
    val BgPrimary = Dark.BgPrimary
    val BgSecondary = Dark.BgSecondary
    val BgTertiary = Dark.BgTertiary
    val BgElevated = Dark.BgElevated
    val AccentPrimary = Dark.AccentPrimary
    val AccentSecondary = Dark.AccentSecondary
    val AccentTertiary = Dark.AccentTertiary
    val Success = Dark.Success
    val Warning = Dark.Warning
    val Danger = Dark.Danger
    val Info = Dark.Info
    val TextPrimary = Dark.TextPrimary
    val TextSecondary = Dark.TextSecondary
    val TextMuted = Dark.TextMuted
    val TextDisabled = Dark.TextDisabled
    val BorderDefault = Dark.BorderDefault
    val BorderSubtle = Dark.BorderSubtle
    val BorderAccent = Dark.BorderAccent
    val SurfaceCard = Dark.SurfaceCard
    val SurfaceOverlay = Dark.SurfaceOverlay
    val MoodVeryBad = Dark.MoodVeryBad
    val MoodBad = Dark.MoodBad
    val MoodNeutral = Dark.MoodNeutral
    val MoodGood = Dark.MoodGood
    val MoodVeryGood = Dark.MoodVeryGood
    val RiskHigh = Dark.RiskHigh
    val RiskMedium = Dark.RiskMedium
    val RiskLow = Dark.RiskLow
    val HeatmapLevel0 = Dark.HeatmapLevel0
    val HeatmapLevel1 = Dark.HeatmapLevel1
    val HeatmapLevel2 = Dark.HeatmapLevel2
    val HeatmapLevel3 = Dark.HeatmapLevel3
    val HeatmapLevel4 = Dark.HeatmapLevel4
    val PrimaryGradient = Dark.PrimaryGradient
    val AccentGradient = Dark.AccentGradient
    val BackgroundGradient = Dark.BackgroundGradient
    val SuccessGradient = Dark.SuccessGradient
    val CardGradient = Dark.CardGradient
}

object ThemeColors {
    fun getColors(isDark: Boolean): ColorSet {
        return if (isDark) {
            ColorSet(
                bgPrimary = AppColors.Dark.BgPrimary,
                bgSecondary = AppColors.Dark.BgSecondary,
                bgTertiary = AppColors.Dark.BgTertiary,
                bgElevated = AppColors.Dark.BgElevated,
                accentPrimary = AppColors.Dark.AccentPrimary,
                accentSecondary = AppColors.Dark.AccentSecondary,
                accentTertiary = AppColors.Dark.AccentTertiary,
                success = AppColors.Dark.Success,
                warning = AppColors.Dark.Warning,
                danger = AppColors.Dark.Danger,
                info = AppColors.Dark.Info,
                textPrimary = AppColors.Dark.TextPrimary,
                textSecondary = AppColors.Dark.TextSecondary,
                textMuted = AppColors.Dark.TextMuted,
                textDisabled = AppColors.Dark.TextDisabled,
                borderDefault = AppColors.Dark.BorderDefault,
                borderSubtle = AppColors.Dark.BorderSubtle,
                borderAccent = AppColors.Dark.BorderAccent,
                surfaceCard = AppColors.Dark.SurfaceCard,
                surfaceOverlay = AppColors.Dark.SurfaceOverlay,
                moodVeryBad = AppColors.Dark.MoodVeryBad,
                moodBad = AppColors.Dark.MoodBad,
                moodNeutral = AppColors.Dark.MoodNeutral,
                moodGood = AppColors.Dark.MoodGood,
                moodVeryGood = AppColors.Dark.MoodVeryGood,
                riskHigh = AppColors.Dark.RiskHigh,
                riskMedium = AppColors.Dark.RiskMedium,
                riskLow = AppColors.Dark.RiskLow,
                heatmapLevel0 = AppColors.Dark.HeatmapLevel0,
                heatmapLevel1 = AppColors.Dark.HeatmapLevel1,
                heatmapLevel2 = AppColors.Dark.HeatmapLevel2,
                heatmapLevel3 = AppColors.Dark.HeatmapLevel3,
                heatmapLevel4 = AppColors.Dark.HeatmapLevel4,
                primaryGradient = AppColors.Dark.PrimaryGradient,
                accentGradient = AppColors.Dark.AccentGradient,
                backgroundGradient = AppColors.Dark.BackgroundGradient,
                successGradient = AppColors.Dark.SuccessGradient,
                cardGradient = AppColors.Dark.CardGradient
            )
        } else {
            ColorSet(
                bgPrimary = AppColors.Light.BgPrimary,
                bgSecondary = AppColors.Light.BgSecondary,
                bgTertiary = AppColors.Light.BgTertiary,
                bgElevated = AppColors.Light.BgElevated,
                accentPrimary = AppColors.Light.AccentPrimary,
                accentSecondary = AppColors.Light.AccentSecondary,
                accentTertiary = AppColors.Light.AccentTertiary,
                success = AppColors.Light.Success,
                warning = AppColors.Light.Warning,
                danger = AppColors.Light.Danger,
                info = AppColors.Light.Info,
                textPrimary = AppColors.Light.TextPrimary,
                textSecondary = AppColors.Light.TextSecondary,
                textMuted = AppColors.Light.TextMuted,
                textDisabled = AppColors.Light.TextDisabled,
                borderDefault = AppColors.Light.BorderDefault,
                borderSubtle = AppColors.Light.BorderSubtle,
                borderAccent = AppColors.Light.BorderAccent,
                surfaceCard = AppColors.Light.SurfaceCard,
                surfaceOverlay = AppColors.Light.SurfaceOverlay,
                moodVeryBad = AppColors.Light.MoodVeryBad,
                moodBad = AppColors.Light.MoodBad,
                moodNeutral = AppColors.Light.MoodNeutral,
                moodGood = AppColors.Light.MoodGood,
                moodVeryGood = AppColors.Light.MoodVeryGood,
                riskHigh = AppColors.Light.RiskHigh,
                riskMedium = AppColors.Light.RiskMedium,
                riskLow = AppColors.Light.RiskLow,
                heatmapLevel0 = AppColors.Light.HeatmapLevel0,
                heatmapLevel1 = AppColors.Light.HeatmapLevel1,
                heatmapLevel2 = AppColors.Light.HeatmapLevel2,
                heatmapLevel3 = AppColors.Light.HeatmapLevel3,
                heatmapLevel4 = AppColors.Light.HeatmapLevel4,
                primaryGradient = AppColors.Light.PrimaryGradient,
                accentGradient = AppColors.Light.AccentGradient,
                backgroundGradient = AppColors.Light.BackgroundGradient,
                successGradient = AppColors.Light.SuccessGradient,
                cardGradient = AppColors.Light.CardGradient
            )
        }
    }
    
    data class ColorSet(
        val bgPrimary: Color,
        val bgSecondary: Color,
        val bgTertiary: Color,
        val bgElevated: Color,
        val accentPrimary: Color,
        val accentSecondary: Color,
        val accentTertiary: Color,
        val success: Color,
        val warning: Color,
        val danger: Color,
        val info: Color,
        val textPrimary: Color,
        val textSecondary: Color,
        val textMuted: Color,
        val textDisabled: Color,
        val borderDefault: Color,
        val borderSubtle: Color,
        val borderAccent: Color,
        val surfaceCard: Color,
        val surfaceOverlay: Color,
        val moodVeryBad: Color,
        val moodBad: Color,
        val moodNeutral: Color,
        val moodGood: Color,
        val moodVeryGood: Color,
        val riskHigh: Color,
        val riskMedium: Color,
        val riskLow: Color,
        val heatmapLevel0: Color,
        val heatmapLevel1: Color,
        val heatmapLevel2: Color,
        val heatmapLevel3: Color,
        val heatmapLevel4: Color,
        val primaryGradient: Brush,
        val accentGradient: Brush,
        val backgroundGradient: Brush,
        val successGradient: Brush,
        val cardGradient: Brush
    )
}

object DesignTokens {
    object Radius {
        val xs = 6.dp
        val sm = 10.dp
        val md = 14.dp
        val lg = 18.dp
        val xl = 24.dp
        val full = 999.dp
    }
    
    object Spacing {
        val xs = 4.dp
        val sm = 8.dp
        val md = 12.dp
        val lg = 16.dp
        val xl = 20.dp
        val xxl = 24.dp
        val xxxl = 32.dp
    }
    
    object Elevation {
        val none = 0.dp
        val sm = 2.dp
        val md = 4.dp
        val lg = 8.dp
        val xl = 12.dp
        val xxl = 16.dp
    }
    
    object IconSize {
        val xs = 16.dp
        val sm = 18.dp
        val md = 20.dp
        val lg = 24.dp
        val xl = 28.dp
        val xxl = 32.dp
        val xxxl = 44.dp
    }
    
    object ButtonHeight {
        val sm = 40.dp
        val md = 48.dp
        val lg = 56.dp
        val xl = 60.dp
    }
    
    object TouchTarget {
        val min = 44.dp
    }
}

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
