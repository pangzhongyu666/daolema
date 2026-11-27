package com.daolema.app.ui.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.AppIconButton
import com.daolema.app.ui.home.components.RecordDetailSheet
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class CalendarDayData(
    val day: Int,
    val count: Int,
    val isToday: Boolean,
    val isFuture: Boolean,
    val dateKey: String
)

@Composable
fun CalendarView(
    currentMonth: Calendar,
    calendarData: Map<String, Int>,
    selectedDate: Calendar?,
    recordsForDate: List<Record>,
    isFutureDate: Boolean,
    onDateSelected: (Calendar) -> Unit,
    onAddRecord: () -> Unit,
    onMonthChanged: (Calendar) -> Unit = {}
) {
    val colors = appColors()
    val monthFormat = remember { SimpleDateFormat("yyyy 年 MM 月", Locale.getDefault()) }
    val weekDays = listOf("日", "一", "二", "三", "四", "五", "六")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = DesignTokens.Spacing.xxl)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconButton(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "上个月",
                onClick = {
                    val prev = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
                    onMonthChanged(prev)
                }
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
                onClick = {
                    val next = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                    onMonthChanged(next)
                }
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(DesignTokens.Spacing.md)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    weekDays.forEach { day ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(DesignTokens.Spacing.sm))

                val firstDayOfMonth = (currentMonth.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
                val firstDayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK) - 1
                val today = remember { Calendar.getInstance() }
                val year = currentMonth.get(Calendar.YEAR)
                val month = currentMonth.get(Calendar.MONTH)

                val calendarDays = remember(daysInMonth, year, month, calendarData) {
                    (1..daysInMonth).map { day ->
                        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                        val isToday = today.get(Calendar.YEAR) == year &&
                            today.get(Calendar.MONTH) == month &&
                            today.get(Calendar.DAY_OF_MONTH) == day
                        val isFuture = year > today.get(Calendar.YEAR) ||
                            (year == today.get(Calendar.YEAR) && month > today.get(Calendar.MONTH)) ||
                            (year == today.get(Calendar.YEAR) && month == today.get(Calendar.MONTH) && day > today.get(Calendar.DAY_OF_MONTH))
                        CalendarDayData(day, calendarData[dateKey] ?: 0, isToday, isFuture, dateKey)
                    }
                }

                var cellIndex = 0
                for (week in 0..5) {
                    if (cellIndex >= calendarDays.size) break
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (dow in 0..6) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                if (week == 0 && dow < firstDayOfWeek) {
                                    Spacer(Modifier.aspectRatio(1f))
                                } else if (cellIndex < calendarDays.size) {
                                    val dayData = calendarDays[cellIndex]
                                    val isSelected = selectedDate != null &&
                                        selectedDate.get(Calendar.YEAR) == year &&
                                        selectedDate.get(Calendar.MONTH) == month &&
                                        selectedDate.get(Calendar.DAY_OF_MONTH) == dayData.day

                                    CalendarDayCell(
                                        day = dayData.day,
                                        count = dayData.count,
                                        isToday = dayData.isToday,
                                        isFuture = dayData.isFuture,
                                        isSelected = isSelected,
                                        onClick = {
                                            if (!dayData.isFuture) {
                                                val selectedCal = (currentMonth.clone() as Calendar).apply {
                                                    set(Calendar.DAY_OF_MONTH, dayData.day)
                                                }
                                                onDateSelected(selectedCal)
                                            }
                                        }
                                    )
                                    cellIndex++
                                }
                            }
                        }
                    }
                    if (week < 5 && cellIndex < calendarDays.size) {
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("少", fontSize = 11.sp, color = colors.textMuted)
                listOf(
                    colors.heatmapLevel0,
                    colors.heatmapLevel1,
                    colors.heatmapLevel2,
                    colors.heatmapLevel3,
                    colors.heatmapLevel4
                ).forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                    )
                }
                Text("多", fontSize = 11.sp, color = colors.textMuted)
            }

            if (selectedDate != null && !isFutureDate) {
                TextButton(
                    onClick = onAddRecord,
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("补记一条", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (selectedDate != null) {
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            SelectedDateDetail(
                date = selectedDate,
                records = recordsForDate,
                isFuture = isFutureDate
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    count: Int,
    isToday: Boolean,
    isFuture: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = appColors()

    val bgColor = when {
        isFuture -> Color.Transparent
        count >= 4 -> colors.heatmapLevel4
        count == 3 -> colors.heatmapLevel3
        count == 2 -> colors.heatmapLevel2
        count == 1 -> colors.heatmapLevel1
        else -> colors.heatmapLevel0
    }

    val textColor = when {
        isFuture -> colors.textDisabled
        count >= 2 -> Color.White
        count == 1 -> if (colors.isDark) Color.White else colors.textPrimary
        else -> colors.textSecondary
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(DesignTokens.Radius.sm))
            .background(bgColor)
            .then(
                when {
                    isSelected -> Modifier.border(2.dp, colors.accentSecondary, RoundedCornerShape(DesignTokens.Radius.sm))
                    isToday -> Modifier.border(1.5.dp, colors.accentPrimary, RoundedCornerShape(DesignTokens.Radius.sm))
                    else -> Modifier
                }
            )
            .clickable(enabled = !isFuture) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            fontSize = 12.sp,
            fontWeight = if (isSelected || isToday || count > 0) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}

@Composable
private fun SelectedDateDetail(
    date: Calendar,
    records: List<Record>,
    isFuture: Boolean
) {
    val colors = appColors()
    val dateFormat = remember { SimpleDateFormat("MM月dd日 EEEE", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateFormat.format(date.time),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = if (isFuture) "未来日期" else "${records.size} 次记录",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (records.isNotEmpty()) colors.accentPrimary else colors.textMuted
                )
            }

            if (records.isNotEmpty()) {
                records.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                            .background(colors.bgTertiary.copy(alpha = 0.6f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = timeFormat.format(Date(r.timestamp)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = r.note?.takeIf { it.isNotBlank() }
                                ?: r.duration?.let { "${it} 分钟" }
                                ?: "无备注",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddRecordForDateSheet(
    date: Calendar,
    presetTags: List<String>,
    onDismiss: () -> Unit,
    onAdd: (timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) -> Unit
) {
    // 默认时间取当前时刻的时分（如果是历史日期，用户也可自由在面板里修改具体时刻）。
    val initialTimestamp = remember(date.timeInMillis) {
        val now = Calendar.getInstance()
        (date.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, now.get(Calendar.MINUTE))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    RecordDetailSheet(
        onDismiss = onDismiss,
        onConfirm = onAdd,
        initialTimestamp = initialTimestamp,
        allowTimeEdit = true,
        presetTags = presetTags
    )
}
