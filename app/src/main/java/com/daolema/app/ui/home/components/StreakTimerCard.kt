package com.daolema.app.ui.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun StreakTimerCard(
    streak: StreakState,
    challenge: Challenge?,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    
    AppCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg),
        elevation = DesignTokens.Elevation.lg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.xxl)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(colors.accentPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(DesignTokens.IconSize.lg),
                        tint = colors.accentPrimary
                    )
                }
                Spacer(Modifier.width(DesignTokens.Spacing.lg))
                Text(
                    text = "距离上次导管",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary,
                    letterSpacing = 0.2.sp
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                TimeDigit(value = streak.currentDays, label = "天", isLarge = true)
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                TimeSeparator()
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                TimeDigit(value = streak.currentHours, label = "时")
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                TimeSeparator()
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                TimeDigit(value = streak.currentMinutes, label = "分")
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                TimeSeparator()
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                TimeDigit(value = streak.currentSeconds, label = "秒")
            }

            challenge?.let { chall ->
                Spacer(Modifier.height(DesignTokens.Spacing.xxl))
                HorizontalDivider(
                    color = colors.borderDefault.copy(alpha = 0.4f),
                    thickness = 0.5.dp
                )
                Spacer(Modifier.height(DesignTokens.Spacing.lg))
                
                ChallengeProgressSection(challenge = chall)
            }
        }
    }
}

@Composable
private fun TimeDigit(
    value: Int,
    label: String,
    isLarge: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val animatedValue by animateIntAsState(
        targetValue = value,
        animationSpec = tween(300, easing = EaseOutCubic),
        label = "digit_value"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format("%02d", animatedValue),
            fontSize = if (isLarge) 42.sp else 28.sp,
            fontWeight = FontWeight.Black,
            color = if (isLarge) colors.textPrimary else colors.textSecondary,
            letterSpacing = (-1).sp,
            style = androidx.compose.ui.text.TextStyle(
                brush = if (isLarge) colors.primaryGradient else null
            )
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMuted,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun TimeSeparator(
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "separator_alpha"
    )

    Text(
        text = ":",
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        color = colors.accentPrimary.copy(alpha = alpha),
        modifier = modifier.padding(bottom = 16.dp)
    )
}

@Composable
private fun ChallengeProgressSection(
    challenge: Challenge,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    
    val elapsedDays = ((System.currentTimeMillis() - challenge.startTime) / (1000 * 60 * 60 * 24)).toInt()
    val progress = (elapsedDays.toFloat() / challenge.targetDays.toFloat()).coerceIn(0f, 1f)
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800, easing = EaseOutCubic),
        label = "progress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Flag,
                    contentDescription = null,
                    modifier = Modifier.size(DesignTokens.IconSize.sm),
                    tint = colors.accentSecondary
                )
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                Text(
                    text = "${challenge.targetDays}天戒色",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    letterSpacing = 0.2.sp
                )
            }
            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.accentSecondary,
                letterSpacing = 0.3.sp
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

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
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                    .background(brush = colors.accentGradient)
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.sm))

        Text(
            text = "已坚持 $elapsedDays 天",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMuted,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
private fun AppCard(
    modifier: Modifier = Modifier,
    elevation: Dp = DesignTokens.Elevation.sm,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()
    
    Column(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(DesignTokens.Radius.xl),
                spotColor = colors.accentPrimary.copy(alpha = 0.06f)
            )
            .clip(RoundedCornerShape(DesignTokens.Radius.xl))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.borderDefault.copy(alpha = 0.5f),
                        colors.borderSubtle.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.xl)
            ),
        content = content
    )
}
