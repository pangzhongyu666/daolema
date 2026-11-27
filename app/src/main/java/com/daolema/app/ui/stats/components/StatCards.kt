package com.daolema.app.ui.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.Locale

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    color: Color
) {
    val colors = appColors()

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(DesignTokens.Spacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = color
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = value,
                style = AppTextStyles.TabularDigit,
                fontSize = 26.sp,
                color = colors.textPrimary,
                letterSpacing = (-0.5).sp
            )

            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
        }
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

    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "累计记录",
                value = totalCount.toString(),
                subtitle = "全部历史",
                icon = Icons.Rounded.CalendarToday,
                color = colors.accentPrimary
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "平均心情",
                value = avgMood?.let { String.format(Locale.getDefault(), "%.1f", it) } ?: "—",
                subtitle = "满分 5.0",
                icon = Icons.Rounded.SentimentSatisfied,
                color = colors.accentTertiary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                title = "平均间隔",
                value = if (avgIntervalDays > 0f) String.format(Locale.getDefault(), "%.1f 天", avgIntervalDays) else "—",
                subtitle = "每次之间",
                icon = Icons.Rounded.Timeline,
                color = colors.accentSecondary
            )
            StatCard(
                modifier = Modifier.weight(1f),
                title = "挑战达成率",
                value = if (totalChallenges > 0) "${challengeSuccessRate}%" else "—",
                subtitle = if (totalChallenges > 0) "共 $totalChallenges 次挑战" else "尚未开启挑战",
                icon = Icons.Rounded.EmojiEvents,
                color = colors.success
            )
        }
    }
}
