package com.daolema.app.ui.home.components

import androidx.compose.ui.res.stringResource
import com.daolema.app.R

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.theme.*
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StreakTimerCard(streak: StreakState) {
    val infiniteTransition = rememberInfiniteTransition(label = "anim")

    // 呼吸脉冲 - 更细腻的幅度
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // 外层光晕旋转
    val glowRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // 内层光晕反向旋转，形成双层动态感
    val innerGlowRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerRotation"
    )

    // 粒子漂浮偏移
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(360.dp),
        contentAlignment = Alignment.Center
    ) {
        // ── 第一层：最外层大范围漫射光晕 ──
        Box(
            modifier = Modifier
                .size(340.dp)
                .graphicsLayer {
                    scaleX = pulseScale * 1.05f
                    scaleY = pulseScale * 1.05f
                }
                .blur(60.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            RoyalPurple.copy(alpha = 0.25f),
                            ElectricBlue.copy(alpha = 0.15f),
                            Color.Transparent
                        ),
                        radius = 500f
                    ),
                    shape = CircleShape
                )
        )

        // ── 第二层：旋转彩虹光环 ──
        Box(
            modifier = Modifier
                .size(295.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    rotationZ = glowRotation
                }
                .blur(28.dp)
                .background(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            RoyalPurple.copy(alpha = 0.5f),
                            ElectricBlue.copy(alpha = 0.4f),
                            NeonCyan.copy(alpha = 0.55f),
                            CyberPink.copy(alpha = 0.4f),
                            RoyalPurple.copy(alpha = 0.5f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        // ── 第三层：内层反向旋转补光 ──
        Box(
            modifier = Modifier
                .size(240.dp)
                .graphicsLayer { rotationZ = innerGlowRotation }
                .blur(20.dp)
                .background(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.2f),
                            Color.Transparent,
                            CyberPink.copy(alpha = 0.2f),
                            Color.Transparent,
                            NeonCyan.copy(alpha = 0.2f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        // ── 第四层：深色毛玻璃背景球 ──
        Box(
            modifier = Modifier
                .size(272.dp)
                .background(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to SurfaceElevated.copy(alpha = 0.55f),
                            0.5f to SurfaceDark.copy(alpha = 0.75f),
                            1.0f to NightBlack.copy(alpha = 0.92f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        // ── 第五层：内部光晕微光（悬浮感）──
        Box(
            modifier = Modifier
                .size(220.dp)
                .graphicsLayer { translationY = floatOffset * 0.5f }
                .blur(30.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricBlue.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // ── 进度环 ──
        CircularTimer(
            modifier = Modifier.size(264.dp),
            progress = (streak.currentSeconds % 60) / 60f
        )

        // ── 刻度装饰环 ──
        TickMarksRing(
            modifier = Modifier.size(264.dp),
            currentSeconds = streak.currentSeconds % 60
        )

        // ── 内容区 ──
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer { translationY = floatOffset * 0.3f }
        ) {
            // 标签
            Text(
                stringResource(R.string.home_timer_title),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = NeonCyan.copy(alpha = 0.7f),
            )

            Spacer(Modifier.height(4.dp))

            // 天数大数字 - 渐变 + 微阴影
            Box(contentAlignment = Alignment.Center) {
                // 数字发光投影
                Text(
                    text = "${streak.currentDays}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 86.sp,
                        fontWeight = FontWeight.Black,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.25f),
                                AccentGradientStart.copy(alpha = 0.2f),
                                CyberPink.copy(alpha = 0.25f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .blur(8.dp)
                        .graphicsLayer { translationY = 4f }
                )
                // 实际数字
                Text(
                    text = "${streak.currentDays}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 86.sp,
                        fontWeight = FontWeight.Black,
                        brush = Brush.linearGradient(
                            colors = listOf(NeonCyan, AccentGradientStart, CyberPink)
                        )
                    )
                )
            }

            Text(
                text = stringResource(R.string.challenge_days),
                style = MaterialTheme.typography.titleMedium.copy(
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                color = TextSecondary.copy(alpha = 0.85f),
            )

            Spacer(Modifier.height(18.dp))

            // ── 时间胶囊 ──
            TimeCapsule(
                hours = streak.currentHours,
                minutes = streak.currentMinutes,
                seconds = streak.currentSeconds
            )
        }
    }
}

// ── 圆形进度条 ──
@Composable
private fun CircularTimer(
    modifier: Modifier = Modifier,
    progress: Float
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(400, easing = LinearOutSlowInEasing),
        label = "progress"
    )

    Canvas(modifier = modifier) {
        val strokeWidth = 7.dp.toPx()
        val glowStrokeWidth = 18.dp.toPx()
        val radius = size.minDimension / 2f - strokeWidth / 2f

        // 轨道底色
        drawCircle(
            color = SurfaceElevated.copy(alpha = 0.35f),
            radius = radius,
            style = Stroke(width = strokeWidth)
        )

        if (animatedProgress > 0.005f) {
            val sweepAngle = 360f * animatedProgress

            // 外层发光（宽描边，低透明）
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        RoyalPurple.copy(alpha = 0f),
                        ElectricBlue.copy(alpha = 0.3f),
                        NeonCyan.copy(alpha = 0.5f),
                        CyberPink.copy(alpha = 0.3f),
                        RoyalPurple.copy(alpha = 0f)
                    )
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = glowStrokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(glowStrokeWidth / 2f, glowStrokeWidth / 2f),
                size = Size(size.width - glowStrokeWidth, size.height - glowStrokeWidth)
            )

            // 主进度条
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        RoyalPurple.copy(alpha = 0.3f),
                        ElectricBlue,
                        NeonCyan,
                        CyberPink,
                        RoyalPurple.copy(alpha = 0.3f)
                    )
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                size = Size(size.width - strokeWidth, size.height - strokeWidth)
            )

            // 端点光晕 + 核心点
            val angle = (sweepAngle - 90f) * (Math.PI / 180.0)
            val cx = center.x + radius * cos(angle).toFloat()
            val cy = center.y + radius * sin(angle).toFloat()

            drawCircle(color = NeonCyan.copy(alpha = 0.15f), radius = 22.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = NeonCyan.copy(alpha = 0.35f), radius = 12.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = NeonCyan.copy(alpha = 0.9f), radius = 5.dp.toPx(),  center = Offset(cx, cy))
            drawCircle(color = Color.White,                  radius = 2.5.dp.toPx(), center = Offset(cx, cy))
        }
    }
}

// ── 刻度装饰 ──
@Composable
private fun TickMarksRing(
    modifier: Modifier = Modifier,
    currentSeconds: Int
) {
    Canvas(modifier = modifier) {
        val totalTicks = 60
        val outerRadius = size.minDimension / 2f
        val majorTickLen = 10.dp.toPx()
        val minorTickLen = 5.dp.toPx()
        val tickStroke = 1.2.dp.toPx()

        for (i in 0 until totalTicks) {
            val angleDeg = (i * 360f / totalTicks) - 90f
            val angleRad = angleDeg * (Math.PI / 180.0)
            val isMajor = i % 5 == 0
            val tickLen = if (isMajor) majorTickLen else minorTickLen
            val isPast = i <= currentSeconds
            val alpha = when {
                isPast && isMajor -> 0.9f
                isPast -> 0.55f
                isMajor -> 0.3f
                else -> 0.12f
            }
            val color = if (isPast) NeonCyan.copy(alpha = alpha) else TextSecondary.copy(alpha = alpha)

            val startX = center.x + (outerRadius - 4.dp.toPx()) * cos(angleRad).toFloat()
            val startY = center.y + (outerRadius - 4.dp.toPx()) * sin(angleRad).toFloat()
            val endX   = center.x + (outerRadius - 4.dp.toPx() - tickLen) * cos(angleRad).toFloat()
            val endY   = center.y + (outerRadius - 4.dp.toPx() - tickLen) * sin(angleRad).toFloat()

            drawLine(
                color = color,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = if (isMajor) tickStroke * 1.6f else tickStroke,
                cap = StrokeCap.Round
            )
        }
    }
}

// ── 时间胶囊组件 ──
@Composable
private fun TimeCapsule(hours: Int, minutes: Int, seconds: Int) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        SurfaceLight.copy(alpha = 0.18f),
                        SurfaceLight.copy(alpha = 0.08f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            // 边框模拟
            .drawBehind {
                val strokeW = 1.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.35f),
                            CyberPink.copy(alpha = 0.2f),
                            NeonCyan.copy(alpha = 0.1f)
                        )
                    ),
                    style = Stroke(width = strokeW),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx())
                )
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeUnit(value = hours,   label = "H")
            ColonSeparator()
            TimeUnit(value = minutes, label = "M")
            ColonSeparator()
            TimeUnit(value = seconds, label = "S")
        }
    }
}

@Composable
private fun ColonSeparator() {
    val infiniteTransition = rememberInfiniteTransition(label = "colon")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )
    Text(
        ":",
        color = NeonCyan.copy(alpha = alpha),
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        modifier = Modifier.padding(horizontal = 2.dp)
    )
}

@Composable
private fun TimeUnit(value: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(36.dp)
    ) {
        Text(
            text = "%02d".format(value),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp
            ),
            color = TextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                letterSpacing = 1.sp
            ),
            color = NeonCyan.copy(alpha = 0.5f)
        )
    }
}