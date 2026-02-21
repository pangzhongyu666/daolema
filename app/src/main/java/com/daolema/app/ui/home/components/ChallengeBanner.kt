package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.R
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.ui.theme.AppColors

private data class Milestone(val day: Int)
private fun milestonesFor(target: Int): List<Milestone> = when {
    target <= 14 -> listOf(7, target)
    target <= 30 -> listOf(7, 14, 21, target)
    target <= 60 -> listOf(7, 30, target / 2, target).distinct()
    else -> listOf(7, 30, 60, target)
}.map { Milestone(it) }

@Composable
fun ChallengeBanner(challenge: Challenge, streakDays: Int) {
    val progress = (streakDays.toFloat() / challenge.targetDays).coerceIn(0f, 1f)
    val isComplete = progress >= 1f
    val daysLeft = (challenge.targetDays - streakDays).coerceAtLeast(0)
    val milestones = milestonesFor(challenge.targetDays)
    val accent = if (isComplete) AppColors.Success else AppColors.AccentPrimary

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.BgSecondary)
            .border(1.dp, AppColors.BorderDefault, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(bottom = 7.dp)
                    ) {
                        Box(Modifier.size(5.dp).background(accent, CircleShape))
                        Text(
                            text = if (isComplete) "已完成" else stringResource(R.string.challenge_active),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.1.sp,
                            color = accent
                        )
                    }
                    Text(
                        text = stringResource(R.string.challenge_target_days, challenge.targetDays),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.TextPrimary,
                        letterSpacing = (-0.01).sp
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${(progress * 100).toInt()}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isComplete) AppColors.Success else AppColors.TextPrimary,
                            lineHeight = 38.sp
                        )
                        Text(
                            text = "%",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 16.sp,
                            color = AppColors.TextMuted
                        )
                    }
                    Text(
                        text = "完成度",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.05.sp,
                        color = AppColors.TextMuted
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                milestones.forEach { ms ->
                    val done = streakDays >= ms.day
                    val active = !done && milestones.firstOrNull { streakDays < it.day } == ms
                    val bg = when { done -> AppColors.Success.copy(.10f); active -> AppColors.AccentPrimary.copy(.10f); else -> Color.White.copy(.03f) }
                    val bdr = when { done -> AppColors.Success.copy(.22f); active -> AppColors.AccentPrimary.copy(.22f); else -> AppColors.BorderDefault }
                    val txtColor = when { done -> AppColors.Success; active -> AppColors.AccentPrimary; else -> AppColors.TextMuted }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(26.dp)
                            .background(bg, RoundedCornerShape(7.dp))
                            .border(1.dp, bdr, RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (done) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp),
                                    tint = txtColor
                                )
                            } else if (active) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp),
                                    tint = txtColor
                                )
                            }
                            Text(
                                "${ms.day}天",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = txtColor
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "进度",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.08.sp,
                    color = AppColors.TextMuted
                )
                Text(
                    "$streakDays / ${challenge.targetDays} 天",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = AppColors.TextSecondary
                )
            }

            Spacer(Modifier.height(7.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(.07f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .background(accent)
                )
            }

            Spacer(Modifier.height(14.dp))

            HorizontalDivider(color = AppColors.BorderDefault)
            Spacer(Modifier.height(13.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FooterStat("$streakDays", "已完成", if (isComplete) AppColors.Success else AppColors.TextPrimary)
                Box(Modifier.width(1.dp).height(28.dp).background(AppColors.BorderDefault))
                FooterStat("$daysLeft", "剩余天", if (daysLeft == 0) AppColors.Success else AppColors.TextPrimary)
                Box(Modifier.width(1.dp).height(28.dp).background(AppColors.BorderDefault))
                FooterStat("${challenge.targetDays}", "目标天", AppColors.TextPrimary)
            }
        }
    }
}

@Composable
private fun FooterStat(value: String, label: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
        Text(
            text = label.uppercase(),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.08.sp,
            color = AppColors.TextMuted
        )
    }
}
