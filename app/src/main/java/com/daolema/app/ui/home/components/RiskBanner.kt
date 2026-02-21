package com.daolema.app.ui.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.ui.components.RiskIndicator
import com.daolema.app.ui.theme.appColors

@Composable
fun RiskBanner(risk: RiskPrediction) {
    val colors = appColors()
    var expanded by remember { mutableStateOf(false) }
    val (accent, bgBrush, barBrush, borderColor) = when (risk.riskLevel) {
        RiskLevel.HIGH -> Tuple4(
            colors.riskHigh,
            Brush.linearGradient(listOf(Color(0x1FF87171), Color(0x0DF87171))),
            Brush.horizontalGradient(listOf(colors.riskHigh, Color(0xFFF472B6))),
            Color(0x59F87171)
        )
        RiskLevel.MEDIUM -> Tuple4(
            colors.riskMedium,
            Brush.linearGradient(listOf(Color(0x1AFBBF24), Color(0x0AFBBF24))),
            Brush.horizontalGradient(listOf(colors.riskMedium, Color(0xFFFB923C))),
            Color(0x4DFBBF24)
        )
        RiskLevel.LOW -> Tuple4(
            colors.riskLow,
            Brush.linearGradient(listOf(Color(0x1A34D399), Color(0x0A34D399))),
            Brush.horizontalGradient(listOf(colors.riskLow, Color(0xFF22D3EE))),
            Color(0x4D34D399)
        )
    }

    val barFraction by animateFloatAsState(
        targetValue = when (risk.riskLevel) { 
            RiskLevel.HIGH -> 0.87f; 
            RiskLevel.MEDIUM -> 0.52f; 
            RiskLevel.LOW -> 0.25f 
        },
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "riskBar"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(brush = bgBrush)
            .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { expanded = !expanded }
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
    ) {
        Column(modifier = Modifier.padding(14.dp, 14.dp, 14.dp, 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RiskIndicator(
                    isHigh = risk.riskLevel == RiskLevel.HIGH,
                    isMedium = risk.riskLevel == RiskLevel.MEDIUM
                )

                Box(
                    modifier = Modifier
                        .background(Color.White.copy(0.05f), RoundedCornerShape(8.dp))
                        .border(1.dp, Color.White.copy(0.07f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${risk.peakHour}:00 – ${risk.peakHour + 1}:00",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = when (risk.riskLevel) {
                    RiskLevel.HIGH -> "历史数据分析显示当前时段导管频率最高"
                    RiskLevel.MEDIUM -> "午后时段存在一定导管历史记录频率"
                    RiskLevel.LOW -> "当前时段导管频率较低"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(0.07f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .fillMaxHeight()
                        .background(brush = barBrush)
                )
            }

            if (expanded) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(0.07f))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatPill(label = "历史次数", value = "${risk.peakHourCount} 次", modifier = Modifier.weight(1f))
                    StatPill(label = "周末倍率", value = "x${String.format("%.1f", risk.weekendMultiplier)}", modifier = Modifier.weight(1f))
                    StatPill(label = "风险评分", value = "${(barFraction * 100).toInt()}", modifier = Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expanded) "收起" else "展开详情",
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.textMuted
                )
            }
        }
    }
}

private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = appColors()
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp,
            color = colors.textMuted
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textPrimary
        )
    }
}
