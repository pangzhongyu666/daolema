package com.daolema.app.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun MoodLineChart(data: List<Pair<Long, Float>>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.tertiary
    val dotColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        if (data.size < 2) return@Canvas

        val padding = 20f
        val chartWidth = size.width - padding * 2
        val chartHeight = size.height - padding * 2

        // Grid lines for mood 1-5
        for (i in 1..5) {
            val y = padding + chartHeight - (i - 1f) / 4f * chartHeight
            drawLine(gridColor, Offset(padding, y), Offset(size.width - padding, y))
        }

        // Line path
        val path = Path()
        data.forEachIndexed { index, (_, mood) ->
            val x = padding + index.toFloat() / (data.size - 1) * chartWidth
            val y = padding + chartHeight - (mood - 1f) / 4f * chartHeight

            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, lineColor, style = Stroke(3f, cap = StrokeCap.Round))

        // Dots
        data.forEachIndexed { index, (_, mood) ->
            val x = padding + index.toFloat() / (data.size - 1) * chartWidth
            val y = padding + chartHeight - (mood - 1f) / 4f * chartHeight
            drawCircle(dotColor, 4f, Offset(x, y))
        }
    }
}
