package com.daolema.app.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.AppIconButton
import com.daolema.app.ui.components.SlidingSegmentedControl
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

enum class TrendPeriod {
    DAILY, MONTHLY, YEARLY
}

@Composable
fun TrendChartView(
    dailyData: List<Pair<Int, Int>>,
    monthlyData: List<Pair<String, Int>>,
    yearlyData: List<Pair<Int, Int>>,
    onLoadDailyData: (year: Int, month: Int) -> Unit = { _, _ -> },
    onLoadMonthlyData: (year: Int) -> Unit = { _ -> }
) {
    var selectedPeriod by remember { mutableStateOf(TrendPeriod.DAILY) }
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var currentYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }

    Column(modifier = Modifier.fillMaxSize()) {
        SlidingSegmentedControl(
            items = TrendPeriod.entries,
            selectedItem = selectedPeriod,
            labelProvider = { period ->
                when (period) {
                    TrendPeriod.DAILY -> "按日"
                    TrendPeriod.MONTHLY -> "按月"
                    TrendPeriod.YEARLY -> "按年"
                }
            },
            onItemSelected = { selectedPeriod = it }
        )

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        when (selectedPeriod) {
            TrendPeriod.DAILY -> DailyTrendChart(
                currentMonth = currentMonth,
                onMonthChange = {
                    currentMonth = it
                    onLoadDailyData(it.get(Calendar.YEAR), it.get(Calendar.MONTH))
                },
                data = dailyData
            )
            TrendPeriod.MONTHLY -> MonthlyTrendChart(
                currentYear = currentYear,
                onYearChange = {
                    currentYear = it
                    onLoadMonthlyData(it)
                },
                data = monthlyData
            )
            TrendPeriod.YEARLY -> YearlyTrendChart(data = yearlyData)
        }
    }
}

@Composable
private fun DailyTrendChart(
    currentMonth: Calendar,
    onMonthChange: (Calendar) -> Unit,
    data: List<Pair<Int, Int>>
) {
    val colors = appColors()
    val monthFormat = remember { SimpleDateFormat("yyyy 年 MM 月", Locale.getDefault()) }
    val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

    val dataMap = remember(data) { data.toMap() }
    val values = remember(daysInMonth, dataMap) { (1..daysInMonth).map { dataMap[it]?.toFloat() ?: 0f } }
    val maxValue = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)

    val today = remember { Calendar.getInstance() }
    val isCurrentMonth = today.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
        today.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH)
    val currentDay = if (isCurrentMonth) today.get(Calendar.DAY_OF_MONTH) else daysInMonth

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "上个月",
                onClick = { onMonthChange((currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }) }
            )
            Text(
                text = monthFormat.format(currentMonth.time),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            AppIconButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "下个月",
                onClick = { onMonthChange((currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }) }
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        BarChart(
            labels = (1..daysInMonth).map { "${it}日" },
            values = values,
            maxValue = maxValue,
            scrollToIndex = currentDay - 1
        )
    }
}

@Composable
private fun MonthlyTrendChart(
    currentYear: Int,
    onYearChange: (Int) -> Unit,
    data: List<Pair<String, Int>>
) {
    val colors = appColors()
    val months = remember { (1..12).map { "${it}月" } }
    val dataMap = remember(data) { data.toMap() }
    val values = remember(dataMap) { months.map { dataMap[it]?.toFloat() ?: 0f } }
    val maxValue = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "上一年",
                onClick = { onYearChange(currentYear - 1) }
            )
            Text(
                text = "${currentYear} 年",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            AppIconButton(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "下一年",
                onClick = { onYearChange(currentYear + 1) }
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        LineChart(
            labels = months.map { "${currentYear}年$it" },
            shortLabels = months,
            values = values,
            maxValue = maxValue,
            showAllLabels = true
        )
    }
}

@Composable
private fun YearlyTrendChart(data: List<Pair<Int, Int>>) {
    val colors = appColors()
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val years = remember(currentYear) { (currentYear - 9..currentYear).toList() }
    val dataMap = remember(data) { data.toMap() }
    val values = remember(years, dataMap) { years.map { dataMap[it]?.toFloat() ?: 0f } }
    val maxValue = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)

    Column {
        Text(
            text = "近 10 年变化",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Spacer(Modifier.height(DesignTokens.Spacing.sm))
        LineChart(
            labels = years.map { "${it}年" },
            shortLabels = years.map { (it % 100).toString().padStart(2, '0') },
            values = values,
            maxValue = maxValue,
            showAllLabels = true
        )
    }
}

@Composable
private fun LineChart(
    labels: List<String>,
    shortLabels: List<String>,
    values: List<Float>,
    maxValue: Float,
    showAllLabels: Boolean
) {
    val colors = appColors()
    val density = LocalDensity.current
    val safeMaxValue = maxValue.coerceAtLeast(1f)
    val hasData = values.isNotEmpty() && values.any { it > 0f }

    var touchedIndex by remember(labels) { mutableIntStateOf(-1) }
    var chartCanvasWidthPx by remember { mutableFloatStateOf(0f) }

    val axisColorArgb = colors.textMuted.toArgb()
    val gridColorArgb = colors.borderDefault.toArgb()
    val axisTextSizePx = with(density) { 10.sp.toPx() }

    val axisPaint = remember(axisColorArgb, axisTextSizePx) {
        android.graphics.Paint().apply {
            color = axisColorArgb
            textSize = axisTextSizePx
            textAlign = android.graphics.Paint.Align.RIGHT
            isAntiAlias = true
        }
    }
    val labelPaint = remember(axisColorArgb, axisTextSizePx) {
        android.graphics.Paint().apply {
            color = axisColorArgb
            textSize = axisTextSizePx
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }
    val gridPaint = remember(gridColorArgb) {
        android.graphics.Paint().apply {
            strokeWidth = 1f
            color = gridColorArgb
            isAntiAlias = true
        }
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(DesignTokens.Spacing.lg)) {
            if (!hasData) {
                EmptyChartPlaceholder(icon = Icons.AutoMirrored.Rounded.ShowChart)
            } else {
                val niceMax = calculateNiceMax(safeMaxValue)
                val yAxisLabels = remember(niceMax) {
                    listOf(0f, niceMax / 4f, niceMax / 2f, niceMax * 3f / 4f, niceMax)
                        .map { formatAxisTick(it) }
                }

                val leftPadding = with(density) { 30.dp.toPx() }
                val rightPadding = with(density) { 12.dp.toPx() }
                val topPadding = with(density) { 16.dp.toPx() }
                val bottomPadding = with(density) { 24.dp.toPx() }

                Box {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .onSizeChanged { chartCanvasWidthPx = it.width.toFloat() }
                            .pointerInput(labels) {
                                detectTapGestures(
                                    onTap = { offset ->
                                        val chartWidth = (size.width - leftPadding - rightPadding).coerceAtLeast(1f)
                                        val stepX = if (labels.size > 1) chartWidth / (labels.size - 1) else chartWidth
                                        val relativeX = offset.x - leftPadding
                                        val index = ((relativeX / stepX) + 0.5f).toInt().coerceIn(0, labels.size - 1)
                                        touchedIndex = if (touchedIndex == index) -1 else index
                                    }
                                )
                            }
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val chartWidth = (canvasWidth - leftPadding - rightPadding).coerceAtLeast(1f)
                        val chartHeight = (canvasHeight - topPadding - bottomPadding).coerceAtLeast(1f)
                        val stepX = if (labels.size > 1) chartWidth / (labels.size - 1) else chartWidth

                        drawContext.canvas.nativeCanvas.apply {
                            yAxisLabels.forEachIndexed { index, label ->
                                val y = canvasHeight - bottomPadding - (index.toFloat() / (yAxisLabels.size - 1)) * chartHeight
                                drawText(label, leftPadding - 8f, y + axisTextSizePx * 0.35f, axisPaint)
                                drawLine(leftPadding, y, canvasWidth - rightPadding, y, gridPaint)
                            }

                            val labelStep = if (showAllLabels) 1 else when {
                                labels.size <= 7 -> 1
                                labels.size <= 15 -> 2
                                labels.size <= 31 -> 5
                                else -> 10
                            }
                            shortLabels.forEachIndexed { index, label ->
                                if (index % labelStep == 0 || index == shortLabels.lastIndex) {
                                    val x = leftPadding + index * stepX
                                    drawText(label, x, canvasHeight - 4f, labelPaint)
                                }
                            }
                        }

                        val points = values.mapIndexed { index, value ->
                            val x = leftPadding + index * stepX
                            val y = canvasHeight - bottomPadding - (value / niceMax) * chartHeight
                            Offset(x, y)
                        }

                        if (points.isNotEmpty()) {
                            val areaPath = Path().apply {
                                moveTo(points.first().x, canvasHeight - bottomPadding)
                                lineTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val curr = points[i]
                                    val midX = (prev.x + curr.x) / 2f
                                    quadraticTo(midX, prev.y, midX, (prev.y + curr.y) / 2f)
                                    quadraticTo(midX, curr.y, curr.x, curr.y)
                                }
                                lineTo(points.last().x, canvasHeight - bottomPadding)
                                close()
                            }

                            drawPath(
                                path = areaPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        colors.accentPrimary.copy(alpha = 0.24f),
                                        colors.accentPrimary.copy(alpha = 0.0f)
                                    ),
                                    startY = topPadding,
                                    endY = canvasHeight - bottomPadding
                                )
                            )

                            val linePath = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val curr = points[i]
                                    val midX = (prev.x + curr.x) / 2f
                                    quadraticTo(midX, prev.y, midX, (prev.y + curr.y) / 2f)
                                    quadraticTo(midX, curr.y, curr.x, curr.y)
                                }
                            }
                            drawPath(
                                path = linePath,
                                color = colors.accentPrimary,
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        points.forEachIndexed { index, point ->
                            val isTouched = index == touchedIndex
                            val value = values[index]
                            if (isTouched) {
                                drawLine(
                                    color = colors.accentPrimary.copy(alpha = 0.35f),
                                    start = Offset(point.x, topPadding),
                                    end = Offset(point.x, canvasHeight - bottomPadding),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            if (value > 0f || isTouched) {
                                drawCircle(
                                    color = colors.accentPrimary.copy(alpha = if (isTouched) 0.28f else 0.14f),
                                    radius = if (isTouched) 11.dp.toPx() else 6.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = colors.accentPrimary,
                                    radius = if (isTouched) 5.dp.toPx() else 3.5.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = colors.bgSecondary,
                                    radius = if (isTouched) 2.2.dp.toPx() else 1.5.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                    }

                    // Tooltip 严格基于实际 Canvas 宽度进行夹紧定位
                    if (touchedIndex in labels.indices && chartCanvasWidthPx > 0f) {
                        val value = values[touchedIndex].toInt()
                        val label = labels[touchedIndex]
                        val tooltipWidth = 84.dp
                        val tooltipWidthPx = with(density) { tooltipWidth.toPx() }
                        val chartWidth = (chartCanvasWidthPx - leftPadding - rightPadding).coerceAtLeast(1f)
                        val stepX = if (labels.size > 1) chartWidth / (labels.size - 1) else chartWidth
                        val pointX = leftPadding + touchedIndex * stepX
                        val clampedXPx = (pointX - tooltipWidthPx / 2f)
                            .coerceIn(0f, (chartCanvasWidthPx - tooltipWidthPx).coerceAtLeast(0f))

                        Box(
                            modifier = Modifier
                                .offset(x = with(density) { clampedXPx.toDp() }, y = 2.dp)
                                .width(tooltipWidth)
                                .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                                .background(colors.bgElevated)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = label, fontSize = 10.sp, color = colors.textSecondary, maxLines = 1)
                                Text(text = "${value} 次", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.accentPrimary)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(DesignTokens.Spacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "峰值 ${values.maxOrNull()?.toInt() ?: 0} 次",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                    Text(
                        text = "均值 ${String.format(Locale.getDefault(), "%.1f", values.average())} 次",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun BarChart(
    labels: List<String>,
    values: List<Float>,
    maxValue: Float,
    scrollToIndex: Int = -1
) {
    val colors = appColors()
    val density = LocalDensity.current
    val safeMaxValue = maxValue.coerceAtLeast(1f)
    val hasData = values.isNotEmpty() && values.any { it > 0f }

    var touchedIndex by remember(labels) { mutableIntStateOf(-1) }

    val barWidth = 16.dp
    val barSpacing = 6.dp
    val totalBarWidth = barWidth + barSpacing
    val chartHeight = 210.dp

    val leftPadding = 28.dp
    val rightPadding = 8.dp
    val topPadding = 18.dp
    val bottomPadding = 24.dp

    val scrollState = rememberScrollState()
    val totalWidth = if (labels.isNotEmpty()) {
        (labels.size * totalBarWidth.value).dp + leftPadding + rightPadding - barSpacing
    } else {
        300.dp
    }

    val axisColorArgb = colors.textMuted.toArgb()
    val gridColorArgb = colors.borderDefault.toArgb()
    val primaryTextArgb = colors.textPrimary.toArgb()
    val axisTextSizePx = with(density) { 10.sp.toPx() }

    val axisPaint = remember(axisColorArgb, axisTextSizePx) {
        android.graphics.Paint().apply {
            color = axisColorArgb
            textSize = axisTextSizePx
            textAlign = android.graphics.Paint.Align.LEFT
            isAntiAlias = true
        }
    }
    val labelPaint = remember(axisColorArgb, axisTextSizePx) {
        android.graphics.Paint().apply {
            color = axisColorArgb
            textSize = axisTextSizePx
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }
    val gridPaint = remember(gridColorArgb) {
        android.graphics.Paint().apply {
            strokeWidth = 1f
            color = gridColorArgb
            isAntiAlias = true
        }
    }
    val valuePaint = remember(primaryTextArgb, axisTextSizePx) {
        android.graphics.Paint().apply {
            color = primaryTextArgb
            textSize = axisTextSizePx
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }

    LaunchedEffect(scrollToIndex, labels.size) {
        if (scrollToIndex >= 0 && labels.isNotEmpty()) {
            val scrollOffset = with(density) {
                (scrollToIndex * totalBarWidth.toPx() - 120f).coerceAtLeast(0f).toInt()
            }
            scrollState.scrollTo(scrollOffset)
        }
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(DesignTokens.Spacing.lg)) {
            if (!hasData) {
                EmptyChartPlaceholder(icon = Icons.Rounded.BarChart)
            } else {
                val niceMax = calculateNiceMax(safeMaxValue)
                val yAxisLabels = remember(niceMax) {
                    listOf(0f, niceMax / 4f, niceMax / 2f, niceMax * 3f / 4f, niceMax)
                        .map { formatAxisTick(it) }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chartHeight)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val topPx = topPadding.toPx()
                        val bottomPx = bottomPadding.toPx()
                        val leftPx = leftPadding.toPx()
                        val chartHeightPx = (size.height - topPx - bottomPx).coerceAtLeast(1f)

                        drawContext.canvas.nativeCanvas.apply {
                            yAxisLabels.forEachIndexed { index, label ->
                                val y = size.height - bottomPx - (index.toFloat() / (yAxisLabels.size - 1)) * chartHeightPx
                                drawText(label, 2f, y + axisTextSizePx * 0.35f, axisPaint)
                                drawLine(leftPx, y, size.width, y, gridPaint)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .padding(start = leftPadding)
                            .horizontalScroll(scrollState)
                            .width((totalWidth - leftPadding).coerceAtLeast(100.dp))
                            .fillMaxHeight()
                    ) {
                        Canvas(
                            modifier = Modifier
                                .width((totalWidth - leftPadding).coerceAtLeast(100.dp))
                                .height(chartHeight)
                                .pointerInput(labels) {
                                    detectTapGestures(
                                        onTap = { offset ->
                                            val unitPx = totalBarWidth.toPx()
                                            val index = (offset.x / unitPx).toInt().coerceIn(0, labels.size - 1)
                                            touchedIndex = if (touchedIndex == index) -1 else index
                                        }
                                    )
                                }
                        ) {
                            val topPx = topPadding.toPx()
                            val bottomPx = bottomPadding.toPx()
                            val chartHeightPx = (size.height - topPx - bottomPx).coerceAtLeast(1f)
                            val barWidthPx = barWidth.toPx()
                            val barSpacingPx = barSpacing.toPx()
                            val cornerRadius = 4.dp.toPx()

                            drawContext.canvas.nativeCanvas.apply {
                                labels.forEachIndexed { index, label ->
                                    val x = index * (barWidthPx + barSpacingPx) + barWidthPx / 2f
                                    drawText(label, x, size.height - 4f, labelPaint)
                                }
                            }

                            values.forEachIndexed { index, value ->
                                val x = index * (barWidthPx + barSpacingPx)
                                val barHeight = if (niceMax > 0f) (value / niceMax) * chartHeightPx else 0f
                                val bottomY = size.height - bottomPx
                                val topY = bottomY - barHeight
                                val isTouched = index == touchedIndex

                                if (value > 0f) {
                                    val r = minOf(cornerRadius, barHeight / 2f, barWidthPx / 2f)
                                    val barPath = Path().apply {
                                        moveTo(x, bottomY)
                                        lineTo(x, topY + r)
                                        quadraticTo(x, topY, x + r, topY)
                                        lineTo(x + barWidthPx - r, topY)
                                        quadraticTo(x + barWidthPx, topY, x + barWidthPx, topY + r)
                                        lineTo(x + barWidthPx, bottomY)
                                        close()
                                    }

                                    drawPath(
                                        path = barPath,
                                        color = if (isTouched) colors.accentSecondary else colors.accentPrimary.copy(alpha = 0.85f)
                                    )

                                    if (isTouched) {
                                        drawContext.canvas.nativeCanvas.drawText(
                                            value.toInt().toString(),
                                            x + barWidthPx / 2f,
                                            topY - 6f,
                                            valuePaint
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(DesignTokens.Spacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "峰值 ${values.maxOrNull()?.toInt() ?: 0} 次",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Swipe,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = colors.textMuted
                        )
                        Text("左右滑动", fontSize = 11.sp, color = colors.textMuted)
                    }
                    Text(
                        text = "均值 ${String.format(Locale.getDefault(), "%.1f", values.average())}",
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyChartPlaceholder(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    val colors = appColors()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = colors.textDisabled
            )
            Spacer(Modifier.height(8.dp))
            Text("该时段暂无记录", fontSize = 13.sp, color = colors.textMuted)
        }
    }
}

private fun calculateNiceMax(max: Float): Float {
    if (max <= 4f) return 4f
    val magnitude = 10.0.pow(floor(log10(max.toDouble())))
    val normalized = max / magnitude
    val nice = when {
        normalized <= 1 -> 1
        normalized <= 2 -> 2
        normalized <= 4 -> 4
        normalized <= 8 -> 8
        else -> 10
    }
    return (nice * magnitude).toFloat().coerceAtLeast(4f)
}

private fun formatAxisTick(value: Float): String {
    val rounded = value.toInt()
    return if (kotlin.math.abs(value - rounded) < 0.05f) {
        rounded.toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}
