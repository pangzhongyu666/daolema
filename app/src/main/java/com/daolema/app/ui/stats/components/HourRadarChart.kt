package com.daolema.app.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HourRadarChart(data: Map<Int, Int>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val radius = minOf(centerX, centerY) * 0.8f
        val maxCount = data.values.maxOrNull()?.coerceAtLeast(1) ?: 1

        // Grid circles
        for (i in 1..4) {
            drawCircle(
                color = gridColor,
                radius = radius * i / 4,
                center = Offset(centerX, centerY),
                style = Stroke(1f)
            )
        }

        // Hour labels and data path
        val path = Path()
        for (hour in 0..23) {
            val angle = (hour * 15.0 - 90) * PI / 180
            val count = data[hour] ?: 0
            val r = (count.toFloat() / maxCount) * radius

            val x = centerX + (r * cos(angle)).toFloat()
            val y = centerY + (r * sin(angle)).toFloat()

            if (hour == 0) path.moveTo(x, y) else path.lineTo(x, y)

            // Hour labels at edge
            if (hour % 3 == 0) {
                val labelR = radius + 20
                val lx = centerX + (labelR * cos(angle)).toFloat()
                val ly = centerY + (labelR * sin(angle)).toFloat()
                drawContext.canvas.nativeCanvas.drawText(
                    "${hour}h",
                    lx, ly + 5f,
                    android.graphics.Paint().apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = 22f
                        color = android.graphics.Color.GRAY
                    }
                )
            }
        }
        path.close()

        drawPath(path, fillColor)
        drawPath(path, lineColor, style = Stroke(2f))
    }
}
