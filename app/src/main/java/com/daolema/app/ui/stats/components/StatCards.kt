package com.daolema.app.ui.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    val colors = appColors()
    
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.borderDefault.copy(alpha = 0.4f),
                        colors.borderSubtle.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(DesignTokens.Spacing.lg)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(DesignTokens.IconSize.sm),
                    tint = color
                )
            }
            Spacer(Modifier.weight(1f))
        }
        
        Spacer(Modifier.height(DesignTokens.Spacing.md))
        
        Text(
            text = value,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = colors.textPrimary,
            letterSpacing = (-0.5).sp
        )
        Spacer(Modifier.height(DesignTokens.Spacing.xs))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun StatsOverviewCards(
    totalCount: Int,
    avgMood: Float?,
    avgIntervalDays: Float,
    challengeSuccessRate: Int,
    totalChallenges: Int
) {
    val colors = appColors()
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "记录次数",
                value = totalCount.toString(),
                icon = Icons.Rounded.CalendarToday,
                color = colors.accentPrimary
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "平均心情",
                value = avgMood?.let { String.format("%.1f", it) } ?: "-",
                icon = Icons.Rounded.SentimentSatisfied,
                color = colors.success
            )
        }
        
        Spacer(Modifier.height(DesignTokens.Spacing.md))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "平均间隔",
                value = if (avgIntervalDays > 0) String.format("%.1f天", avgIntervalDays) else "-",
                icon = Icons.Rounded.Timeline,
                color = colors.warning
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "挑战成功率",
                value = if (totalChallenges > 0) "${challengeSuccessRate}%" else "-",
                icon = Icons.Rounded.EmojiEvents,
                color = colors.accentSecondary
            )
        }
        
        if (totalChallenges > 0) {
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Text(
                text = "共 $totalChallenges 次挑战",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = colors.textMuted,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
    }
}
