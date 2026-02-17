package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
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
    val particles = remember {
        val colors = listOf(
            Color(0xFFFFD700), Color(0xFFFF4081), Color(0xFF00E5FF),
            Color(0xFF76FF03), Color(0xFFAA00FF)
        )
        List(100) { id ->
            Particle(
                id = id,
                x = 0.5f, // Start from center (normalized)
                y = 0.5f,
                vx = (Random.nextFloat() - 0.5f) * 2f,
                vy = (Random.nextFloat() - 1f) * 2f - 0.5f, // Initial upward burst
                color = colors.random(),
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
            // Physics update
            val t = time / 16f // approximate frames
            val gravity = 0.05f
            
            // Integrate position simply based on initial velocity + gravity
            // We need to re-calculate position based on time to be stateless-ish or update state
            // For simplicity in Compose Canvas, let's use a deterministic path based on time
            
            // X position: initial x + velocity * t
            val currentX = (width / 2) + p.vx * t * 15f
            
            // Y position: initial y + velocity * t + 0.5 * gravity * t^2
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
