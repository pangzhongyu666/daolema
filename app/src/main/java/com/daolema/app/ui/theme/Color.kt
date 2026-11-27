package com.daolema.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 东方温润克制色调体系：
 * - 深色模式：松烟墨 (#121514) 基底 + 釉青/玉青主色 (#52B788) + 暖琥珀点缀 (#E9A84C)
 * - 浅色模式：宣纸暖白 (#F7F4EE) 基底 + 沉稳竹青 (#1E6B52) + 温暖陶土 (#C47F2A)
 * 彻底告别高饱和 AI 蓝紫/青霓虹渐变，保证 WCAG AA 文字对比度与耐看质感。
 */
object AppColors {

    object Dark {
        val BgPrimary = Color(0xFF121514)
        val BgSecondary = Color(0xFF1A1F1D)
        val BgTertiary = Color(0xFF232A27)
        val BgElevated = Color(0xFF2B3430)

        val AccentPrimary = Color(0xFF52B788)      // 竹青玉
        val AccentSecondary = Color(0xFFE09F3E)    // 暖琥珀
        val AccentTertiary = Color(0xFF68A6C8)     // 霁蓝灰

        val Success = Color(0xFF52B788)
        val Warning = Color(0xFFE9A84C)
        val Danger = Color(0xFFE06D67)
        val Info = Color(0xFF68A6C8)

        val TextPrimary = Color(0xFFF1EFEA)        // 暖象牙白 (~15:1)
        val TextSecondary = Color(0xFFB5BCB7)      // 温润灰青 (~8.5:1)
        val TextMuted = Color(0xFF8A948E)          // 次级说明 (~5.1:1)
        val TextDisabled = Color(0xFF58615C)

        val BorderDefault = Color(0x1AE6ECE8)
        val BorderSubtle = Color(0x0DE6ECE8)
        val BorderAccent = Color(0x3352B788)

        val SurfaceCard = Color(0xFF1A1F1D)
        val SurfaceOverlay = Color(0xFF161A18)

        val MoodVeryBad = Color(0xFFE06D67)
        val MoodBad = Color(0xFFE59866)
        val MoodNeutral = Color(0xFF9AA59F)
        val MoodGood = Color(0xFF52B788)
        val MoodVeryGood = Color(0xFF68A6C8)

        val RiskHigh = Danger
        val RiskMedium = Warning
        val RiskLow = Success

        val HeatmapLevel0 = Color(0xFF222826)
        val HeatmapLevel1 = Color(0xFF254B3C)
        val HeatmapLevel2 = Color(0xFF2E6F56)
        val HeatmapLevel3 = Color(0xFF3E9573)
        val HeatmapLevel4 = Color(0xFF52B788)

        val PrimaryGradient = Brush.linearGradient(
            colors = listOf(Color(0xFF40916C), Color(0xFF2D6A4F))
        )

        val AccentGradient = Brush.linearGradient(
            colors = listOf(Color(0xFF2D6A4F), Color(0xFF1B4332))
        )

        val BackgroundGradient = Brush.verticalGradient(
            colors = listOf(Color(0xFF161B19), BgPrimary, BgPrimary)
        )

        val SuccessGradient = Brush.linearGradient(
            colors = listOf(Color(0xFF52B788), Color(0xFF3A8E68))
        )

        val CardGradient = Brush.linearGradient(
            colors = listOf(BgSecondary, BgTertiary.copy(alpha = 0.7f))
        )
    }

    object Light {
        val BgPrimary = Color(0xFFF7F4EE)          // 宣纸暖白
        val BgSecondary = Color(0xFFFFFDF9)        // 温润卡片白
        val BgTertiary = Color(0xFFEDE8DF)         // 浅米灰
        val BgElevated = Color(0xFFE3DDD2)

        val AccentPrimary = Color(0xFF1E6B52)      // 深竹青 (contrast ~6.3:1 on white)
        val AccentSecondary = Color(0xFFB56E1D)    // 陶土琥珀 (contrast ~4.6:1 on white)
        val AccentTertiary = Color(0xFF2E6F8E)     // 沉稳青蓝

        val Success = Color(0xFF1E6B52)
        val Warning = Color(0xFFB56E1D)
        val Danger = Color(0xFFC4453E)
        val Info = Color(0xFF2E6F8E)

        val TextPrimary = Color(0xFF1B211E)        // 墨黑 (~15:1)
        val TextSecondary = Color(0xFF4A544F)      // 烟墨灰 (~7.3:1)
        val TextMuted = Color(0xFF636E68)          // 柔和次级灰 (~4.8:1)
        val TextDisabled = Color(0xFFABB4AE)

        val BorderDefault = Color(0x181B211E)
        val BorderSubtle = Color(0x0D1B211E)
        val BorderAccent = Color(0x2E1E6B52)

        val SurfaceCard = Color(0xFFFFFDF9)
        val SurfaceOverlay = Color(0xFFF2EEE6)

        val MoodVeryBad = Color(0xFFC4453E)
        val MoodBad = Color(0xFFC96F28)
        val MoodNeutral = Color(0xFF64706A)
        val MoodGood = Color(0xFF1E6B52)
        val MoodVeryGood = Color(0xFF2E6F8E)

        val RiskHigh = Danger
        val RiskMedium = Warning
        val RiskLow = Success

        val HeatmapLevel0 = Color(0xFFEAE5DC)
        val HeatmapLevel1 = Color(0xFFB7DEC9)
        val HeatmapLevel2 = Color(0xFF74BE9A)
        val HeatmapLevel3 = Color(0xFF39926E)
        val HeatmapLevel4 = Color(0xFF1E6B52)

        val PrimaryGradient = Brush.linearGradient(
            colors = listOf(Color(0xFF257A5E), Color(0xFF1B5B45))
        )

        val AccentGradient = Brush.linearGradient(
            colors = listOf(Color(0xFF1E6B52), Color(0xFF2B7A78))
        )

        val BackgroundGradient = Brush.verticalGradient(
            colors = listOf(Color(0xFFF2ECE1), BgPrimary, BgPrimary)
        )

        val SuccessGradient = Brush.linearGradient(
            colors = listOf(Color(0xFF257A5E), Color(0xFF1E6B52))
        )

        val CardGradient = Brush.linearGradient(
            colors = listOf(BgSecondary, BgTertiary.copy(alpha = 0.45f))
        )
    }
}

object ThemeColors {
    private val DarkSet = ColorSet(
        isDark = true,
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

    private val LightSet = ColorSet(
        isDark = false,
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

    fun getColors(isDark: Boolean): ColorSet = if (isDark) DarkSet else LightSet

    @Immutable
    data class ColorSet(
        val isDark: Boolean,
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
        val sm = 1.dp
        val md = 3.dp
        val lg = 6.dp
        val xl = 10.dp
        val xxl = 14.dp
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
        val sm = 44.dp
        val md = 48.dp
        val lg = 54.dp
        val xl = 58.dp
    }

    object TouchTarget {
        val min = 44.dp
    }
}
