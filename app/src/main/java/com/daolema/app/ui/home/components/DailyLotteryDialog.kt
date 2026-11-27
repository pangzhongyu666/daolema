package com.daolema.app.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.daolema.app.domain.engine.LotteryOdds
import com.daolema.app.domain.engine.SavedDailyLottery
import com.daolema.app.ui.components.AppPrimaryButton
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

/**
 * 东方雅韵比例转盘抽签弹窗：
 * - 转盘扇区面积与真实概率（10%–50%）严格等比；
 * - 真实物理惯性旋转（先加速后缓停）、边界回弹感、逐刻度触觉反馈与指针微颤；
 * - 落盘位置与抽签结果严格对齐，每日锁定一次。
 */
@Composable
fun DailyLotteryDialog(
    odds: LotteryOdds,
    todayResult: SavedDailyLottery?,
    isStealthMode: Boolean,
    onDraw: () -> SavedDailyLottery,
    onGoRecord: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val allowPercent = (todayResult?.chancePercent ?: odds.allowChancePercent).coerceIn(10, 50)
    val abstainPercent = 100 - allowPercent
    val allowSweepDeg = allowPercent * 3.6f

    // 若打开弹窗时当日已抽过，转盘直接停在对应扇区的安全中心位置；未抽过则置于对称静息角
    val initialAngle = remember(todayResult?.dateKey) {
        if (todayResult == null) {
            -allowSweepDeg / 2f
        } else if (todayResult.isAllowed) {
            (-allowSweepDeg / 2f)
        } else {
            -(allowSweepDeg + (360f - allowSweepDeg) / 2f)
        }
    }

    val wheelRotation = remember { Animatable(initialAngle) }
    val pointerBounce = remember { Animatable(0f) }

    // 区分“旋转中”与“结果已正式揭晓”：旋转期间即使 ViewModel 已写入 todayResult，界面仍等转盘停稳后再揭晓结果
    var isSpinning by remember { mutableStateOf(false) }
    var revealedResult by remember { mutableStateOf(todayResult) }

    // 如果弹窗打开时当日已有锁定结果，同步显示
    LaunchedEffect(todayResult) {
        if (!isSpinning && todayResult != null) {
            revealedResult = todayResult
        }
    }

    // 指针轻微呼吸（待抽态）
    val idleTransition = rememberInfiniteTransition(label = "wheel_idle_glow")
    val idleGlowAlpha by idleTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wheel_idle_alpha"
    )

    val allowColor = colors.accentSecondary
    val abstainColor = colors.accentPrimary

    val allowShortLabel = if (isStealthMode) "宜随心" else "宜放行"
    val abstainShortLabel = "宜静心"

    val chanceSummary = remember(odds) {
        buildString {
            when {
                odds.todayCount > 0 -> append("今日已记录 · 保底 10%")
                odds.daysSinceLast == null -> append("尚无记录 · 满额 50%")
                else -> append("近 7 日 ${odds.recent7DaysCount} 次 · 距上次 ${odds.daysSinceLast} 天")
            }
            if (odds.challengeAdjusted && odds.goalLimitAdjusted) {
                append(" · 挑战与目标微调")
            } else if (odds.challengeAdjusted) {
                append(" · 挑战微调")
            } else if (odds.goalLimitAdjusted) {
                append(" · 目标上限微调")
            }
        }
    }

    fun startSpin() {
        if (isSpinning || revealedResult != null) return
        isSpinning = true
        val result = onDraw()
        val finalAllowSweep = result.chancePercent.coerceIn(10, 50) * 3.6f

        scope.launch {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            // 选定最终停在对应扇区内的安全角度（避开分界线 ±7° 内，避免视觉歧义）
            val margin = 7f
            val localAngleOnWheel = if (result.isAllowed) {
                val safeRange = (finalAllowSweep - margin * 2f).coerceAtLeast(4f)
                margin + Random.nextFloat() * safeRange
            } else {
                val abstainSweep = 360f - finalAllowSweep
                val safeRange = (abstainSweep - margin * 2f).coerceAtLeast(10f)
                finalAllowSweep + margin + Random.nextFloat() * safeRange
            }

            // 指针在正上方（-90°），转盘的 0° 也绘制在正上方，顺时针旋转 R 后，指针指向转盘上的角度为 (-R mod 360)
            // 因此要让指针指向 localAngleOnWheel，需满足 (targetRotation mod 360) == (360 - localAngleOnWheel) mod 360
            val desiredMod = ((360f - localAngleOnWheel) % 360f + 360f) % 360f
            val currentAngle = wheelRotation.value
            val currentMod = ((currentAngle % 360f) + 360f) % 360f
            val deltaToTarget = ((desiredMod - currentMod) + 360f) % 360f
            val extraTurns = (5 + Random.nextInt(3)) * 360f // 5~7 圈
            val targetAngle = currentAngle + extraTurns + deltaToTarget

            // 每越过 30°（一个刻度钉）触发一次拨片抖动和轻震动
            var lastTickIndex = floor(currentAngle / 30f).toInt()
            var lastHapticTime = 0L

            wheelRotation.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(
                    durationMillis = 3600,
                    easing = CubicBezierEasing(0.12f, 0.85f, 0.16f, 1.0f)
                )
            ) {
                val tickIndex = floor(value / 30f).toInt()
                if (tickIndex != lastTickIndex) {
                    lastTickIndex = tickIndex
                    val now = System.currentTimeMillis()
                    if (now - lastHapticTime >= 55L) {
                        lastHapticTime = now
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    launch {
                        pointerBounce.snapTo(-14f)
                        pointerBounce.animateTo(0f, tween(95))
                    }
                }
            }

            delay(140)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            revealedResult = result
            isSpinning = false
        }
    }

    Dialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(DesignTokens.Radius.xl))
                .background(colors.bgSecondary)
                .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.xl))
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 顶栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "今日一签",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = chanceSummary,
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
                IconButton(
                    onClick = { if (!isSpinning) onDismiss() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        modifier = Modifier.size(18.dp),
                        tint = colors.textMuted
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 扇区比例图例
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DesignTokens.Radius.md))
                    .background(colors.bgTertiary.copy(alpha = 0.72f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(
                    color = allowColor,
                    label = allowShortLabel,
                    percent = allowPercent
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(16.dp)
                        .background(colors.borderDefault)
                )
                LegendChip(
                    color = abstainColor,
                    label = abstainShortLabel,
                    percent = abstainPercent
                )
            }

            Spacer(Modifier.height(16.dp))

            // 核心比例轮盘
            val wheelSize = 236.dp
            Box(
                modifier = Modifier.size(wheelSize + 18.dp),
                contentAlignment = Alignment.Center
            ) {
                FortuneWheelCanvas(
                    modifier = Modifier.size(wheelSize),
                    rotationDeg = wheelRotation.value,
                    allowSweepDeg = allowSweepDeg,
                    allowColor = allowColor,
                    abstainColor = abstainColor,
                    surfaceColor = colors.bgSecondary,
                    rimColor = colors.bgElevated,
                    borderColor = colors.borderDefault,
                    glowAlpha = if (revealedResult == null && !isSpinning) idleGlowAlpha else 0.12f,
                    isDark = colors.isDark
                )

                // 顶部固定指针（随刻度经过轻微拨动回弹）
                WheelPointer(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-2).dp),
                    bounceDeg = pointerBounce.value,
                    pointerColor = if (revealedResult?.isAllowed == true) allowColor else colors.textPrimary,
                    accentDot = colors.bgSecondary
                )

                // 轮盘中央印章按钮（点击也可直接转动）
                val centerAccent = when {
                    revealedResult == null -> colors.accentPrimary
                    revealedResult!!.isAllowed -> allowColor
                    else -> abstainColor
                }
                val canTapCenter = !isSpinning && revealedResult == null
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.bgSecondary)
                        .border(2.5.dp, centerAccent.copy(alpha = 0.85f), CircleShape)
                        .then(
                            if (canTapCenter) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = ::startSpin
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isSpinning -> {
                            Text(
                                text = "转",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary
                            )
                        }
                        revealedResult == null -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "起签",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accentPrimary
                                )
                            }
                        }
                        else -> {
                            Icon(
                                imageVector = if (revealedResult!!.isAllowed) Icons.Rounded.WbSunny else Icons.Rounded.Spa,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                                tint = centerAccent
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 结果揭晓卡片 / 待抽提示
            AnimatedVisibility(
                visible = revealedResult != null,
                enter = fadeIn(AppMotion.quickFade(260)) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.quickFade(140))
            ) {
                revealedResult?.let { result ->
                    val accent = if (result.isAllowed) allowColor else abstainColor
                    val headline = when {
                        isStealthMode && result.isAllowed -> "宜随心"
                        isStealthMode -> "宜静心"
                        result.isAllowed -> "宜放行（可导）"
                        else -> "宜静心（不导）"
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
                            .background(accent.copy(alpha = if (colors.isDark) 0.14f else 0.09f))
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(DesignTokens.Radius.lg))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = headline,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = result.quote,
                            fontSize = 13.sp,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "今日已锁定 · 明日零点重置",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }

            if (revealedResult == null) {
                Text(
                    text = if (isSpinning) "轮盘转动中，静候落定…" else "扇区与真实概率等比 · 每日仅限一次",
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(16.dp))

            // 底部按钮区
            when {
                revealedResult == null -> {
                    AppPrimaryButton(
                        text = if (isSpinning) "转动中…" else "转动轮盘",
                        enabled = !isSpinning,
                        onClick = ::startSpin,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                revealedResult!!.isAllowed -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(DesignTokens.ButtonHeight.md),
                            shape = RoundedCornerShape(DesignTokens.Radius.lg)
                        ) {
                            Text("知道了", color = colors.textSecondary, fontWeight = FontWeight.Medium)
                        }
                        Button(
                            onClick = {
                                onDismiss()
                                onGoRecord()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(DesignTokens.ButtonHeight.md),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(DesignTokens.Radius.lg)
                        ) {
                            Text("去记录", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                else -> {
                    AppPrimaryButton(
                        text = "收下签文",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendChip(
    color: Color,
    label: String,
    percent: Int
) {
    val colors = appColors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = colors.textSecondary,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "${percent}%",
            style = AppTextStyles.TabularDigit,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun FortuneWheelCanvas(
    modifier: Modifier,
    rotationDeg: Float,
    allowSweepDeg: Float,
    allowColor: Color,
    abstainColor: Color,
    surfaceColor: Color,
    rimColor: Color,
    borderColor: Color,
    glowAlpha: Float,
    isDark: Boolean
) {
    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // 外围呼吸柔光晕
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    abstainColor.copy(alpha = glowAlpha * 0.22f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.06f
            ),
            radius = radius * 1.06f,
            center = center
        )

        // 外框装饰环
        val outerRingWidth = 8.dp.toPx()
        val wheelRadius = radius - outerRingWidth
        val topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
        val arcSize = Size(wheelRadius * 2f, wheelRadius * 2f)

        drawCircle(
            color = rimColor,
            radius = radius - 1.dp.toPx(),
            center = center
        )
        drawCircle(
            color = borderColor,
            radius = radius - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.2.dp.toPx())
        )

        // 旋转主体
        rotate(degrees = rotationDeg, pivot = center) {
            val startAtTop = -90f
            val abstainSweepDeg = 360f - allowSweepDeg

            // 1. 「宜静心」扇区（竹青玉）
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(
                        abstainColor.copy(alpha = if (isDark) 0.78f else 0.88f),
                        abstainColor.copy(alpha = if (isDark) 0.56f else 0.72f)
                    ),
                    center = center,
                    radius = wheelRadius
                ),
                startAngle = startAtTop + allowSweepDeg,
                sweepAngle = abstainSweepDeg,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )

            // 2. 「宜放行」扇区（暖琥珀）
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(
                        allowColor.copy(alpha = if (isDark) 0.92f else 0.94f),
                        allowColor.copy(alpha = if (isDark) 0.72f else 0.78f)
                    ),
                    center = center,
                    radius = wheelRadius
                ),
                startAngle = startAtTop,
                sweepAngle = allowSweepDeg,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize
            )

            // 细微同心装饰圈，增强东方器物层次
            drawCircle(
                color = surfaceColor.copy(alpha = 0.22f),
                radius = wheelRadius * 0.74f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            drawCircle(
                color = surfaceColor.copy(alpha = 0.16f),
                radius = wheelRadius * 0.44f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            // 两条清晰的分界线（0° 与 allowSweepDeg）
            val dividerAngles = listOf(startAtTop, startAtTop + allowSweepDeg)
            for (angle in dividerAngles) {
                val rad = angle * (PI / 180.0)
                val end = Offset(
                    x = center.x + (wheelRadius * cos(rad)).toFloat(),
                    y = center.y + (wheelRadius * sin(rad)).toFloat()
                )
                drawLine(
                    color = surfaceColor.copy(alpha = 0.92f),
                    start = center,
                    end = end,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 外缘 12 枚刻度钉（每 30° 一枚，转动时视觉速度感清晰且与震动同步）
            val pegRadius = wheelRadius - 7.dp.toPx()
            for (i in 0 until 12) {
                val angleDeg = startAtTop + i * 30f
                val rad = angleDeg * (PI / 180.0)
                val pos = Offset(
                    x = center.x + (pegRadius * cos(rad)).toFloat(),
                    y = center.y + (pegRadius * sin(rad)).toFloat()
                )
                drawCircle(
                    color = surfaceColor.copy(alpha = 0.88f),
                    radius = 2.6.dp.toPx(),
                    center = pos
                )
            }

            // 扇区中心微弱装饰星点（辅助用户肉眼快速识别两块区域中心）
            val allowMidRad = (startAtTop + allowSweepDeg / 2f) * (PI / 180.0)
            val abstainMidRad = (startAtTop + allowSweepDeg + abstainSweepDeg / 2f) * (PI / 180.0)
            val markerDist = wheelRadius * 0.58f
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = 4.dp.toPx(),
                center = Offset(
                    x = center.x + (markerDist * cos(allowMidRad)).toFloat(),
                    y = center.y + (markerDist * sin(allowMidRad)).toFloat()
                )
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = 8.dp.toPx(),
                center = Offset(
                    x = center.x + (markerDist * cos(allowMidRad)).toFloat(),
                    y = center.y + (markerDist * sin(allowMidRad)).toFloat()
                ),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = 3.5.dp.toPx(),
                center = Offset(
                    x = center.x + (markerDist * cos(abstainMidRad)).toFloat(),
                    y = center.y + (markerDist * sin(abstainMidRad)).toFloat()
                )
            )
        }

        // 内圈压边
        drawCircle(
            color = surfaceColor.copy(alpha = 0.6f),
            radius = wheelRadius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun WheelPointer(
    modifier: Modifier,
    bounceDeg: Float,
    pointerColor: Color,
    accentDot: Color
) {
    Canvas(modifier = modifier.size(width = 28.dp, height = 34.dp)) {
        val pivot = Offset(size.width / 2f, 6.dp.toPx())
        rotate(degrees = bounceDeg, pivot = pivot) {
            val path = Path().apply {
                moveTo(size.width / 2f, size.height - 2.dp.toPx())
                lineTo(4.dp.toPx(), 8.dp.toPx())
                quadraticTo(size.width / 2f, 0f, size.width - 4.dp.toPx(), 8.dp.toPx())
                close()
            }
            drawPath(path = path, color = pointerColor)
            drawCircle(
                color = accentDot,
                radius = 3.2.dp.toPx(),
                center = Offset(size.width / 2f, 10.dp.toPx())
            )
        }
    }
}
