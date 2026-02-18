package com.daolema.app.ui.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

// ─── Tokens ───────────────────────────────────────────────────────────────────
private val TextPrimary = Color(0xFFEEF2FF)
private val TextMuted   = Color(0xFF6B7A99)
private val TextDim     = Color(0xFF3A4459)

private data class RiskTheme(
    val accent: Color,
    val bgBrush: Brush,
    val barBrush: Brush,
    val borderColor: Color,
    val icon: String,
    val levelLabel: String
)

private fun riskTheme(level: RiskLevel): RiskTheme = when (level) {
    RiskLevel.HIGH -> RiskTheme(
        accent      = Color(0xFFF87171),
        bgBrush     = Brush.linearGradient(listOf(Color(0x1FF87171), Color(0x0DF87171))),
        barBrush    = Brush.horizontalGradient(listOf(Color(0xFFF87171), Color(0xFFF472B6))),
        borderColor = Color(0x59F87171),
        icon        = "🔴",
        levelLabel  = "高风险时段"
    )
    RiskLevel.MEDIUM -> RiskTheme(
        accent      = Color(0xFFFBBF24),
        bgBrush     = Brush.linearGradient(listOf(Color(0x1AFBBF24), Color(0x0AFBBF24))),
        barBrush    = Brush.horizontalGradient(listOf(Color(0xFFFBBF24), Color(0xFFFB923C))),
        borderColor = Color(0x4DFBBF24),
        icon        = "🟡",
        levelLabel  = "中等风险"
    )
    RiskLevel.LOW -> RiskTheme(
        accent      = Color(0xFF34D399),
        bgBrush     = Brush.linearGradient(listOf(Color(0x1A34D399), Color(0x0A34D399))),
        barBrush    = Brush.horizontalGradient(listOf(Color(0xFF34D399), Color(0xFF22D3EE))),
        borderColor = Color(0x4D34D399),
        icon        = "🟢",
        levelLabel  = "低风险"
    )
}

// ─── Component ────────────────────────────────────────────────────────────────
@Composable
fun RiskBanner(risk: RiskPrediction) {
    var expanded by remember { mutableStateOf(false) }
    val theme = riskTheme(risk.riskLevel)

    // Bar fill animation
    val barFraction by animateFloatAsState(
        targetValue  = when (risk.riskLevel) { RiskLevel.HIGH -> 0.87f; RiskLevel.MEDIUM -> 0.52f; RiskLevel.LOW -> 0.25f },
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "riskBar"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(brush = theme.bgBrush)
            .border(1.5.dp, theme.borderColor, RoundedCornerShape(18.dp))
            .clickable { expanded = !expanded }
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
    ) {
        Column(modifier = Modifier.padding(14.dp, 14.dp, 14.dp, 14.dp)) {

            // ── Header row ──────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Level pill
                Row(
                    modifier = Modifier
                        .background(theme.accent.copy(0.15f), RoundedCornerShape(20.dp))
                        .border(1.dp, theme.accent.copy(0.25f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(theme.icon, fontSize = 12.sp)
                    Text(
                        theme.levelLabel,
                        fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.07.sp,
                        color = theme.accent
                    )
                }

                // Time chip
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(0.05f), RoundedCornerShape(8.dp))
                        .border(1.dp, Color.White.copy(0.07f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${risk.peakHour}:00 – ${risk.peakHour + 1}:00",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // ── Description ─────────────────────────────────────────────────
            Text(
                text = when (risk.riskLevel) {
                    RiskLevel.HIGH   -> "历史数据分析显示当前时段导管频率最高"
                    RiskLevel.MEDIUM -> "午后时段存在一定导管历史记录频率"
                    RiskLevel.LOW    -> "当前时段导管频率较低"
                },
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
                color = TextPrimary, lineHeight = 19.sp
            )

            Spacer(Modifier.height(10.dp))

            // ── Risk bar ────────────────────────────────────────────────────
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
                        .background(brush = theme.barBrush)
                )
            }

            // ── Expanded detail ─────────────────────────────────────────────
            if (expanded) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(0.07f))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatPill(label = "历史次数", value = "${risk.peakHourCount} 次", modifier = Modifier.weight(1f))
                    StatPill(label = "周末倍率", value = "×${String.format("%.1f", risk.weekendMultiplier)}", modifier = Modifier.weight(1f))
                    StatPill(label = "风险评分", value = "${(barFraction * 100).toInt()}", modifier = Modifier.weight(1f))
                }
            }

            // Toggle hint
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (expanded) "收起 ▴" else "展开详情 ▾",
                fontSize = 10.sp, color = TextDim,
                modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.End)
            )
        }
    }
}

@Composable
private fun StatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp, color = TextDim
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp, fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}