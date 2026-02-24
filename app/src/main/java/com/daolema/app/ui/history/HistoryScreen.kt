package com.daolema.app.ui.history

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf(uiState.searchQuery) }
    var showSearchBar by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val hasActiveFilters = uiState.selectedMood != null || 
                           uiState.startDate != null ||
                           uiState.endDate != null ||
                           uiState.sortOrder != SortOrder.NEWEST_FIRST

    LaunchedEffect(uiState.scrollToTop) {
        if (uiState.scrollToTop) {
            listState.animateScrollToItem(0)
            viewModel.scrolledToTop()
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            selectedMood = uiState.selectedMood,
            startDate = uiState.startDate,
            endDate = uiState.endDate,
            selectedSortOrder = uiState.sortOrder,
            onMoodSelected = { viewModel.setMoodFilter(it) },
            onDateRangeSelected = { start, end -> viewModel.setDateRange(start, end) },
            onSortOrderSelected = { viewModel.setSortOrder(it) },
            onReset = { viewModel.resetFilters() },
            onDismiss = { showFilterSheet = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(brush = colors.backgroundGradient)
    ) {
        CollapsibleTopBar(
            title = "历史记录",
            subtitle = "回顾你的旅程",
            isCollapsed = false,
            modifier = Modifier.statusBarsPadding()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.Spacing.lg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "共 ${uiState.records.size} 条记录",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)) {
                    IconButton(
                        onClick = { showSearchBar = !showSearchBar },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (showSearchBar) colors.accentPrimary else colors.bgTertiary)
                    ) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "搜索",
                            modifier = Modifier.size(DesignTokens.IconSize.sm),
                            tint = if (showSearchBar) Color.White else colors.textSecondary
                        )
                    }
                    
                    BadgedBox(
                        badge = {
                            if (hasActiveFilters) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(colors.accentPrimary, CircleShape)
                                )
                            }
                        }
                    ) {
                        IconButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (hasActiveFilters) colors.accentPrimary.copy(alpha = 0.15f) else colors.bgTertiary)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "筛选",
                                modifier = Modifier.size(DesignTokens.IconSize.sm),
                                tint = if (hasActiveFilters) colors.accentPrimary else colors.textSecondary
                            )
                        }
                    }
                }
            }

            if (showSearchBar) {
                Spacer(Modifier.height(DesignTokens.Spacing.md))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { 
                        searchQuery = it
                        viewModel.search(it)
                    },
                    placeholder = { Text("搜索笔记内容...", fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { 
                                searchQuery = ""
                                viewModel.search("")
                            }) {
                                Icon(Icons.Rounded.Close, contentDescription = "清除")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.lg),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.borderDefault,
                        focusedContainerColor = colors.bgSecondary,
                        unfocusedContainerColor = colors.bgSecondary
                    )
                )
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.md))

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
            contentPadding = PaddingValues(
                start = DesignTokens.Spacing.lg,
                end = DesignTokens.Spacing.lg,
                bottom = DesignTokens.Spacing.xxl
            )
        ) {
            if (uiState.records.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = DesignTokens.Spacing.xxxl),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = colors.textMuted
                            )
                            Spacer(Modifier.height(DesignTokens.Spacing.md))
                            Text(
                                text = if (searchQuery.isNotBlank() || hasActiveFilters) 
                                    "没有找到匹配的记录" 
                                else 
                                    "暂无记录",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.records,
                    key = { it.id }
                ) { record ->
                    HistoryRecordItem(
                        record = record,
                        onDelete = { viewModel.deleteRecord(record) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    selectedMood: Int?,
    startDate: Long?,
    endDate: Long?,
    selectedSortOrder: SortOrder,
    onMoodSelected: (Int?) -> Unit,
    onDateRangeSelected: (Long?, Long?) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()) }
    val today = remember { System.currentTimeMillis() }

    var localStartDate by remember { mutableLongStateOf(startDate ?: today) }
    var localEndDate by remember { mutableLongStateOf(endDate ?: today) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    val moodOptions = listOf(
        5 to (Icons.Rounded.SentimentVerySatisfied to colors.moodVeryGood),
        4 to (Icons.Rounded.SentimentSatisfied to colors.moodGood),
        3 to (Icons.Rounded.SentimentNeutral to colors.moodNeutral),
        2 to (Icons.Rounded.SentimentDissatisfied to colors.moodBad),
        1 to (Icons.Rounded.SentimentVeryDissatisfied to colors.moodVeryBad)
    )

    if (showStartDatePicker) {
        StyledDatePickerDialog(
            initialDate = localStartDate,
            onDateSelected = { millis ->
                localStartDate = millis
                onDateRangeSelected(localStartDate, localEndDate)
                showStartDatePicker = false
            },
            onDismiss = { showStartDatePicker = false }
        )
    }

    if (showEndDatePicker) {
        StyledDatePickerDialog(
            initialDate = localEndDate,
            onDateSelected = { millis ->
                localEndDate = millis
                onDateRangeSelected(localStartDate, localEndDate)
                showEndDatePicker = false
            },
            onDismiss = { showEndDatePicker = false }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bgSecondary,
        shape = RoundedCornerShape(topStart = DesignTokens.Radius.xl, topEnd = DesignTokens.Radius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.Spacing.lg)
                .padding(bottom = DesignTokens.Spacing.xxl)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "筛选与排序",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                TextButton(onClick = {
                    onReset()
                    localStartDate = today
                    localEndDate = today
                }) {
                    Text("重置", color = colors.accentPrimary, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Text(
                "心情",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textMuted
            )
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                MoodIconChip(
                    mood = null,
                    icon = Icons.Rounded.SelectAll,
                    selected = selectedMood == null,
                    onClick = { onMoodSelected(null) }
                )
                moodOptions.forEach { (mood, pair) ->
                    val (icon, color) = pair
                    MoodIconChip(
                        mood = mood,
                        icon = icon,
                        selected = selectedMood == mood,
                        selectedColor = color,
                        onClick = { onMoodSelected(if (selectedMood == mood) null else mood) }
                    )
                }
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Text(
                "时间范围",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textMuted
            )
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "开始日期",
                        fontSize = 10.sp,
                        color = colors.textMuted
                    )
                    Spacer(Modifier.height(DesignTokens.Spacing.xs))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(colors.bgTertiary)
                            .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.md))
                            .clickable { showStartDatePicker = true }
                            .padding(DesignTokens.Spacing.md),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                        ) {
                            Icon(
                                Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = colors.textSecondary
                            )
                            Text(
                                dateFormat.format(Date(localStartDate)),
                                fontSize = 13.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "结束日期",
                        fontSize = 10.sp,
                        color = colors.textMuted
                    )
                    Spacer(Modifier.height(DesignTokens.Spacing.xs))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(colors.bgTertiary)
                            .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.md))
                            .clickable { showEndDatePicker = true }
                            .padding(DesignTokens.Spacing.md),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                        ) {
                            Icon(
                                Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = colors.textSecondary
                            )
                            Text(
                                dateFormat.format(Date(localEndDate)),
                                fontSize = 13.sp,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Text(
                "排序",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textMuted
            )
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                FilterChip(
                    selected = selectedSortOrder == SortOrder.NEWEST_FIRST,
                    label = "最新优先",
                    onClick = { onSortOrderSelected(SortOrder.NEWEST_FIRST) }
                )
                FilterChip(
                    selected = selectedSortOrder == SortOrder.OLDEST_FIRST,
                    label = "最早优先",
                    onClick = { onSortOrderSelected(SortOrder.OLDEST_FIRST) }
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.xl))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight.md),
                shape = RoundedCornerShape(DesignTokens.Radius.lg),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accentPrimary)
            ) {
                Text("完成", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StyledDatePickerDialog(
    initialDate: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            headlineContentColor = colors.textPrimary,
            weekdayContentColor = colors.textSecondary,
            subheadContentColor = colors.textMuted,
            yearContentColor = colors.textPrimary,
            currentYearContentColor = colors.accentPrimary,
            selectedYearContentColor = Color.White,
            selectedYearContainerColor = colors.accentPrimary,
            selectedDayContentColor = Color.White,
            selectedDayContainerColor = colors.accentPrimary,
            todayContentColor = colors.accentPrimary,
            todayDateBorderColor = colors.accentPrimary,
            dayContentColor = colors.textPrimary,
            disabledDayContentColor = colors.textMuted.copy(alpha = 0.5f),
            disabledSelectedDayContentColor = Color.White.copy(alpha = 0.5f),
            disabledSelectedDayContainerColor = colors.accentPrimary.copy(alpha = 0.5f)
        ),
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = millis
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onDateSelected(calendar.timeInMillis)
                    }
                }
            ) {
                Text("确定", color = colors.accentPrimary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.textSecondary)
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            title = {
                Text(
                    "选择日期",
                    modifier = Modifier.padding(DesignTokens.Spacing.lg),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            headline = {
                val dateFormat = remember { SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()) }
                datePickerState.selectedDateMillis?.let { millis ->
                    Text(
                        dateFormat.format(Date(millis)),
                        modifier = Modifier.padding(horizontal = DesignTokens.Spacing.lg),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                }
            }
        )
    }
}

@Composable
private fun MoodIconChip(
    mood: Int?,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    selectedColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = appColors()
    val chipColor = selectedColor ?: colors.accentPrimary

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (selected) chipColor.copy(alpha = 0.18f) else colors.bgTertiary)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) chipColor else colors.borderDefault,
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(DesignTokens.IconSize.lg),
            tint = if (selected) chipColor else colors.textMuted
        )
    }
}

@Composable
private fun FilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val colors = appColors()

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(DesignTokens.Radius.full))
            .background(if (selected) colors.accentPrimary else colors.bgTertiary)
            .border(
                width = 1.dp,
                color = if (selected) colors.accentPrimary else colors.borderDefault,
                shape = RoundedCornerShape(DesignTokens.Radius.full)
            )
            .clickable { onClick() }
            .padding(horizontal = DesignTokens.Spacing.md, vertical = DesignTokens.Spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else colors.textSecondary
        )
    }
}

@Composable
private fun HistoryRecordItem(
    record: Record,
    modifier: Modifier = Modifier,
    onDelete: () -> Unit = {}
) {
    val colors = appColors()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val moodColor = when (record.mood) {
        1 -> colors.moodVeryBad
        2 -> colors.moodBad
        3 -> colors.moodNeutral
        4 -> colors.moodGood
        5 -> colors.moodVeryGood
        else -> colors.moodNeutral
    }

    val dateFormat = remember { SimpleDateFormat("MM月dd日 HH:mm", Locale.getDefault()) }
    val formattedDate = remember(record.timestamp) { dateFormat.format(Date(record.timestamp)) }

    val tags = record.tags?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除记录") },
            text = { Text("确定要删除这条记录吗？此操作无法撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.danger)
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.borderDefault.copy(alpha = 0.4f),
                        colors.borderSubtle.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(moodColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (record.mood) {
                    1 -> Icons.Rounded.SentimentVeryDissatisfied
                    2 -> Icons.Rounded.SentimentDissatisfied
                    3 -> Icons.Rounded.SentimentNeutral
                    4 -> Icons.Rounded.SentimentSatisfied
                    5 -> Icons.Rounded.SentimentVerySatisfied
                    else -> Icons.Rounded.SentimentNeutral
                },
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.xl),
                tint = moodColor
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.lg))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                Text(
                    text = formattedDate,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    letterSpacing = 0.2.sp
                )
                record.duration?.let { dur ->
                    if (dur > 0) {
                        Box(
                            modifier = Modifier
                                .background(colors.bgTertiary, RoundedCornerShape(DesignTokens.Radius.xs))
                                .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs)
                        ) {
                            Text(
                                text = "${dur}分钟",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }

            record.note?.let { note ->
                if (note.isNotBlank()) {
                    Spacer(Modifier.height(DesignTokens.Spacing.xs))
                    Text(
                        text = note,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(DesignTokens.Spacing.sm))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
                ) {
                    tags.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(colors.accentPrimary.copy(alpha = 0.08f), RoundedCornerShape(DesignTokens.Radius.full))
                                .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.accentPrimary
                            )
                        }
                    }
                    if (tags.size > 3) {
                        Text(
                            text = "+${tags.size - 3}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted,
                            modifier = Modifier.padding(horizontal = DesignTokens.Spacing.xs)
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = { showDeleteConfirm = true },
            modifier = Modifier.size(DesignTokens.IconSize.lg)
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "删除",
                tint = colors.textMuted
            )
        }
    }
}
