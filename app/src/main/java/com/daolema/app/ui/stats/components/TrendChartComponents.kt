package com.daolema.app.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt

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
    val colors = appColors()
    var selectedPeriod by remember { mutableStateOf(TrendPeriod.DAILY) }
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var currentYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    
    LaunchedEffect(currentMonth) {
        if (selectedPeriod == TrendPeriod.DAILY) {
            onLoadDailyData(currentMonth.get(Calendar.YEAR), currentMonth.get(Calendar.MONTH))
        }
    }
    
    LaunchedEffect(currentYear) {
        if (selectedPeriod == TrendPeriod.MONTHLY) {
            onLoadMonthlyData(currentYear)
        }
    }
    
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
        ) {
            TrendPeriod.values().forEach { period ->
                val isSelected = period == selectedPeriod
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(DesignTokens.Radius.md))
                        .background(if (isSelected) colors.accentPrimary else colors.bgSecondary)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.accentPrimary else colors.borderDefault,
                            shape = RoundedCornerShape(DesignTokens.Radius.md)
                        )
                        .clickable { selectedPeriod = period }
                        .padding(vertical = DesignTokens.Spacing.sm),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when(period) {
                            TrendPeriod.DAILY -> "每日"
                            TrendPeriod.MONTHLY -> "月度"
                            TrendPeriod.YEARLY -> "年度"
                        },
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else colors.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        when (selectedPeriod) {
            TrendPeriod.DAILY -> {
                DailyTrendChart(
                    currentMonth = currentMonth,
                    onMonthChange = { 
                        currentMonth = it
                        onLoadDailyData(it.get(Calendar.YEAR), it.get(Calendar.MONTH))
                    },
                    data = dailyData
                )
            }
            TrendPeriod.MONTHLY -> {
                MonthlyTrendChart(
                    currentYear = currentYear,
                    onYearChange = { 
                        currentYear = it
                        onLoadMonthlyData(it)
                    },
                    data = monthlyData
                )
            }
            TrendPeriod.YEARLY -> {
                YearlyTrendChart(data = yearlyData)
            }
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
    val monthFormat = remember { SimpleDateFormat("yyyy年MM月", Locale.getDefault()) }
    val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    
    val dataMap = data.toMap()
    val maxValue = (1..daysInMonth).map { dataMap[it] ?: 0 }.maxOrNull()?.coerceAtLeast(1) ?: 1
    
    val today = Calendar.getInstance()
    val isCurrentMonth = today.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                         today.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH)
    val currentDay = if (isCurrentMonth) today.get(Calendar.DAY_OF_MONTH) else daysInMonth
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    onMonthChange((currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) })
                },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.bgSecondary)
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月", tint = colors.textPrimary)
            }
            
            Text(
                text = monthFormat.format(currentMonth.time),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            
            IconButton(
                onClick = {
                    onMonthChange((currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) })
                },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.bgSecondary)
            ) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "下个月", tint = colors.textPrimary)
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        BarChart(
            labels = (1..daysInMonth).map { "${it}日" },
            values = (1..daysInMonth).map { dataMap[it]?.toFloat() ?: 0f },
            maxValue = maxValue.toFloat(),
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
    val months = listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
    
    val dataMap = data.toMap()
    val maxValue = months.map { dataMap[it] ?: 0 }.maxOrNull()?.coerceAtLeast(1) ?: 1
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onYearChange(currentYear - 1) },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.bgSecondary)
            ) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "上一年", tint = colors.textPrimary)
            }
            
            Text(
                text = "${currentYear}年",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            
            IconButton(
                onClick = { onYearChange(currentYear + 1) },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.bgSecondary)
            ) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "下一年", tint = colors.textPrimary)
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        LineChart(
            labels = months.map { "${currentYear}年$it" },
            shortLabels = months,
            values = months.map { dataMap[it]?.toFloat() ?: 0f },
            maxValue = maxValue.toFloat(),
            showAllLabels = true
        )
    }
}

@Composable
private fun YearlyTrendChart(
    data: List<Pair<Int, Int>>
) {
    val colors = appColors()
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = (currentYear - 9..currentYear).toList()
    
    val dataMap = data.toMap()
    val maxValue = years.map { dataMap[it] ?: 0 }.maxOrNull()?.coerceAtLeast(1) ?: 1
    
    Column {
        Text(
            text = "近10年趋势",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        LineChart(
            labels = years.map { "${it}年" },
            shortLabels = years.map { it.toString() },
            values = years.map { dataMap[it]?.toFloat() ?: 0f },
            maxValue = maxValue.toFloat(),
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
    
    var touchedIndex by remember { mutableStateOf(-1) }
    var touchX by remember { mutableStateOf(0f) }
    var touchY by remember { mutableStateOf(0f) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                color = colors.borderDefault,
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(DesignTokens.Spacing.lg)
    ) {
        if (!hasData) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.ShowChart,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = colors.textMuted.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.height(DesignTokens.Spacing.sm))
                    Text(
                        text = "暂无数据",
                        fontSize = 14.sp,
                        color = colors.textMuted
                    )
                }
            }
        } else {
            val niceMax = calculateNiceMax(safeMaxValue)
            val yAxisLabels = listOf(0, niceMax / 4, niceMax / 2, niceMax * 3 / 4, niceMax).map { it.toString() }
            
            val leftPadding = with(density) { 32.dp.toPx() }
            val rightPadding = with(density) { 12.dp.toPx() }
            val topPadding = with(density) { 12.dp.toPx() }
            val bottomPadding = with(density) { 24.dp.toPx() }
            
            Box {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .pointerInput(labels) {
                            detectTapGestures(
                                onPress = { offset ->
                                    touchX = offset.x
                                    touchY = offset.y
                                },
                                onTap = { offset ->
                                    val canvasWidth = size.width.toFloat()
                                    val chartWidth = canvasWidth - leftPadding - rightPadding
                                    val stepX = if (labels.size > 1) chartWidth / (labels.size - 1) else chartWidth
                                    
                                    val relativeX = offset.x - leftPadding
                                    val index = ((relativeX / stepX) + 0.5f).toInt().coerceIn(0, labels.size - 1)
                                    touchedIndex = if (touchedIndex == index) -1 else index
                                    touchX = offset.x
                                    touchY = offset.y
                                }
                            )
                        }
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val chartWidth = canvasWidth - leftPadding - rightPadding
                    val chartHeight = canvasHeight - topPadding - bottomPadding
                    
                    val stepX = if (labels.size > 1) chartWidth / (labels.size - 1) else chartWidth
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val axisPaint = android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#999999")
                            textSize = with(density) { 9.sp.toPx() }
                            textAlign = android.graphics.Paint.Align.RIGHT
                            isAntiAlias = true
                        }
                        
                        val labelPaint = android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#888888")
                            textSize = with(density) { 9.sp.toPx() }
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                        }
                        
                        yAxisLabels.forEachIndexed { index, label ->
                            val y = canvasHeight - bottomPadding - (index.toFloat() / (yAxisLabels.size - 1)) * chartHeight
                            drawText(label, leftPadding - 4f, y + 3f, axisPaint)
                            
                            val gridPaint = android.graphics.Paint().apply {
                                strokeWidth = 0.5f
                                color = android.graphics.Color.parseColor("#E0E0E0")
                                isAntiAlias = true
                            }
                            drawLine(leftPadding, y, canvasWidth - rightPadding, y, gridPaint)
                        }
                        
                        val labelStep = if (showAllLabels) 1 else {
                            when {
                                labels.size <= 7 -> 1
                                labels.size <= 15 -> 2
                                labels.size <= 31 -> 5
                                else -> 10
                            }
                        }
                        
                        shortLabels.forEachIndexed { index, label ->
                            if (index % labelStep == 0 || index == shortLabels.size - 1) {
                                val x = leftPadding + index * stepX
                                drawText(label, x, canvasHeight - 6f, labelPaint)
                            }
                        }
                    }
                    
                    val points = values.mapIndexed { index, value ->
                        val x = leftPadding + index * (size.width - leftPadding - rightPadding) / (labels.size - 1).coerceAtLeast(1)
                        val y = size.height - bottomPadding - (value / niceMax) * (size.height - topPadding - bottomPadding)
                        Offset(x, y)
                    }
                    
                    val gradientPath = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points.first().x, size.height - bottomPadding)
                            lineTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                val midX = (prev.x + curr.x) / 2
                                quadraticBezierTo(midX, prev.y, midX, (prev.y + curr.y) / 2)
                                quadraticBezierTo(midX, curr.y, curr.x, curr.y)
                            }
                            lineTo(points.last().x, size.height - bottomPadding)
                            close()
                        }
                    }
                    
                    val gradient = Brush.verticalGradient(
                        colors = listOf(
                            colors.accentPrimary.copy(alpha = 0.25f),
                            colors.accentPrimary.copy(alpha = 0.02f)
                        ),
                        startY = topPadding,
                        endY = size.height - bottomPadding
                    )
                    drawPath(gradientPath, gradient)
                    
                    val linePath = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                val midX = (prev.x + curr.x) / 2
                                quadraticBezierTo(midX, prev.y, midX, (prev.y + curr.y) / 2)
                                quadraticBezierTo(midX, curr.y, curr.x, curr.y)
                            }
                        }
                    }
                    
                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                colors.accentPrimary,
                                colors.accentPrimary.copy(alpha = 0.8f)
                            )
                        ),
                        style = Stroke(width = 2.5f)
                    )
                    
                    points.forEachIndexed { index, point ->
                        val isTouched = index == touchedIndex
                        val value = values[index]
                        
                        if (value > 0 || isTouched) {
                            drawCircle(
                                color = colors.accentPrimary.copy(alpha = if (isTouched) 0.3f else 0.15f),
                                radius = if (isTouched) 12f else 8f,
                                center = point
                            )
                            drawCircle(
                                color = colors.accentPrimary,
                                radius = if (isTouched) 6f else 4f,
                                center = point
                            )
                            drawCircle(
                                color = Color.White,
                                radius = if (isTouched) 3f else 2f,
                                center = point
                            )
                        }
                        
                        if (isTouched) {
                            drawLine(
                                color = colors.accentPrimary.copy(alpha = 0.5f),
                                start = Offset(point.x, topPadding),
                                end = Offset(point.x, size.height - bottomPadding),
                                strokeWidth = 1f
                            )
                        }
                    }
                }
                
                if (touchedIndex >= 0 && touchedIndex < labels.size) {
                    val value = values[touchedIndex].toInt()
                    val label = labels[touchedIndex]
                    
                    val tooltipWidth = 70.dp
                    val canvasWidthDp = 200.dp
                    
                    val touchedX = touchX
                    val tooltipX = if (touchedX < with(density) { tooltipWidth.toPx() } / 2) {
                        0.dp
                    } else if (touchedX > with(density) { canvasWidthDp.toPx() } - with(density) { tooltipWidth.toPx() } / 2) {
                        canvasWidthDp - tooltipWidth
                    } else {
                        with(density) { touchedX.toDp() } - tooltipWidth / 2
                    }
                    
                    Box(
                        modifier = Modifier
                            .offset(x = tooltipX, y = 4.dp)
                            .width(tooltipWidth)
                            .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                            Text(
                                text = "${value}次",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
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
                    text = "最大: ${values.maxOrNull()?.toInt() ?: 0}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
                Text(
                    text = "平均: ${String.format("%.1f", values.average())}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
            }
        }
    }
}

private fun calculateNiceMax(max: Float): Float {
    if (max <= 0) return 5f
    val magnitude = 10.0.pow(kotlin.math.floor(kotlin.math.log10(max.toDouble())))
    val normalized = max / magnitude
    val nice = when {
        normalized <= 1 -> 1
        normalized <= 2 -> 2
        normalized <= 5 -> 5
        else -> 10
    }
    return (nice * magnitude).toFloat()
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
    
    var touchedIndex by remember { mutableStateOf(-1) }
    
    val barWidth = 14.dp
    val barSpacing = 4.dp
    val totalBarWidth = barWidth + barSpacing
    val chartHeight = 200.dp
    
    val leftPadding = 28.dp
    val rightPadding = 8.dp
    val topPadding = 12.dp
    val bottomPadding = 24.dp
    
    val scrollState = rememberScrollState()
    
    val totalWidth = if (labels.isNotEmpty()) {
        (labels.size * totalBarWidth.value).dp + leftPadding + rightPadding - barSpacing
    } else {
        300.dp
    }
    
    LaunchedEffect(scrollToIndex, labels.size) {
        if (scrollToIndex >= 0 && labels.isNotEmpty()) {
            val scrollOffset = with(density) {
                (scrollToIndex * totalBarWidth.toPx() - 100).coerceAtLeast(0f).toInt()
            }
            scrollState.scrollTo(scrollOffset)
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                color = colors.borderDefault,
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(DesignTokens.Spacing.lg)
    ) {
        if (!hasData) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.BarChart,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = colors.textMuted.copy(alpha = 0.5f)
                    )
                    Spacer(Modifier.height(DesignTokens.Spacing.sm))
                    Text(
                        text = "暂无数据",
                        fontSize = 14.sp,
                        color = colors.textMuted
                    )
                }
            }
        } else {
            val niceMax = calculateNiceMax(safeMaxValue)
            val yAxisLabels = listOf(0, niceMax / 4, niceMax / 2, niceMax * 3 / 4, niceMax).map { it.toString() }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    val canvasHeight = size.height
                    val chartHeightPx = canvasHeight - with(density) { topPadding.toPx() } - with(density) { bottomPadding.toPx() }
                    
                    drawContext.canvas.nativeCanvas.apply {
                        val axisPaint = android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#999999")
                            textSize = with(density) { 9.sp.toPx() }
                            textAlign = android.graphics.Paint.Align.LEFT
                            isAntiAlias = true
                        }
                        
                        yAxisLabels.forEachIndexed { index, label ->
                            val y = canvasHeight - with(density) { bottomPadding.toPx() } - 
                                (index.toFloat() / (yAxisLabels.size - 1)) * chartHeightPx
                            drawText(label, 4f, y + 3f, axisPaint)
                            
                            val gridPaint = android.graphics.Paint().apply {
                                strokeWidth = 0.5f
                                color = android.graphics.Color.parseColor("#E0E0E0")
                                isAntiAlias = true
                            }
                            drawLine(with(density) { leftPadding.toPx() }, y, size.width, y, gridPaint)
                        }
                    }
                }
                
                Row(
                    modifier = Modifier
                        .padding(start = leftPadding)
                        .horizontalScroll(scrollState)
                        .width(totalWidth - leftPadding)
                        .fillMaxHeight()
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(totalWidth - leftPadding)
                            .height(chartHeight)
                            .pointerInput(labels) {
                                detectTapGestures(
                                    onTap = { offset ->
                                        val barWidthPx = with(density) { barWidth.toPx() }
                                        val barSpacingPx = with(density) { barSpacing.toPx() }
                                        val totalBarWidthPx = barWidthPx + barSpacingPx
                                        
                                        val index = (offset.x / totalBarWidthPx).toInt().coerceIn(0, labels.size - 1)
                                        touchedIndex = if (touchedIndex == index) -1 else index
                                    }
                                )
                            }
                    ) {
                        val canvasHeight = size.height
                        val chartHeightPx = canvasHeight - with(density) { topPadding.toPx() } - with(density) { bottomPadding.toPx() }
                        val barWidthPx = with(density) { barWidth.toPx() }
                        val barSpacingPx = with(density) { barSpacing.toPx() }
                        
                        drawContext.canvas.nativeCanvas.apply {
                            val labelPaint = android.graphics.Paint().apply {
                                color = android.graphics.Color.parseColor("#888888")
                                textSize = with(density) { 9.sp.toPx() }
                                textAlign = android.graphics.Paint.Align.CENTER
                                isAntiAlias = true
                            }
                            
                            labels.forEachIndexed { index, label ->
                                val x = index * (barWidthPx + barSpacingPx) + barWidthPx / 2
                                drawText(label, x, canvasHeight - 6f, labelPaint)
                            }
                        }
                        
                        values.forEachIndexed { index, value ->
                            val x = index * (barWidthPx + barSpacingPx)
                            val barHeight = if (niceMax > 0) (value / niceMax) * chartHeightPx else 0f
                            val y = canvasHeight - with(density) { bottomPadding.toPx() } - barHeight
                            
                            val isTouched = index == touchedIndex
                            
                            val barPath = androidx.compose.ui.graphics.Path().apply {
                                val cornerRadius = with(density) { 2.dp.toPx() }
                                val topY = y
                                val bottomY = canvasHeight - with(density) { bottomPadding.toPx() }
                                
                                moveTo(x, bottomY)
                                lineTo(x, topY + cornerRadius)
                                quadraticBezierTo(x, topY, x + cornerRadius, topY)
                                lineTo(x + barWidthPx - cornerRadius, topY)
                                quadraticBezierTo(x + barWidthPx, topY, x + barWidthPx, topY + cornerRadius)
                                lineTo(x + barWidthPx, bottomY)
                                close()
                            }
                            
                            val gradient = Brush.verticalGradient(
                                colors = if (isTouched) {
                                    listOf(
                                        colors.accentPrimary,
                                        colors.accentPrimary.copy(alpha = 0.7f)
                                    )
                                } else {
                                    listOf(
                                        colors.accentPrimary.copy(alpha = 0.8f),
                                        colors.accentPrimary.copy(alpha = 0.5f)
                                    )
                                },
                                startY = y,
                                endY = canvasHeight - with(density) { bottomPadding.toPx() }
                            )
                            
                            if (value > 0 || isTouched) {
                                drawPath(barPath, gradient)
                            }
                            
                            if (isTouched && value > 0) {
                                drawContext.canvas.nativeCanvas.apply {
                                    val valuePaint = android.graphics.Paint().apply {
                                        color = android.graphics.Color.WHITE
                                        textSize = with(density) { 10.sp.toPx() }
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isAntiAlias = true
                                        isFakeBoldText = true
                                    }
                                    drawText(
                                        value.toInt().toString(),
                                        x + barWidthPx / 2,
                                        y - 6f,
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
                    text = "最大: ${values.maxOrNull()?.toInt() ?: 0}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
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
                        tint = colors.textMuted.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "左右滑动查看",
                        fontSize = 10.sp,
                        color = colors.textMuted.copy(alpha = 0.6f)
                    )
                }
                
                Text(
                    text = "平均: ${String.format("%.1f", values.average())}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
            }
        }
    }
}
