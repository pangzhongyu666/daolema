package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import com.daolema.app.ui.theme.appColors
import kotlin.random.Random

data class Particle(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var color: Color,
    var angle: Float,
    var spin: Float,
    var scale: Float,
    var alpha: Float
)

@Composable
fun ConfettiAnimation(
    modifier: Modifier = Modifier,
    durationMillis: Long = 3000
) {
    val colors = appColors()
    
    val confettiColors = remember {
        listOf(
            colors.warning,
            colors.danger,
            colors.accentTertiary,
            colors.success,
            colors.accentSecondary
        )
    }
    
    val particles = remember(confettiColors) {
        List(100) { id ->
            Particle(
                id = id,
                x = 0.5f,
                y = 0.5f,
                vx = (Random.nextFloat() - 0.5f) * 2f,
                vy = (Random.nextFloat() - 1f) * 2f - 0.5f,
                color = confettiColors.random(),
                angle = Random.nextFloat() * 360f,
                spin = (Random.nextFloat() - 0.5f) * 10f,
                scale = Random.nextFloat() * 0.5f + 0.5f,
                alpha = 1f
            )
        }
    }

    var time by remember { mutableLongStateOf(0L) }
    
    LaunchedEffect(Unit) {
        val startTime = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            time = now - startTime
            if (time > durationMillis) break
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val progress = (time / durationMillis.toFloat()).coerceIn(0f, 1f)

        particles.forEach { p ->
            val t = time / 16f
            val gravity = 0.05f
            
            val currentX = (width / 2) + p.vx * t * 15f
            val currentY = (height / 2) + p.vy * t * 15f + 0.5f * gravity * t * t
            val currentAlpha = (1f - progress * 1.2f).coerceIn(0f, 1f)
            
            if (currentY < height + 50 && currentAlpha > 0) {
                withTransform({
                    translate(currentX, currentY)
                    rotate(p.angle + p.spin * t)
                    scale(p.scale, p.scale)
                }) {
                    drawRect(
                        color = p.color.copy(alpha = currentAlpha),
                        topLeft = Offset(-10f, -10f),
                        size = androidx.compose.ui.geometry.Size(20f, 20f)
                    )
                }
            }
        }
    }
}
