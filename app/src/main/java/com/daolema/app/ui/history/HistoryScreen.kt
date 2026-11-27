package com.daolema.app.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.AppIconButton
import com.daolema.app.ui.components.AppPrimaryButton
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.home.components.RecordDetailSheet
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showSearchBar by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36 }
    }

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
            onMoodSelected = viewModel::setMoodFilter,
            onDateRangeSelected = viewModel::setDateRange,
            onSortOrderSelected = viewModel::setSortOrder,
            onReset = viewModel::resetFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    uiState.editingRecord?.let { editing ->
        RecordDetailSheet(
            editingRecord = editing,
            presetTags = uiState.customTags,
            onAddCustomTag = viewModel::addCustomTag,
            onDismiss = viewModel::dismissEditRecord,
            onConfirm = { ts, dur, mood, note, tags ->
                viewModel.updateRecord(editing, ts, dur, mood, note, tags)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
            .padding(innerPadding)
    ) {
        CollapsibleTopBar(
            title = "记录",
            subtitle = "共 ${uiState.records.size} 条",
            isCollapsed = isScrolled,
            modifier = Modifier.statusBarsPadding(),
            trailing = {
                AppIconButton(
                    icon = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "搜索记录",
                    isActive = showSearchBar,
                    onClick = {
                        showSearchBar = !showSearchBar
                        if (!showSearchBar && uiState.searchQuery.isNotEmpty()) {
                            viewModel.search("")
                        }
                    }
                )
                Box {
                    AppIconButton(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "筛选与排序",
                        isActive = hasActiveFilters,
                        onClick = { showFilterSheet = true }
                    )
                }
            }
        )

        AnimatedVisibility(
            visible = showSearchBar,
            enter = expandVertically(AppMotion.snappySpring()) + fadeIn(AppMotion.quickFade(180)),
            exit = shrinkVertically(AppMotion.snappySpring()) + fadeOut(AppMotion.quickFade(140))
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::search,
                placeholder = { Text("搜索备注或标签", fontSize = 14.sp, color = colors.textMuted) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textMuted) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.search("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "清除", tint = colors.textMuted)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DesignTokens.Spacing.lg)
                    .padding(bottom = DesignTokens.Spacing.sm),
                shape = RoundedCornerShape(DesignTokens.Radius.lg),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accentPrimary,
                    unfocusedBorderColor = colors.borderDefault,
                    focusedContainerColor = colors.bgSecondary,
                    unfocusedContainerColor = colors.bgSecondary,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    cursorColor = colors.accentPrimary
                )
            )
        }

        if (hasActiveFilters) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DesignTokens.Spacing.lg)
                    .padding(bottom = DesignTokens.Spacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "已筛选",
                    fontSize = 12.sp,
                    color = colors.accentPrimary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "重置",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                        .clickable { viewModel.resetFilters() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
            contentPadding = PaddingValues(
                start = DesignTokens.Spacing.lg,
                end = DesignTokens.Spacing.lg,
                top = 4.dp,
                bottom = DesignTokens.Spacing.xxl
            )
        ) {
            if (uiState.records.isEmpty()) {
                item(key = "empty_history") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                            tint = colors.textDisabled
                        )
                        Spacer(Modifier.height(DesignTokens.Spacing.md))
                        Text(
                            text = if (uiState.searchQuery.isNotBlank() || hasActiveFilters)
                                "无匹配记录"
                            else
                                "暂无记录",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted
                        )
                    }
                }
            } else {
                items(
                    items = uiState.records,
                    key = { it.id }
                ) { record ->
                    HistoryRecordItem(
                        record = record,
                        onEdit = { viewModel.startEditRecord(record) },
                        onDelete = { viewModel.deleteRecord(record) },
                        modifier = Modifier.animateItem()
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

    var localStartDate by remember(startDate) { mutableStateOf(startDate) }
    var localEndDate by remember(endDate) { mutableStateOf(endDate) }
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
            initialDate = localStartDate ?: today,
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
            initialDate = localEndDate ?: today,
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
                .padding(horizontal = DesignTokens.Spacing.xl)
                .padding(bottom = DesignTokens.Spacing.xxl)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("筛选与排序", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                TextButton(
                    onClick = {
                        onReset()
                        localStartDate = null
                        localEndDate = null
                    }
                ) {
                    Text("重置", color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(DesignTokens.Spacing.md))

            Text("按心情", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MoodIconChip(
                    icon = Icons.Rounded.SelectAll,
                    contentDescription = "全部心情",
                    selected = selectedMood == null,
                    onClick = { onMoodSelected(null) }
                )
                moodOptions.forEach { (mood, pair) ->
                    val (icon, color) = pair
                    MoodIconChip(
                        icon = icon,
                        contentDescription = "心情 $mood",
                        selected = selectedMood == mood,
                        selectedColor = color,
                        onClick = { onMoodSelected(if (selectedMood == mood) null else mood) }
                    )
                }
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Text("时间范围", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                DateRangeButton(
                    label = "开始日期",
                    text = localStartDate?.let { dateFormat.format(Date(it)) } ?: "不限",
                    onClick = { showStartDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                DateRangeButton(
                    label = "结束日期",
                    text = localEndDate?.let { dateFormat.format(Date(it)) } ?: "不限",
                    onClick = { showEndDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Text("排序方式", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
            Spacer(Modifier.height(DesignTokens.Spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                SortChip(
                    selected = selectedSortOrder == SortOrder.NEWEST_FIRST,
                    label = "最新优先",
                    onClick = { onSortOrderSelected(SortOrder.NEWEST_FIRST) }
                )
                SortChip(
                    selected = selectedSortOrder == SortOrder.OLDEST_FIRST,
                    label = "最早优先",
                    onClick = { onSortOrderSelected(SortOrder.OLDEST_FIRST) }
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.xl))

            AppPrimaryButton(
                text = "完成",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DateRangeButton(
    label: String,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    Column(modifier = modifier) {
        Text(label, fontSize = 11.sp, color = colors.textMuted)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                .background(colors.bgTertiary)
                .border(1.dp, colors.borderSubtle, RoundedCornerShape(DesignTokens.Radius.md))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Rounded.CalendarToday,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = colors.textSecondary
            )
            Text(text = text, fontSize = 13.sp, color = colors.textPrimary)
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
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = colors.bgSecondary),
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
                Text("确定", color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.textSecondary)
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
private fun MoodIconChip(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    selectedColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = appColors()
    val chipColor = selectedColor ?: colors.accentPrimary

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (selected) chipColor.copy(alpha = 0.16f) else colors.bgTertiary)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) chipColor else colors.borderSubtle,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp),
            tint = if (selected) chipColor else colors.textMuted
        )
    }
}

@Composable
private fun SortChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val colors = appColors()
    Box(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(DesignTokens.Radius.full))
            .background(if (selected) colors.accentPrimary else colors.bgTertiary)
            .border(
                width = 1.dp,
                color = if (selected) colors.accentPrimary else colors.borderSubtle,
                shape = RoundedCornerShape(DesignTokens.Radius.full)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color.White else colors.textSecondary
        )
    }
}

@Composable
private fun HistoryRecordItem(
    record: Record,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit = {},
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

    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }
    val formattedDate = remember(record.timestamp) { dateFormat.format(Date(record.timestamp)) }
    val tags = remember(record.tags) {
        record.tags?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("删除这条记录？", fontWeight = FontWeight.Bold) },
            text = { Text("删除后将同步重算连续天数，且无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.danger)
                ) {
                    Text("删除", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消", color = colors.textSecondary)
                }
            }
        )
    }

    AppCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onEdit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = DesignTokens.Spacing.lg, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(moodColor.copy(alpha = 0.13f)),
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
                    modifier = Modifier.size(22.dp),
                    tint = moodColor
                )
            }

            Spacer(Modifier.width(DesignTokens.Spacing.md))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formattedDate,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    record.duration?.takeIf { it > 0 }?.let { dur ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DesignTokens.Radius.xs))
                                .background(colors.bgTertiary)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${dur} 分钟",
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                record.note?.takeIf { it.isNotBlank() }?.let { note ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note,
                        fontSize = 13.sp,
                        color = colors.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tags.take(3).forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(colors.accentPrimary.copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.accentPrimary
                                )
                            }
                        }
                        if (tags.size > 3) {
                            Text(
                                text = "+${tags.size - 3}",
                                fontSize = 11.sp,
                                color = colors.textMuted,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.size(DesignTokens.TouchTarget.min)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "删除记录",
                    modifier = Modifier.size(20.dp),
                    tint = colors.textMuted
                )
            }
        }
    }
}
