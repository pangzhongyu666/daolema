package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.R
import com.daolema.app.domain.model.StreakState

// ───────────────────────────────────────────────
//  Design tokens (align with your theme file as needed)
// ───────────────────────────────────────────────
private val AccentBlue     = Color(0xFF4F8EF7)
private val AccentBlueDim  = Color(0x294F8EF7)   // 16 % alpha
private val GreenAlive     = Color(0xFF4ADE80)
private val SurfaceCard    = Color(0xFF1E1E26)
private val SurfacePill    = Color(0xFF1A2236)
private val TextPrimary    = Color(0xFFF0F0F5)
private val TextMuted      = Color(0xFF7C7C9A)
private val DividerColor   = Color(0x264F8EF7)    // 15 % alpha
private val TopEdgeGlow    = Brush.horizontalGradient(
    listOf(Color.Transparent, Color(0x664F8EF7), Color.Transparent)
)

// ───────────────────────────────────────────────
//  Main card
// ───────────────────────────────────────────────
@Composable
fun StreakTimerCard(streak: StreakState) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        tonalElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top edge glow line
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(1.dp)
                        .background(TopEdgeGlow)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(Modifier.height(10.dp))

                // Section label
                Text(
                    text = stringResource(R.string.home_timer_title),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.12.sp
                    ),
                    color = TextMuted
                )

                Spacer(Modifier.height(14.dp))

                // Inner pill
                PillContent(streak = streak)

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

// ───────────────────────────────────────────────
//  Pill: days | divider | label + hh:mm:ss + badge
// ───────────────────────────────────────────────
@Composable
private fun PillContent(streak: StreakState) {
    val hh = streak.currentHours.toString().padStart(2, '0')
    val mm = streak.currentMinutes.toString().padStart(2, '0')
    val ss = streak.currentSeconds.toString().padStart(2, '0')

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfacePill, RoundedCornerShape(14.dp))
            .border(
                width = 1.dp,
                color = AccentBlue.copy(alpha = 0.18f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── Days ──
        DaysDisplay(days = streak.currentDays)

        // ── Thin divider ──
        Spacer(Modifier.width(18.dp))
        Box(
            modifier = Modifier
                .height(52.dp)
                .width(1.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, DividerColor, Color.Transparent)
                    )
                )
        )
        Spacer(Modifier.width(18.dp))

        // ── Time + label ──
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "距离上次导管已经过去",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary.copy(alpha = 0.55f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))

            // hh:mm:ss with blinking colon
            TimerDisplay(hh = hh, mm = mm, ss = ss)

            Spacer(Modifier.height(8.dp))

            // Live badge
            LiveBadge()
        }
    }
}

// ───────────────────────────────────────────────
//  Days display with glow animation
// ───────────────────────────────────────────────
@Composable
private fun DaysDisplay(days: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue  = 0.75f,
        animationSpec = infiniteRepeatable(
            animation    = tween(2800, easing = EaseInOutSine),
            repeatMode   = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(min = 72.dp)
    ) {
        Text(
            text  = "$days",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize   = 48.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 48.sp
            ),
            color = AccentBlue.copy(alpha = glowAlpha + 0.25f)   // 0.65–1.0
        )
        Text(
            text  = stringResource(R.string.challenge_days),
            fontSize   = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.08.sp,
            color = TextPrimary.copy(alpha = 0.6f)
        )
    }
}

// ───────────────────────────────────────────────
//  Timer display with blinking colons
// ───────────────────────────────────────────────
@Composable
private fun TimerDisplay(hh: String, mm: String, ss: String) {
    val colonTransition = rememberInfiniteTransition(label = "colon")
    val colonAlpha by colonTransition.animateFloat(
        initialValue = 0.6f,
        targetValue  = 0.15f,
        animationSpec = infiniteRepeatable(
            animation  = tween(500, easing = LinearEasing),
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
        text  = value,
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize   = 26.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        ),
        color = TextPrimary
    )
}

@Composable
private fun TimerColon(alpha: Float) {
    Text(
        text  = ":",
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize   = 26.sp,
            fontWeight = FontWeight.Light,
            fontFamily = FontFamily.Monospace
        ),
        color = AccentBlue.copy(alpha = alpha)
    )
}

// ───────────────────────────────────────────────
//  Live pulsing badge
// ───────────────────────────────────────────────
@Composable
private fun LiveBadge() {
    val dotTransition = rememberInfiniteTransition(label = "dot")
    val dotScale by dotTransition.animateFloat(
        initialValue = 0.9f,
        targetValue  = 1.35f,
        animationSpec = infiniteRepeatable(
            animation  = tween(900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotScale"
    )

    Row(
        modifier = Modifier
            .background(AccentBlueDim, RoundedCornerShape(20.dp))
            .border(1.dp, AccentBlue.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size((6 * dotScale).dp)
                .clip(CircleShape)
                .background(GreenAlive)
        )
        Text(
            text      = "持续进行中",
            fontSize  = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color     = AccentBlue,
            letterSpacing = 0.06.sp
        )
    }
}

@Suppress("unused")
@Composable
private fun StatBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = Color(0xFF17171C),
                shape = RoundedCornerShape(10.dp)
            )
            .border(1.dp, Color.White.copy(0.05f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text  = label,
            fontSize   = 10.sp,
            fontWeight = FontWeight.Bold,
            color      = TextMuted,
            letterSpacing = 0.1.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text  = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize   = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.Monospace
            ),
            color = valueColor
        )
    }
}