package com.daolema.app.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarHeatMap(
    dailyCounts: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val heatmapColors = listOf(
        colors.heatmapLevel0,
        colors.heatmapLevel1,
        colors.heatmapLevel2,
        colors.heatmapLevel3,
        colors.heatmapLevel4
    )
    val maxCount = dailyCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val accentColor = MaterialTheme.colorScheme.primary

    // Get current month's days
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    calendar.set(year, month, 1)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        val cellSize = size.width / 7f - 4f
        val gap = 4f

        // Day-of-week headers
        val dayLabels = listOf("日", "一", "二", "三", "四", "五", "六")
        dayLabels.forEachIndexed { index, label ->
            drawContext.canvas.nativeCanvas.drawText(
                label,
                index * (cellSize + gap) + cellSize / 2,
                20f,
                android.graphics.Paint().apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 30f // Increased size for visibility
                    color = android.graphics.Color.WHITE // Better contrast
                    isFakeBoldText = true
                }
            )
        }

        val topOffset = 30f
        for (day in 1..daysInMonth) {
            calendar.set(year, month, day)
            val dayStr = dateFormat.format(calendar.time)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
            val weekRow = (day + firstDayOfWeek - 1) / 7

            val count = dailyCounts[dayStr] ?: 0
            val colorIndex = if (count == 0) 0
            else ((count.toFloat() / maxCount) * (heatmapColors.size - 1)).toInt().coerceIn(0, heatmapColors.lastIndex)

            val x = dayOfWeek * (cellSize + gap)
            val y = topOffset + weekRow * (cellSize + gap)

            drawRoundRect(
                color = heatmapColors[colorIndex],
                topLeft = Offset(x, y),
                size = Size(cellSize, cellSize),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Today highlight border
            if (dayStr == todayStr) {
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(x, y),
                    size = Size(cellSize, cellSize),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(2f)
                )
            }

            // Day number
            drawContext.canvas.nativeCanvas.drawText(
                day.toString(),
                x + cellSize / 2,
                y + cellSize / 2 + 6f,
                android.graphics.Paint().apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 20f
                    color = if (colorIndex >= 2) android.graphics.Color.WHITE else android.graphics.Color.DKGRAY
                }
            )
        }
    }
}
