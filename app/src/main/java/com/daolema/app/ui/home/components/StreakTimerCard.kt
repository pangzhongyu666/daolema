package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.R
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.theme.appColors

@Composable
fun StreakTimerCard(
    streak: StreakState,
    challenge: Challenge? = null // 设为可空
) {
    val colors = appColors()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = colors.accentPrimary.copy(alpha = 0.15f)
            ),
        shape = RoundedCornerShape(24.dp),
        color = colors.bgSecondary,
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.bgSecondary,
                            colors.bgTertiary.copy(alpha = 0.4f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = colors.borderDefault.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. 顶部引导语
                Text(
                    text = "距离上次导管已经过去",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 2. 天数展示
                DaysDisplay(days = streak.currentDays)

                Spacer(modifier = Modifier.height(28.dp))

                // 3. 时分秒翻页风格时钟
                TimerBlocksSection(streak = streak)

                // 4. 只有当 challenge 不为空时，才显示挑战进度
                if (challenge != null) {
                    Spacer(modifier = Modifier.height(28.dp))
                    HorizontalDivider(color = colors.borderDefault.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(20.dp))

                    ChallengeProgressSection(
                        streakDays = streak.currentDays,
                        challenge = challenge
                    )
                } else {
                    // 如果没有挑战，底部留一点余白让视觉更平衡
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun DaysDisplay(days: Int) {
    val colors = appColors()
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$days",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 72.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp
            ),
            color = colors.accentPrimary.copy(alpha = glowAlpha + 0.2f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = stringResource(R.string.challenge_days),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 14.dp)
        )
    }
}

@Composable
private fun TimerBlocksSection(streak: StreakState) {
    val hh = streak.currentHours.toString().padStart(2, '0')
    val mm = streak.currentMinutes.toString().padStart(2, '0')
    val ss = streak.currentSeconds.toString().padStart(2, '0')

    val colonTransition = rememberInfiniteTransition(label = "colon")
    val colonAlpha by colonTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "colonAlpha"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TimeBlock(value = hh, label = "HOURS")
        BlinkingColon(alpha = colonAlpha)
        TimeBlock(value = mm, label = "MINS")
        BlinkingColon(alpha = colonAlpha)
        TimeBlock(value = ss, label = "SECS")
    }
}

@Composable
private fun TimeBlock(value: String, label: String) {
    val colors = appColors()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(
                color = colors.bgTertiary.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = colors.borderDefault.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .widthIn(min = 48.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            ),
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = colors.textPrimary.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun BlinkingColon(alpha: Float) {
    val colors = appColors()
    Text(
        text = ":",
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        color = colors.textPrimary.copy(alpha = alpha),
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
private fun ChallengeProgressSection(streakDays: Int, challenge: Challenge) {
    val colors = appColors()
    val progress = (streakDays.toFloat() / challenge.targetDays).coerceIn(0f, 1f)
    val isComplete = progress >= 1f
    val daysLeft = (challenge.targetDays - streakDays).coerceAtLeast(0)
    val accent = if (isComplete) colors.success else colors.accentPrimary

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // 进度条上方的信息（百分比）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "目标进度",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.08.sp,
                color = colors.textMuted
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${(progress * 100).toInt()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isComplete) colors.success else colors.textPrimary,
                )
                Text(
                    text = "%",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 动画进度条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(colors.borderDefault.copy(alpha = 0.4f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .background(accent)
            )
        }

        Spacer(Modifier.height(20.dp))

        // 底部统计数据展示
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FooterStat("$streakDays", "已完成", if (isComplete) colors.success else colors.textPrimary)
            Box(Modifier.width(1.dp).height(24.dp).background(colors.borderDefault.copy(alpha = 0.5f)))
            FooterStat("$daysLeft", "剩余天", if (daysLeft == 0) colors.success else colors.textPrimary)
            Box(Modifier.width(1.dp).height(24.dp).background(colors.borderDefault.copy(alpha = 0.5f)))
            FooterStat("${challenge.targetDays}", "目标天", colors.textPrimary)
        }
    }
}

@Composable
private fun FooterStat(value: String, label: String, valueColor: Color) {
    val colors = appColors()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            color = colors.textMuted
        )
    }
}