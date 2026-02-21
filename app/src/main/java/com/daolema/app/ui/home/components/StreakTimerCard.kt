package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.R
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.components.PulsingDot
import com.daolema.app.ui.theme.AppColors

@Composable
fun StreakTimerCard(streak: StreakState) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        color = AppColors.BgSecondary,
        tonalElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = AppColors.BorderDefault,
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, AppColors.AccentPrimary.copy(alpha = 0.4f), Color.Transparent)
                            )
                        )
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.home_timer_title),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.12.sp
                    ),
                    color = AppColors.TextMuted
                )

                Spacer(Modifier.height(14.dp))

                PillContent(streak = streak)

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun PillContent(streak: StreakState) {
    val hh = streak.currentHours.toString().padStart(2, '0')
    val mm = streak.currentMinutes.toString().padStart(2, '0')
    val ss = streak.currentSeconds.toString().padStart(2, '0')

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.BgTertiary, RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = AppColors.AccentPrimary.copy(alpha = 0.18f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DaysDisplay(days = streak.currentDays)

        Spacer(Modifier.width(18.dp))
        Box(
            modifier = Modifier
                .height(52.dp)
                .width(1.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, AppColors.AccentPrimary.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
        )
        Spacer(Modifier.width(18.dp))

        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "距离上次导管已经过去",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = AppColors.TextPrimary.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))

            TimerDisplay(hh = hh, mm = mm, ss = ss)

            Spacer(Modifier.height(8.dp))

            LiveBadge()
        }
    }
}

@Composable
private fun DaysDisplay(days: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(min = 72.dp)
    ) {
        Text(
            text = "$days",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 48.sp
            ),
            color = AppColors.AccentPrimary.copy(alpha = glowAlpha + 0.25f)
        )
        Text(
            text = stringResource(R.string.challenge_days),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.08.sp,
            color = AppColors.TextPrimary.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun TimerDisplay(hh: String, mm: String, ss: String) {
    val colonTransition = rememberInfiniteTransition(label = "colon")
    val colonAlpha by colonTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "colonAlpha"
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        TimerSegment(hh)
        TimerColon(colonAlpha)
        TimerSegment(mm)
        TimerColon(colonAlpha)
        TimerSegment(ss)
    }
}

@Composable
private fun TimerSegment(value: String) {
    Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        ),
        color = AppColors.TextPrimary
    )
}

@Composable
private fun TimerColon(alpha: Float) {
    Text(
        text = ":",
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize = 26.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Monospace
        ),
        color = AppColors.AccentPrimary.copy(alpha = alpha)
    )
}

@Composable
private fun LiveBadge() {
    Row(
        modifier = Modifier
            .background(AppColors.AccentPrimary.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
            .border(1.dp, AppColors.AccentPrimary.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        PulsingDot(color = AppColors.Success)
        Text(
            text = "持续进行中",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.AccentPrimary,
            letterSpacing = 0.06.sp
        )
    }
}
