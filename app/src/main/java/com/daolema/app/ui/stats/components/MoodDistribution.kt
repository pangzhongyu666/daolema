package com.daolema.app.ui.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun MoodDistributionSection(moodDistribution: Map<Int, Int>) {
    val colors = appColors()
    
    val totalMoodCount = moodDistribution.values.sum()
    
    val moodData = listOf(
        5 to Pair("极好", colors.moodVeryGood),
        4 to Pair("良好", colors.moodGood),
        3 to Pair("一般", colors.moodNeutral),
        2 to Pair("沮丧", colors.moodBad),
        1 to Pair("极差", colors.moodVeryBad)
    )
    
    Column {
        Text(
            text = "心情分布".uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp,
            color = colors.textMuted,
            modifier = Modifier.padding(vertical = DesignTokens.Spacing.sm)
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
            if (totalMoodCount == 0) {
                Text(
                    text = "暂无心情数据",
                    fontSize = 13.sp,
                    color = colors.textMuted,
                    modifier = Modifier.fillMaxWidth().padding(vertical = DesignTokens.Spacing.lg)
                )
            } else {
                moodData.forEach { (moodValue, pair) ->
                    val (label, color) = pair
                    val count = moodDistribution[moodValue] ?: 0
                    val percentage = if (totalMoodCount > 0) count.toFloat() / totalMoodCount else 0f
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(DesignTokens.IconSize.sm)
                                .clip(CircleShape)
                                .background(color.copy(alpha = 0.2f))
                        )
                        Spacer(Modifier.width(DesignTokens.Spacing.md))
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            modifier = Modifier.width(48.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                .background(colors.bgTertiary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(percentage)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(color)
                            )
                        }
                        Spacer(Modifier.width(DesignTokens.Spacing.md))
                        Text(
                            text = "${(percentage * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = color,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                    Spacer(Modifier.height(DesignTokens.Spacing.md))
                }
            }
        }
    }
}
