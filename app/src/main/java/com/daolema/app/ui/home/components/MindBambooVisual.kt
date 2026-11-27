package com.daolema.app.ui.home.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * F4「心境青竹」纯 Compose Canvas 东方水墨生长伴侣：
 * - 每平稳坚持增加竹节与新叶；
 * - 破戒不枯死，保留竹根（历史累计稳健根基），落叶化泥、重新抽芽；
 * - 随深浅色主题呈现「宣纸淡墨竹」与「松烟夜影竹」。
 */
@Composable
fun MindBambooVisual(
    streak: StreakState,
    totalRootDays: Int,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val infinite = rememberInfiniteTransition(label = "bamboo_sway")
    val swayPhase by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bamboo_sway_phase"
    )
    val leafFallProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "bamboo_leaf_fall"
    )

    val days = streak.currentDays.coerceAtLeast(0)
    // 竹节数：未记录时 1 节嫩笋；有记录后从新芽（1 节）逐步长到 7 节修竹
    val segmentCount = when {
        !streak.isActive -> 1
        days == 0 -> 1
        days < 3 -> 2
        days < 7 -> 3
        days < 14 -> 4
        days < 30 -> 5
        days < 90 -> 6
        else -> 7
    }
    val stageTitle = when {
        !streak.isActive -> "静待破土"
        days == 0 -> "春泥新芽"
        days < 3 -> "破土抽笋"
        days < 7 -> "初成青节"
        days < 14 -> "枝叶渐舒"
        days < 30 -> "修竹清风"
        days < 90 -> "凌霜翠干"
        else -> "深林长青"
    }
    val isJustReset = streak.isActive && days == 0 && totalRootDays > 0

    val stemPrimary = if (colors.isDark) Color(0xFF52B788) else Color(0xFF1E6B52)
    val stemSecondary = if (colors.isDark) Color(0xFF2D6A4F) else Color(0xFF3E8E6E)
    val leafLight = if (colors.isDark) Color(0xFF74C69D) else Color(0xFF2D7D5F)
    val mistColor = if (colors.isDark) Color(0xFF232A27) else Color(0xFFEDE8DF)
    val soilColor = if (colors.isDark) Color(0xFF34403A) else Color(0xFFD6CEC0)
    val fallenLeafColor = colors.accentSecondary.copy(alpha = 0.72f)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(DesignTokens.Radius.lg))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            mistColor.copy(alpha = if (colors.isDark) 0.55f else 0.7f),
                            colors.bgSecondary.copy(alpha = 0.25f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val baseX = w * 0.5f
                val groundY = h * 0.84f

                // 远山淡墨与宣纸微晕
                drawCircle(
                    color = stemPrimary.copy(alpha = if (colors.isDark) 0.08f else 0.07f),
                    radius = h * 0.32f,
                    center = Offset(w * 0.72f, h * 0.34f)
                )

                val hillPath = Path().apply {
                    moveTo(0f, groundY + 4f)
                    quadraticTo(w * 0.24f, groundY - h * 0.12f, w * 0.52f, groundY)
                    quadraticTo(w * 0.78f, groundY - h * 0.08f, w, groundY + 4f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hillPath, color = soilColor.copy(alpha = 0.42f))

                // 地面水墨线
                drawLine(
                    color = soilColor.copy(alpha = 0.85f),
                    start = Offset(w * 0.16f, groundY),
                    end = Offset(w * 0.84f, groundY),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // 竹根（象征历史积累，不随破戒清零）
                val rootLines = (totalRootDays.coerceAtMost(90) / 15 + 2).coerceIn(2, 6)
                for (r in 0 until rootLines) {
                    val spread = ((r - (rootLines - 1) / 2f) * 14.dp.toPx())
                    val rootEnd = Offset(baseX + spread, groundY + (8 + (r % 2) * 5).dp.toPx())
                    drawLine(
                        color = stemSecondary.copy(alpha = 0.45f),
                        start = Offset(baseX, groundY),
                        end = rootEnd,
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // 远景伴生细竹（当坚持 ≥ 7 天或根基深厚时显现）
                if (days >= 7 || totalRootDays >= 14) {
                    drawSideBamboo(
                        startX = w * 0.30f,
                        groundY = groundY,
                        height = h * 0.44f,
                        sway = swayPhase * 4.dp.toPx(),
                        color = stemSecondary.copy(alpha = 0.32f)
                    )
                }
                if (days >= 21 || totalRootDays >= 30) {
                    drawSideBamboo(
                        startX = w * 0.70f,
                        groundY = groundY,
                        height = h * 0.50f,
                        sway = swayPhase * 5.dp.toPx(),
                        color = stemSecondary.copy(alpha = 0.28f)
                    )
                }

                // 主竹竿逐节向上生长
                val maxStemHeight = h * 0.68f
                val segmentHeight = (maxStemHeight / 7f) * (1f + (7 - segmentCount) * 0.05f)
                var currX = baseX
                var currY = groundY

                for (i in 1..segmentCount) {
                    val ratio = i.toFloat() / segmentCount
                    val swayOffset = swayPhase * (ratio * ratio) * 9.dp.toPx()
                    val nextX = baseX + swayOffset
                    val nextY = currY - segmentHeight
                    val stemWidth = (8.5f - ratio * 3.2f).dp.toPx()

                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(stemPrimary, stemSecondary),
                            startY = nextY,
                            endY = currY
                        ),
                        start = Offset(currX, currY),
                        end = Offset(nextX, nextY),
                        strokeWidth = stemWidth,
                        cap = StrokeCap.Butt
                    )

                    // 竹节环纹
                    drawLine(
                        color = if (colors.isDark) Color(0xFF95D5B2) else Color(0xFF144B39),
                        start = Offset(nextX - stemWidth * 0.7f, nextY),
                        end = Offset(nextX + stemWidth * 0.7f, nextY),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // 从第 2 节起长出竹叶，或第 1 节抽出两片嫩芽
                    if (segmentCount == 1) {
                        drawBambooLeaf(
                            origin = Offset(nextX, nextY),
                            length = 18.dp.toPx(),
                            angleDeg = -42f + swayPhase * 4f,
                            color = leafLight
                        )
                        drawBambooLeaf(
                            origin = Offset(nextX, nextY),
                            length = 16.dp.toPx(),
                            angleDeg = -138f + swayPhase * 4f,
                            color = stemPrimary
                        )
                    } else if (i >= 2) {
                        val side = if (i % 2 == 0) 1f else -1f
                        val leafLen = (22f + (i % 3) * 5f).dp.toPx()
                        val baseAngle = if (side > 0) -28f else -152f
                        drawBambooLeaf(
                            origin = Offset(nextX, nextY),
                            length = leafLen,
                            angleDeg = baseAngle + swayPhase * 5f,
                            color = leafLight.copy(alpha = 0.92f)
                        )
                        drawBambooLeaf(
                            origin = Offset(nextX, nextY),
                            length = leafLen * 0.76f,
                            angleDeg = baseAngle + side * 22f + swayPhase * 6f,
                            color = stemPrimary.copy(alpha = 0.85f)
                        )
                        if (i == segmentCount) {
                            drawBambooLeaf(
                                origin = Offset(nextX, nextY),
                                length = leafLen * 0.88f,
                                angleDeg = -90f + swayPhase * 5f,
                                color = leafLight
                            )
                        }
                    }

                    currX = nextX
                    currY = nextY
                }

                // 刚重新出发时：温和飘落两片金秋竹叶化作春泥，绝不枯死
                if (isJustReset) {
                    val drift = sin(leafFallProgress * PI).toFloat() * 14.dp.toPx()
                    val fallY = h * 0.42f + leafFallProgress * (groundY - h * 0.42f)
                    drawBambooLeaf(
                        origin = Offset(baseX + 22.dp.toPx() + drift, fallY),
                        length = 14.dp.toPx(),
                        angleDeg = 25f + leafFallProgress * 45f,
                        color = fallenLeafColor * (1f - leafFallProgress * 0.5f)
                    )
                }
            }

            // 左上角意境签
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                    .background(colors.bgSecondary.copy(alpha = 0.82f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$stageTitle · $segmentCount 节",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.accentPrimary
                )
            }

            // 右上角累计根基天数
            if (totalRootDays > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                        .background(colors.bgSecondary.copy(alpha = 0.82f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "根基 ${totalRootDays} 天",
                        style = AppTextStyles.TabularDigit,
                        fontSize = 11.sp,
                        color = colors.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        // 底部紧凑数字与精确时分秒
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = streak.currentDays.toString(),
                style = AppTextStyles.TabularDigit,
                fontSize = 36.sp,
                color = colors.textPrimary
            )
            Text(
                text = " 天",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Spacer(Modifier.width(12.dp))
            Row(
                modifier = Modifier
                    .padding(bottom = 5.dp)
                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                    .background(colors.bgTertiary.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val timeText = String.format(
                    Locale.getDefault(),
                    "%02d:%02d:%02d",
                    streak.currentHours,
                    streak.currentMinutes,
                    streak.currentSeconds
                )
                Text(
                    text = timeText,
                    style = AppTextStyles.TabularDigit,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (streak.isActive) colors.accentPrimary else colors.textMuted
                )
            }
        }
    }
}

private operator fun Color.times(alphaFactor: Float): Color =
    this.copy(alpha = (this.alpha * alphaFactor).coerceIn(0f, 1f))

private fun DrawScope.drawSideBamboo(
    startX: Float,
    groundY: Float,
    height: Float,
    sway: Float,
    color: Color
) {
    val topX = startX + sway
    val topY = groundY - height
    drawLine(
        color = color,
        start = Offset(startX, groundY),
        end = Offset(topX, topY),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawBambooLeaf(
        origin = Offset((startX + topX) * 0.5f, groundY - height * 0.55f),
        length = 15.dp.toPx(),
        angleDeg = -35f,
        color = color
    )
    drawBambooLeaf(
        origin = Offset(topX, topY + 6.dp.toPx()),
        length = 14.dp.toPx(),
        angleDeg = -145f,
        color = color
    )
}

private fun DrawScope.drawBambooLeaf(
    origin: Offset,
    length: Float,
    angleDeg: Float,
    color: Color
) {
    rotate(degrees = angleDeg, pivot = origin) {
        val leafWidth = length * 0.23f
        val path = Path().apply {
            moveTo(origin.x, origin.y)
            quadraticTo(
                origin.x + length * 0.45f,
                origin.y - leafWidth,
                origin.x + length,
                origin.y
            )
            quadraticTo(
                origin.x + length * 0.45f,
                origin.y + leafWidth,
                origin.x,
                origin.y
            )
            close()
        }
        drawPath(path = path, color = color)
    }
}
