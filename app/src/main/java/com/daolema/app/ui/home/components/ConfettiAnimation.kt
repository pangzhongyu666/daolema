package com.daolema.app.ui.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import com.daolema.app.ui.theme.appColors
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val vx: Float,
    val vy: Float,
    val color: Color,
    val initialAngle: Float,
    val spin: Float,
    val width: Float,
    val height: Float,
    val isCircle: Boolean
)

@Composable
fun ConfettiAnimation(
    modifier: Modifier = Modifier,
    durationMillis: Long = 2600
) {
    val colors = appColors()

    val confettiPalette = remember(colors) {
        listOf(
            colors.accentPrimary,
            colors.accentSecondary,
            colors.accentTertiary,
            colors.success,
            colors.warning
        )
    }

    val particles = remember(confettiPalette) {
        List(72) {
            val angleRad = Random.nextDouble(-Math.PI * 0.92, -Math.PI * 0.08)
            val speed = Random.nextFloat() * 14f + 8f
            ConfettiParticle(
                vx = (cos(angleRad) * speed).toFloat(),
                vy = (sin(angleRad) * speed).toFloat(),
                color = confettiPalette[it % confettiPalette.size],
                initialAngle = Random.nextFloat() * 360f,
                spin = (Random.nextFloat() - 0.5f) * 9f,
                width = Random.nextFloat() * 8f + 7f,
                height = Random.nextFloat() * 6f + 10f,
                isCircle = it % 3 == 0
            )
        }
    }

    var elapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            elapsedMs = now - start
            if (elapsedMs >= durationMillis) break
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val originX = size.width * 0.5f
        val originY = size.height * 0.42f
        val progress = (elapsedMs / durationMillis.toFloat()).coerceIn(0f, 1f)
        val t = elapsedMs / 16f
        val gravity = 0.28f
        val alpha = (1f - progress * progress).coerceIn(0f, 1f)

        if (alpha <= 0.01f) return@Canvas

        particles.forEach { p ->
            val drag = 0.985f
            val x = originX + p.vx * t * drag
            val y = originY + p.vy * t + 0.5f * gravity * t * t
            if (y < size.height + 40f) {
                withTransform({
                    translate(x, y)
                    rotate(p.initialAngle + p.spin * t)
                }) {
                    if (p.isCircle) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = p.width * 0.45f
                        )
                    } else {
                        drawRoundRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(-p.width / 2f, -p.height / 2f),
                            size = Size(p.width, p.height),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
            }
        }
    }
}
