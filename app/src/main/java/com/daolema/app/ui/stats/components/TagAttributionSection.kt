package com.daolema.app.ui.stats.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.TagStat
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.Locale

@Composable
fun TagAttributionSection(
    tagStats: List<TagStat>,
    taggedRecordCount: Int,
    overallAvgMood: Float?,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val topTags = tagStats.take(5)

    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                            .background(colors.accentSecondary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colors.accentSecondary
                        )
                    }
                    Column {
                        Text(
                            text = "诱因归因",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (taggedRecordCount > 0) "$taggedRecordCount 条带标签记录" else "勾选标签即可统计",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }

                if (overallAvgMood != null && topTags.isNotEmpty()) {
                    Text(
                        text = "均值 ${String.format(Locale.getDefault(), "%.1f", overallAvgMood)}",
                        style = AppTextStyles.TabularDigit,
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
            }

            if (topTags.isEmpty()) {
                Spacer(Modifier.height(DesignTokens.Spacing.md))
                Text(
                    text = "记录时添加标签，此处自动统计高频诱因与情绪关联。",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    lineHeight = 18.sp
                )
            } else {
                Spacer(Modifier.height(DesignTokens.Spacing.md))
                val maxCount = (topTags.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)) {
                    topTags.forEachIndexed { index, stat ->
                        val fraction by animateFloatAsState(
                            targetValue = (stat.count.toFloat() / maxCount).coerceIn(0.06f, 1f),
                            animationSpec = AppMotion.gentleSpring(),
                            label = "tag_bar_$index"
                        )
                        val barColor = when (index) {
                            0 -> colors.accentPrimary
                            1 -> colors.accentSecondary
                            else -> colors.accentTertiary
                        }
                        val moodColor = stat.avgMood?.let { avg ->
                            when {
                                avg < 2.5f -> colors.moodVeryBad
                                avg < 3.2f -> colors.moodBad
                                avg < 3.8f -> colors.moodNeutral
                                avg < 4.4f -> colors.moodGood
                                else -> colors.moodVeryGood
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(barColor)
                                    )
                                    Text(
                                        text = stat.tag,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    stat.avgMood?.let { avg ->
                                        val isLower = overallAvgMood != null && avg <= overallAvgMood - 0.5f
                                        val badgeColor = moodColor ?: colors.textMuted
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                                .background(badgeColor.copy(alpha = 0.14f))
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "心情 ${String.format(Locale.getDefault(), "%.1f", avg)}" +
                                                    if (isLower) " 偏低" else "",
                                                style = AppTextStyles.TabularDigit,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = badgeColor
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${stat.count} 次 · ${stat.sharePercent}%",
                                        style = AppTextStyles.TabularDigit,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(colors.bgTertiary)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction)
                                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                        .background(barColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
