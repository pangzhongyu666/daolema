package com.daolema.app.ui.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Record
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.ui.components.AppPrimaryButton
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val defaultPresetTags = AppPreferences.DEFAULT_TAGS

private data class MoodItem(
    val icon: ImageVector,
    val label: String,
    val color: Color
)

@Composable
private fun moodItems(): List<MoodItem> {
    val colors = appColors()
    return listOf(
        MoodItem(Icons.Rounded.SentimentVeryDissatisfied, "低落", colors.moodVeryBad),
        MoodItem(Icons.Rounded.SentimentDissatisfied, "沮丧", colors.moodBad),
        MoodItem(Icons.Rounded.SentimentNeutral, "平静", colors.moodNeutral),
        MoodItem(Icons.Rounded.SentimentSatisfied, "不错", colors.moodGood),
        MoodItem(Icons.Rounded.SentimentVerySatisfied, "舒畅", colors.moodVeryGood),
    )
}

private fun positionToMinutes(pos: Float): Int {
    val clamped = pos.coerceIn(0f, 1f)
    val minutesF = 1f + 89f * (clamped * clamped)
    return minutesF.roundToInt().coerceIn(1, 90)
}

private fun minutesToPosition(minutes: Int): Float {
    val m = minutes.coerceIn(1, 90)
    val ratio = (m - 1) / 89f
    return sqrt(ratio).coerceIn(0f, 1f)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordDetailSheet(
    onDismiss: () -> Unit,
    onConfirm: (timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) -> Unit,
    initialTimestamp: Long? = null,
    allowTimeEdit: Boolean = false,
    editingRecord: Record? = null,
    presetTags: List<String> = defaultPresetTags,
    onAddCustomTag: ((String) -> Unit)? = null
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val isEditing = editingRecord != null
    val effectiveAllowTimeEdit = allowTimeEdit || isEditing

    var hasDuration by remember(editingRecord?.id) {
        mutableStateOf(if (isEditing) (editingRecord?.duration ?: 0) > 0 else true)
    }
    var sliderPos by remember(editingRecord?.id) {
        mutableFloatStateOf(minutesToPosition(editingRecord?.duration?.takeIf { it > 0 } ?: 10))
    }
    var mood by remember(editingRecord?.id) { mutableIntStateOf(editingRecord?.mood ?: 0) }
    var note by remember(editingRecord?.id) { mutableStateOf(editingRecord?.note ?: "") }
    var selectedTags by remember(editingRecord?.id) {
        mutableStateOf(
            editingRecord?.tags
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet()
        )
    }
    var customTagInput by remember { mutableStateOf("") }
    var isAddingCustomTag by remember { mutableStateOf(false) }

    val baseTimestamp = editingRecord?.timestamp ?: initialTimestamp ?: System.currentTimeMillis()
    val initialCal = remember(editingRecord?.id, initialTimestamp) {
        Calendar.getInstance().apply { timeInMillis = baseTimestamp }
    }
    var selectedDateMillis by remember(editingRecord?.id, initialTimestamp) { mutableLongStateOf(baseTimestamp) }
    var selectedHour by remember(editingRecord?.id, initialTimestamp) { mutableIntStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(editingRecord?.id, initialTimestamp) { mutableIntStateOf(initialCal.get(Calendar.MINUTE)) }
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }

    val durationMinutes = positionToMinutes(sliderPos)
    val moodItemsList = moodItems()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val effectivePresetTags = presetTags.ifEmpty { defaultPresetTags }
    val dateLabel = remember(selectedDateMillis) {
        SimpleDateFormat("yyyy 年 MM 月 dd 日", Locale.getDefault()).format(Date(selectedDateMillis))
    }

    if (showDatePickerDialog) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            colors = DatePickerDefaults.colors(containerColor = colors.bgSecondary),
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDateMillis = millis
                        }
                        showDatePickerDialog = false
                    }
                ) {
                    Text("确定", color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("取消", color = colors.textSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePickerDialog) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            title = { Text("选择时间", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = colors.bgTertiary,
                            selectorColor = colors.accentPrimary,
                            containerColor = colors.bgSecondary,
                            timeSelectorSelectedContainerColor = colors.accentPrimary.copy(alpha = 0.18f),
                            timeSelectorUnselectedContainerColor = colors.bgTertiary,
                            timeSelectorSelectedContentColor = colors.accentPrimary,
                            timeSelectorUnselectedContentColor = colors.textPrimary,
                            clockDialSelectedContentColor = Color.White,
                            clockDialUnselectedContentColor = colors.textPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        showTimePickerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(DesignTokens.Radius.md)
                ) {
                    Text("确定", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("取消", color = colors.textSecondary)
                }
            },
            shape = RoundedCornerShape(DesignTokens.Radius.xl)
        )
    }

    val sliderColors = SliderDefaults.colors(
        thumbColor = colors.accentPrimary,
        activeTrackColor = colors.accentPrimary,
        inactiveTrackColor = colors.bgTertiary
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bgSecondary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(colors.textMuted.copy(alpha = 0.35f), CircleShape)
            )
        },
        shape = RoundedCornerShape(topStart = DesignTokens.Radius.xl, topEnd = DesignTokens.Radius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = DesignTokens.Spacing.xl)
                .padding(bottom = DesignTokens.Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        isEditing -> "编辑"
                        allowTimeEdit -> "补记"
                        else -> "记一次"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                if (effectiveAllowTimeEdit) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                            .then(
                                if (isEditing) Modifier.clickable { showDatePickerDialog = true }
                                else Modifier
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isEditing) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "修改日期",
                                modifier = Modifier.size(13.dp),
                                tint = colors.accentPrimary
                            )
                        }
                        Text(
                            text = dateLabel,
                            fontSize = 12.sp,
                            fontWeight = if (isEditing) FontWeight.Medium else FontWeight.Normal,
                            color = if (isEditing) colors.accentPrimary else colors.textSecondary
                        )
                    }
                }
            }

            // 补记/编辑模式下可选择具体时刻（含快捷时段芯片 + 自定义时间选择）
            if (effectiveAllowTimeEdit) {
                SheetSection(label = "时间") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(colors.bgTertiary.copy(alpha = 0.7f))
                            .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.md))
                            .clickable { showTimePickerDialog = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute),
                                style = AppTextStyles.TabularDigit,
                                fontSize = 17.sp,
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = "修改",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.accentPrimary
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    val quickTimes = listOf(
                        "凌晨" to (1 to 30),
                        "清晨" to (7 to 30),
                        "午间" to (12 to 30),
                        "傍晚" to (18 to 30),
                        "睡前" to (23 to 0)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickTimes.forEach { (label, hm) ->
                            val isActive = selectedHour == hm.first && selectedMinute == hm.second
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 32.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                                    .background(if (isActive) colors.accentPrimary.copy(alpha = 0.16f) else colors.bgTertiary.copy(alpha = 0.55f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isActive) colors.accentPrimary.copy(alpha = 0.45f) else colors.borderSubtle,
                                        shape = RoundedCornerShape(DesignTokens.Radius.sm)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedHour = hm.first
                                        selectedMinute = hm.second
                                    }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isActive) colors.accentPrimary else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 时长
            SheetSection(label = "时长") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (hasDuration) "$durationMinutes" else "未填",
                            style = AppTextStyles.TabularDigit,
                            fontSize = if (hasDuration) 28.sp else 20.sp,
                            color = if (hasDuration) colors.accentPrimary else colors.textMuted
                        )
                        if (hasDuration) {
                            Text(
                                text = "分钟",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "1–90 分钟",
                            fontSize = 11.sp,
                            color = colors.textMuted
                        )
                        if (isEditing && hasDuration) {
                            Text(
                                text = "清除",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DesignTokens.Radius.xs))
                                    .clickable { hasDuration = false }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Slider(
                    value = sliderPos,
                    onValueChange = {
                        sliderPos = it
                        hasDuration = true
                    },
                    valueRange = 0f..1f,
                    colors = sliderColors
                )
            }

            // 心情
            SheetSection(label = "心情") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                ) {
                    moodItemsList.forEachIndexed { index, item ->
                        val isSelected = mood == index + 1
                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.06f else 1f,
                            animationSpec = AppMotion.playfulSpring(),
                            label = "mood_scale_$index"
                        )
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) item.color.copy(alpha = 0.16f) else colors.bgTertiary.copy(alpha = 0.6f),
                            animationSpec = AppMotion.quickFade(160),
                            label = "mood_bg_$index"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .scale(scale)
                                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                .background(bg)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) item.color.copy(alpha = 0.55f) else colors.borderSubtle,
                                    shape = RoundedCornerShape(DesignTokens.Radius.md)
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.RadioButton
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    mood = if (isSelected) 0 else index + 1
                                }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(22.dp),
                                tint = if (isSelected) item.color else colors.textMuted
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) item.color else colors.textMuted
                            )
                        }
                    }
                }
            }

            // 场景标签
            SheetSection(label = "标签") {
                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        effectivePresetTags.forEach { tag ->
                            val isOn = tag in selectedTags
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(
                                        if (isOn) colors.accentPrimary.copy(alpha = 0.16f) else colors.bgTertiary.copy(alpha = 0.65f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isOn) colors.accentPrimary.copy(alpha = 0.45f) else colors.borderSubtle,
                                        shape = RoundedCornerShape(DesignTokens.Radius.full)
                                    )
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedTags = if (isOn) selectedTags - tag else selectedTags + tag
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 12.sp,
                                    fontWeight = if (isOn) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isOn) colors.accentPrimary else colors.textSecondary
                                )
                            }
                        }

                        selectedTags.filter { it !in effectivePresetTags }.forEach { customTag ->
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 34.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(colors.accentPrimary.copy(alpha = 0.16f))
                                    .border(1.dp, colors.accentPrimary.copy(alpha = 0.45f), RoundedCornerShape(DesignTokens.Radius.full))
                                    .clickable { selectedTags = selectedTags - customTag }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = customTag,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.accentPrimary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "移除标签",
                                    modifier = Modifier.size(14.dp),
                                    tint = colors.accentPrimary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                .background(colors.bgTertiary.copy(alpha = 0.5f))
                                .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.full))
                                .clickable { isAddingCustomTag = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = colors.textSecondary
                            )
                            Text(
                                text = "自定义",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    }

                    if (isAddingCustomTag) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customTagInput,
                                onValueChange = { if (it.length <= 16) customTagInput = it },
                                placeholder = { Text("新标签", fontSize = 13.sp, color = colors.textMuted) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                textStyle = TextStyle(fontSize = 13.sp, color = colors.textPrimary),
                                shape = RoundedCornerShape(DesignTokens.Radius.md),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = colors.bgTertiary.copy(alpha = 0.5f),
                                    focusedContainerColor = colors.bgTertiary.copy(alpha = 0.5f),
                                    unfocusedBorderColor = colors.borderDefault,
                                    focusedBorderColor = colors.accentPrimary,
                                    cursorColor = colors.accentPrimary
                                )
                            )
                            TextButton(
                                onClick = {
                                    val trimmed = customTagInput.trim().replace(",", " ")
                                    if (trimmed.isNotEmpty()) {
                                        selectedTags = selectedTags + trimmed
                                        onAddCustomTag?.invoke(trimmed)
                                        customTagInput = ""
                                        isAddingCustomTag = false
                                    }
                                },
                                enabled = customTagInput.isNotBlank()
                            ) {
                                Text("添加", fontWeight = FontWeight.SemiBold)
                            }
                            IconButton(
                                onClick = {
                                    customTagInput = ""
                                    isAddingCustomTag = false
                                }
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "取消", tint = colors.textMuted)
                            }
                        }
                    }
                }
            }

            // 备注
            SheetSection(label = "备注") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    placeholder = {
                        Text(
                            text = "随手记点什么（选填）",
                            color = colors.textMuted,
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 84.dp),
                    maxLines = 4,
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = colors.bgTertiary.copy(alpha = 0.55f),
                        focusedContainerColor = colors.bgTertiary.copy(alpha = 0.75f),
                        unfocusedBorderColor = colors.borderDefault,
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedTextColor = colors.textPrimary,
                        focusedTextColor = colors.textPrimary,
                        cursorColor = colors.accentPrimary
                    )
                )
            }

            AppPrimaryButton(
                text = "保存",
                onClick = {
                    val timestamp = when {
                        effectiveAllowTimeEdit -> {
                            val now = System.currentTimeMillis()
                            Calendar.getInstance().apply {
                                timeInMillis = selectedDateMillis
                                set(Calendar.HOUR_OF_DAY, selectedHour)
                                set(Calendar.MINUTE, selectedMinute)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis.coerceAtMost(now)
                        }
                        initialTimestamp != null -> initialTimestamp
                        else -> System.currentTimeMillis()
                    }
                    onConfirm(
                        timestamp,
                        if (hasDuration) durationMinutes else null,
                        if (mood > 0) mood else null,
                        note.takeIf { it.isNotBlank() },
                        selectedTags.toList()
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SheetSection(label: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = appColors()
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        content()
    }
}
