package com.daolema.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Modern Gradient Purple-Blue Palette (高级感渐变色)
val DeepPurple = Color(0xFF1A1A2E)     // 深紫色背景
val MidnightBlue = Color(0xFF16213E)   // 午夜蓝
val RoyalPurple = Color(0xFF7C3AED)    // 主色 - 皇家紫
val ElectricBlue = Color(0xFF3B82F6)   // 电光蓝
val CyberPink = Color(0xFFEC4899)      // 活力粉
val NeonCyan = Color(0xFF22D3EE)       // 霓虹青
val GoldenYellow = Color(0xFFFBBF24)   // 金色强调

// Accent Colors
val AccentGradientStart = Color(0xFF8B5CF6) // 渐变起始 - 紫罗兰
val AccentGradientEnd = Color(0xFF06B6D4)   // 渐变结束 - 青色

val NightBlack = Color(0xFF0F0F1A)

val RedAccent = Color(0xFFF87171) // For "Give Up" etc - 更柔和的红色
val SuccessGreen = Color(0xFF34D399) // 成功绿

// Surface Colors - 毛玻璃效果配色
val SurfaceDark = Color(0xFF1E1E32)     // 深色表面
val SurfaceLight = Color(0xFF2A2A42)    // 浅色表面
val SurfaceElevated = Color(0xFF363654) // 提升的表面

val TextPrimary = Color(0xFFF8FAFC)   // 纯白文字
val TextSecondary = Color(0xFF94A3B8) // 灰色次要文字
val TextMuted = Color(0xFF64748B)     // 弱化文字

// Modern Gradients
val MainBackgroundGradient = Brush.verticalGradient(
    colors = listOf(DeepPurple, MidnightBlue, NightBlack)
)

val CardGradient = Brush.linearGradient(
    colors = listOf(
        SurfaceElevated.copy(alpha = 0.8f),
        SurfaceDark.copy(alpha = 0.9f)
    )
)

val AccentGradient = Brush.horizontalGradient(
    colors = listOf(AccentGradientStart, AccentGradientEnd)
)

val PurpleGradient = Brush.horizontalGradient(
    colors = listOf(RoyalPurple, ElectricBlue)
)

val CyberGradient = Brush.horizontalGradient(
    colors = listOf(CyberPink, NeonCyan)
)

// 向后兼容的别名
val ForestGreen = DeepPurple
val SageGreen = RoyalPurple
val LeafGreen = ElectricBlue
val LimeAccent = NeonCyan
val LimeLight = Color(0xFFE0F2FE) // 浅青色
val GreenGradient = PurpleGradient
val LimeGradient = AccentGradient

// Heatmap Colors - 现代渐变
val HeatmapLevel0 = Color(0xFF1E1E32)
val HeatmapLevel1 = Color(0xFF4C1D95) // Dark Purple
val HeatmapLevel2 = Color(0xFF7C3AED) // Medium Purple
val HeatmapLevel3 = Color(0xFFA78BFA) // Light Purple
val HeatmapLevel4 = Color(0xFF22D3EE) // Cyan (High Activity)

val RiskHigh = RedAccent
val RiskMedium = Color(0xFFFBBF24) // Golden Yellow
val RiskLow = SuccessGreen
