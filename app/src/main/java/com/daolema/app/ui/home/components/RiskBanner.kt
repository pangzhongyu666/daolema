package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.ui.components.PulsingDot
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.Locale

@Composable
fun RiskBanner(
    risk: RiskPrediction,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val accent = when (risk.riskLevel) {
        RiskLevel.HIGH -> colors.danger
        RiskLevel.MEDIUM -> colors.warning
        RiskLevel.LOW -> colors.success
    }

    val title = when (risk.riskLevel) {
        RiskLevel.HIGH -> "此刻是你的高频时段，多留意状态"
        RiskLevel.MEDIUM -> "接近常见波动时段"
        RiskLevel.LOW -> "当前时段相对平稳"
    }

    val hourRange = String.format(Locale.getDefault(), "%02d:00", risk.peakHour)
    val detail = "历史峰值在 $hourRange 左右（共 ${risk.peakHourCount} 次），可以试试散步或喝杯水转移注意力"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg)
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(accent.copy(alpha = if (colors.isDark) 0.12f else 0.08f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(DesignTokens.Radius.lg))
            .padding(DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (risk.riskLevel) {
                    RiskLevel.HIGH -> Icons.Rounded.Warning
                    RiskLevel.MEDIUM -> Icons.Rounded.Info
                    RiskLevel.LOW -> Icons.Rounded.CheckCircle
                },
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = accent
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.md))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = detail,
                fontSize = 12.sp,
                color = colors.textSecondary,
                lineHeight = 17.sp
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.sm))
        PulsingDot(color = accent)
    }
}
