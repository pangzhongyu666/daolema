package com.daolema.app.ui.stats.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun MoodDistributionSection(moodDistribution: Map<Int, Int>) {
    val colors = appColors()
    val totalMoodCount = moodDistribution.values.sum()

    val moodData = listOf(
        5 to Pair("舒畅", colors.moodVeryGood),
        4 to Pair("不错", colors.moodGood),
        3 to Pair("平静", colors.moodNeutral),
        2 to Pair("沮丧", colors.moodBad),
        1 to Pair("低落", colors.moodVeryBad)
    )

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "心情分布",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                if (totalMoodCount > 0) {
                    Text(
                        text = "$totalMoodCount 条记录",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                }
            }

            if (totalMoodCount == 0) {
                Text(
                    text = "还没有带心情的记录，在详细记录里顺手点一下心情吧",
                    fontSize = 13.sp,
                    color = colors.textMuted,
                    modifier = Modifier.padding(vertical = DesignTokens.Spacing.sm)
                )
            } else {
                moodData.forEach { (moodValue, pair) ->
                    val (label, color) = pair
                    val count = moodDistribution[moodValue] ?: 0
                    val ratio = if (totalMoodCount > 0) count.toFloat() / totalMoodCount else 0f
                    val animatedRatio by animateFloatAsState(
                        targetValue = ratio,
                        animationSpec = AppMotion.gentleSpring(),
                        label = "mood_bar_$moodValue"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary,
                            modifier = Modifier.width(38.dp)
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
                                    .fillMaxWidth(animatedRatio)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(color)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${(ratio * 100).toInt()}%",
                            style = AppTextStyles.TabularDigit,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(34.dp)
                        )
                    }
                }
            }
        }
    }
}
