package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun RiskBanner(
    risk: RiskPrediction,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val (bgColor, borderColor, iconColor, accentColor) = when (risk.riskLevel) {
        RiskLevel.HIGH -> Tuple4(
            colors.danger.copy(alpha = 0.10f),
            colors.danger.copy(alpha = 0.25f),
            colors.danger,
            colors.danger
        )
        RiskLevel.MEDIUM -> Tuple4(
            colors.warning.copy(alpha = 0.10f),
            colors.warning.copy(alpha = 0.25f),
            colors.warning,
            colors.warning
        )
        RiskLevel.LOW -> Tuple4(
            colors.success.copy(alpha = 0.10f),
            colors.success.copy(alpha = 0.25f),
            colors.success,
            colors.success
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    val riskReason = when (risk.riskLevel) {
        RiskLevel.HIGH -> "当前处于高风险时段"
        RiskLevel.MEDIUM -> "当前处于中等风险时段"
        RiskLevel.LOW -> "当前处于低风险时段"
    }
    
    val suggestion = "高峰时段: ${risk.peakHour}:00 (${risk.peakHourCount}次记录)"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg)
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(DesignTokens.Radius.lg))
            .padding(DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .scale(pulseScale)
                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                .background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (risk.riskLevel) {
                    RiskLevel.HIGH -> Icons.Rounded.Warning
                    RiskLevel.MEDIUM -> Icons.Rounded.Info
                    RiskLevel.LOW -> Icons.Rounded.CheckCircle
                },
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.lg),
                tint = iconColor
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.lg))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = riskReason,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                letterSpacing = 0.2.sp
            )
            Spacer(Modifier.height(DesignTokens.Spacing.xs))
            Text(
                text = suggestion,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = colors.textSecondary,
                letterSpacing = 0.1.sp
            )
        }

        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(accentColor)
        )
    }
}

private data class Tuple4<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
