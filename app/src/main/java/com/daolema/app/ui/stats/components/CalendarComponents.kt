package com.daolema.app.ui.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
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
import com.daolema.app.ui.home.components.RecordDetailSheet
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

private data class CalendarDayData(
    val day: Int,
    val count: Int,
    val isToday: Boolean,
    val isFuture: Boolean,
    val dateKey: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarView(
    calendarData: Map<String, Int>,
    selectedDate: Calendar?,
    recordsForDate: List<Record>,
    isFutureDate: Boolean,
    onDateSelected: (Calendar) -> Unit,
    onAddRecord: () -> Unit,
    onMonthChanged: (Calendar) -> Unit = {}
) {
    val colors = appColors()
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    
    val monthFormat = remember { SimpleDateFormat("yyyy年MM月", Locale.getDefault()) }
    val weekDays = listOf("日", "一", "二", "三", "四", "五", "六")

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    currentMonth = (currentMonth.clone() as Calendar).apply {
                        add(Calendar.MONTH, -1)
                    }
                    onMonthChanged(currentMonth)
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.bgSecondary)
            ) {
                Icon(
                    Icons.Rounded.ChevronLeft,
                    contentDescription = "上个月",
                    tint = colors.textPrimary
                )
            }
            
            Text(
                text = monthFormat.format(currentMonth.time),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            
            IconButton(
                onClick = {
                    currentMonth = (currentMonth.clone() as Calendar).apply {
                        add(Calendar.MONTH, 1)
                    }
                    onMonthChanged(currentMonth)
                },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.bgSecondary)
            ) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = "下个月",
                    tint = colors.textPrimary
                )
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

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
                .padding(DesignTokens.Spacing.md)
        ) {
            val firstDayOfMonth = (currentMonth.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val daysInMonth = currentMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
            val firstDayOfWeek = firstDayOfMonth.get(Calendar.DAY_OF_WEEK) - 1
            val today = Calendar.getInstance()
            
            val calendarDays = remember(daysInMonth, firstDayOfWeek, currentMonth, calendarData) {
                (1..daysInMonth).map { day ->
                    val dateKey = String.format(
                        "%04d-%02d-%02d",
                        currentMonth.get(Calendar.YEAR),
                        currentMonth.get(Calendar.MONTH) + 1,
                        day
                    )
                    CalendarDayData(
                        day = day,
                        count = calendarData[dateKey] ?: 0,
                        isToday = today.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                                  today.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
                                  today.get(Calendar.DAY_OF_MONTH) == day,
                        isFuture = currentMonth.get(Calendar.YEAR) > today.get(Calendar.YEAR) ||
                                   (currentMonth.get(Calendar.YEAR) == today.get(Calendar.YEAR) && 
                                    currentMonth.get(Calendar.MONTH) > today.get(Calendar.MONTH)) ||
                                   (currentMonth.get(Calendar.YEAR) == today.get(Calendar.YEAR) && 
                                    currentMonth.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                                    day > today.get(Calendar.DAY_OF_MONTH)),
                        dateKey = dateKey
                    )
                }
            }
            
            var cellIndex = 0
            for (week in 0..5) {
                if (cellIndex >= calendarDays.size) break
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (day in 0..6) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (week == 0 && day < firstDayOfWeek) {
                            } else if (cellIndex < calendarDays.size) {
                                val dayData = calendarDays[cellIndex]
                                val isSelected = selectedDate != null &&
                                    selectedDate.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                                    selectedDate.get(Calendar.MONTH) == currentMonth.get(Calendar.MONTH) &&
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
                    Spacer(Modifier.height(DesignTokens.Spacing.xs))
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
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "少",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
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
                            .clip(RoundedCornerShape(2.dp))
                            .background(color)
                    )
                }
                Text(
                    text = "多",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
            }
            
            if (selectedDate != null && !isFutureDate) {
                TextButton(
                    onClick = onAddRecord,
                    contentPadding = PaddingValues(horizontal = DesignTokens.Spacing.sm)
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(DesignTokens.Spacing.xs))
                    Text("补添记录", fontSize = 12.sp)
                }
            }
        }

        if (selectedDate != null) {
            Spacer(Modifier.height(DesignTokens.Spacing.md))
            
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
        isFuture -> colors.bgTertiary.copy(alpha = 0.3f)
        count >= 4 -> colors.heatmapLevel4
        count == 3 -> colors.heatmapLevel3
        count == 2 -> colors.heatmapLevel2
        count == 1 -> colors.heatmapLevel1
        else -> colors.heatmapLevel0
    }
    
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(DesignTokens.Radius.sm))
            .background(bgColor)
            .then(
                when {
                    isSelected -> Modifier.border(2.dp, colors.accentPrimary, RoundedCornerShape(DesignTokens.Radius.sm))
                    isToday -> Modifier.border(1.dp, colors.accentPrimary.copy(alpha = 0.5f), RoundedCornerShape(DesignTokens.Radius.sm))
                    else -> Modifier
                }
            )
            .clickable(enabled = !isFuture) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            fontSize = 12.sp,
            fontWeight = when {
                isSelected || isToday -> FontWeight.Bold
                else -> FontWeight.Normal
            },
            color = when {
                isFuture -> colors.textMuted.copy(alpha = 0.5f)
                count > 0 -> Color.White
                else -> colors.textSecondary
            }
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
    val count = records.size
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                color = colors.borderDefault,
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(horizontal = DesignTokens.Spacing.lg, vertical = DesignTokens.Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dateFormat.format(date.time),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        
        if (isFuture) {
            Text(
                text = "未来日期",
                fontSize = 12.sp,
                color = colors.textMuted
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = if (count > 0) colors.accentPrimary else colors.textMuted
                )
                Text(
                    text = "${count}次",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (count > 0) colors.textPrimary else colors.textMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecordForDateSheet(
    date: Calendar,
    onDismiss: () -> Unit,
    onAdd: (timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) -> Unit
) {
    val timestamp = (date.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    
    RecordDetailSheet(
        onDismiss = onDismiss,
        onConfirm = { ts, duration, mood, note, tags ->
            onAdd(ts, duration, mood, note, tags)
        },
        initialTimestamp = timestamp
    )
}
