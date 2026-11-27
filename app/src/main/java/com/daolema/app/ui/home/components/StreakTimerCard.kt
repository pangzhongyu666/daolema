package com.daolema.app.ui.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.PulsingDot
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.Locale

@Composable
fun StreakTimerCard(
    streak: StreakState,
    challenge: Challenge?,
    visualMode: String = "ring",
    totalRootDays: Int = 0,
    onToggleVisualMode: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = appColors()

    // 呼吸式进度环：表示当天 24 小时进度，或无记录时的静态微弱环
    val dayProgress = if (streak.isActive) {
        ((streak.totalSeconds % 86400L).toFloat() / 86400f).coerceIn(0.02f, 1f)
    } else {
        0f
    }
    val animatedSweep by animateFloatAsState(
        targetValue = dayProgress * 360f,
        animationSpec = AppMotion.gentleSpring(),
        label = "day_ring_sweep"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "ring_breath")
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ring_breath_alpha"
    )

    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg),
        elevation = DesignTokens.Elevation.md,
        cornerRadius = DesignTokens.Radius.xl
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.Spacing.xl, vertical = DesignTokens.Spacing.xl)
        ) {
            // 顶部状态行：左侧小呼吸点 + 文案，右侧历史最长徽标
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (streak.isActive) {
                        PulsingDot(color = colors.accentPrimary)
                    } else {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colors.textDisabled)
                        )
                    }
                    Text(
                        text = if (streak.isActive) "已平稳坚持" else "等待首次记录",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (streak.longestDays > 0) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                .background(colors.bgTertiary)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "最长 ${streak.longestDays} 天",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.Radius.full))
                            .background(colors.accentPrimary.copy(alpha = 0.12f))
                            .clickable(onClick = onToggleVisualMode)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (visualMode == "bamboo") Icons.Rounded.DonutLarge else Icons.Rounded.Spa,
                            contentDescription = "切换视觉模式",
                            modifier = Modifier.size(13.dp),
                            tint = colors.accentPrimary
                        )
                        Text(
                            text = if (visualMode == "bamboo") "数字环" else "青竹",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.accentPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(DesignTokens.Spacing.xl))

            // 居中主视觉：支持「呼吸数字环」与「心境青竹」平滑切换
            AnimatedContent(
                targetState = visualMode == "bamboo",
                transitionSpec = {
                    fadeIn(AppMotion.quickFade(220)).togetherWith(fadeOut(AppMotion.quickFade(160)))
                },
                label = "home_visual_mode"
            ) { isBamboo ->
                if (isBamboo) {
                    MindBambooVisual(
                        streak = streak,
                        totalRootDays = totalRootDays
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.size(176.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 6.dp.toPx()
                                // 底轨
                                drawArc(
                                    color = colors.bgTertiary,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                // 柔和呼吸光晕外圈
                                if (streak.isActive) {
                                    drawArc(
                                        color = colors.accentPrimary.copy(alpha = ringAlpha * 0.35f),
                                        startAngle = -90f,
                                        sweepAngle = animatedSweep,
                                        useCenter = false,
                                        style = Stroke(width = strokePx * 1.9f, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = colors.accentPrimary,
                                        startAngle = -90f,
                                        sweepAngle = animatedSweep,
                                        useCenter = false,
                                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    RollingNumber(
                                        value = streak.currentDays,
                                        fontSize = 52,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "天",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textSecondary,
                                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                // 精确时分秒胶囊
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                        .background(colors.bgTertiary.copy(alpha = 0.85f))
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    SmallTimeUnit(value = streak.currentHours, suffix = "时")
                                    Text(":", fontSize = 12.sp, color = colors.textMuted)
                                    SmallTimeUnit(value = streak.currentMinutes, suffix = "分")
                                    Text(":", fontSize = 12.sp, color = colors.textMuted)
                                    SmallTimeUnit(value = streak.currentSeconds, suffix = "秒", highlight = streak.isActive)
                                }
                            }
                        }
                    }
                }
            }

            challenge?.let { chall ->
                Spacer(Modifier.height(DesignTokens.Spacing.xl))
                HorizontalDivider(color = colors.borderSubtle, thickness = 1.dp)
                Spacer(Modifier.height(DesignTokens.Spacing.lg))
                ChallengeProgressSection(
                    challenge = chall,
                    currentStreakDays = streak.currentDays
                )
            }
        }
    }
}

@Composable
private fun RollingNumber(
    value: Int,
    fontSize: Int,
    color: androidx.compose.ui.graphics.Color
) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            if (targetState > initialState) {
                (slideInVertically { it / 2 } + fadeIn(AppMotion.quickFade(180)))
                    .togetherWith(slideOutVertically { -it / 2 } + fadeOut(AppMotion.quickFade(120)))
            } else {
                (slideInVertically { -it / 2 } + fadeIn(AppMotion.quickFade(180)))
                    .togetherWith(slideOutVertically { it / 2 } + fadeOut(AppMotion.quickFade(120)))
            }
        },
        label = "rolling_number"
    ) { num ->
        Text(
            text = num.toString(),
            style = AppTextStyles.TabularDigit,
            fontSize = fontSize.sp,
            color = color,
            letterSpacing = (-1.5).sp,
            lineHeight = (fontSize + 4).sp
        )
    }
}

@Composable
private fun SmallTimeUnit(
    value: Int,
    suffix: String,
    highlight: Boolean = false
) {
    val colors = appColors()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = String.format(Locale.getDefault(), "%02d", value),
            style = AppTextStyles.TabularDigit,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (highlight) colors.accentPrimary else colors.textPrimary
        )
        Text(
            text = suffix,
            fontSize = 10.sp,
            color = colors.textMuted,
            modifier = Modifier.padding(start = 1.dp)
        )
    }
}

@Composable
private fun ChallengeProgressSection(
    challenge: Challenge,
    currentStreakDays: Int,
    modifier: Modifier = Modifier
) {
    val colors = appColors()

    val elapsedDays = ((System.currentTimeMillis() - challenge.startTime) / 86_400_000L).toInt()
    val effectiveDays = minOf(elapsedDays, currentStreakDays).coerceAtLeast(0)
    val progress = (effectiveDays.toFloat() / challenge.targetDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = AppMotion.gentleSpring(),
        label = "challenge_progress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colors.accentSecondary
                )
                Text(
                    text = "${challenge.targetDays} 天挑战",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }
            Text(
                text = "$effectiveDays / ${challenge.targetDays} 天 · ${(animatedProgress * 100).toInt()}%",
                style = AppTextStyles.TabularDigit,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = colors.accentSecondary
            )
        }

        Spacer(Modifier.height(10.dp))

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
                    .fillMaxWidth(animatedProgress.coerceAtLeast(if (effectiveDays > 0) 0.03f else 0f))
                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                    .background(colors.accentSecondary)
            )
        }
    }
}
