package com.daolema.app.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp

@Composable
fun WeeklyBarChart(data: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    val barColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        if (data.isEmpty()) return@Canvas
        val maxCount = data.maxOf { it.second }.coerceAtLeast(1)
        val maxBarWidth = 60.dp.toPx()
        val totalAvailableWidth = size.width
        val calculatedBarWidth = totalAvailableWidth / (data.size * 2f)
        val barWidth = calculatedBarWidth.coerceAtMost(maxBarWidth)
        val bottomPadding = 30f

        data.forEachIndexed { index, (label, count) ->
            val barHeight = (count.toFloat() / maxCount) * (size.height - bottomPadding)
            val x = index * (barWidth * 2) + barWidth / 2

            // Bar
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, size.height - bottomPadding - barHeight),
                size = Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // Count label on top
            drawContext.canvas.nativeCanvas.drawText(
                count.toString(),
                x + barWidth / 2,
                size.height - bottomPadding - barHeight - 8f,
                android.graphics.Paint().apply {
                    color = textColor.hashCode()
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 24f
                }
            )
        }
    }
}
