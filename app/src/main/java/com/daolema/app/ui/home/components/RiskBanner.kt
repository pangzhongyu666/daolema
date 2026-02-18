package com.daolema.app.ui.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.ui.theme.*

@Composable
fun RiskBanner(risk: RiskPrediction) {
    var expanded by remember { mutableStateOf(false) }

    val (borderColor, gradientColors) = when (risk.riskLevel) {
        RiskLevel.HIGH -> RiskHigh to listOf(RiskHigh.copy(alpha = 0.2f), CyberPink.copy(alpha = 0.1f))
        RiskLevel.MEDIUM -> RiskMedium to listOf(RiskMedium.copy(alpha = 0.15f), GoldenYellow.copy(alpha = 0.1f))
        RiskLevel.LOW -> RiskLow to listOf(RiskLow.copy(alpha = 0.15f), SuccessGreen.copy(alpha = 0.1f))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, borderColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .background(brush = Brush.linearGradient(gradientColors))
            .clickable { expanded = !expanded }
            .animateContentSize()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "⚠️ 高风险预警",
                    style = MaterialTheme.typography.labelMedium,
                    color = borderColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${risk.peakHour}:00 - ${risk.peakHour + 1}:00",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(Modifier.height(10.dp))

            Text(
                "根据历史数据分析，当前时段为高风险时段",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            
            if (expanded) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = borderColor.copy(alpha = 0.3f))
                Spacer(Modifier.height(12.dp))
                Text(
                    "历史记录次数: ${risk.peakHourCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (risk.weekendMultiplier > 1.5f) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "周末风险增加 ${(risk.weekendMultiplier).toInt()}x",
                        style = MaterialTheme.typography.bodySmall,
                        color = RiskMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
