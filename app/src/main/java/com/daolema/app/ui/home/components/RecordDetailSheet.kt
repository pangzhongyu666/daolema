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
import androidx.compose.material.icons.rounded.Add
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
import com.daolema.app.ui.components.AppPrimaryButton
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val defaultPresetTags = listOf(
    "压力大", "无聊", "睡前", "独处", "情绪低落"
)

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
    presetTags: List<String> = defaultPresetTags
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    var sliderPos by remember { mutableFloatStateOf(minutesToPosition(10)) }
    var mood by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var customTagInput by remember { mutableStateOf("") }
    var isAddingCustomTag by remember { mutableStateOf(false) }

    val durationMinutes = positionToMinutes(sliderPos)
    val moodItemsList = moodItems()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val effectivePresetTags = presetTags.ifEmpty { defaultPresetTags }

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
            Text(
                text = "记下这一次",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )

            // 时长
            SheetSection(label = "持续时长") {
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
                            text = "$durationMinutes",
                            style = AppTextStyles.TabularDigit,
                            fontSize = 28.sp,
                            color = colors.accentPrimary
                        )
                        Text(
                            text = "分钟",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Text(
                        text = "拖动调整（1–90 分钟）",
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
                Slider(
                    value = sliderPos,
                    onValueChange = { sliderPos = it },
                    valueRange = 0f..1f,
                    colors = sliderColors
                )
            }

            // 心情
            SheetSection(label = "此刻心情") {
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
            SheetSection(label = "场景标签") {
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
                                placeholder = { Text("输入自定义标签", fontSize = 13.sp, color = colors.textMuted) },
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
                                    val trimmed = customTagInput.trim()
                                    if (trimmed.isNotEmpty()) {
                                        selectedTags = selectedTags + trimmed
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
            SheetSection(label = "随手记") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    placeholder = {
                        Text(
                            text = "写下当时的触发因素或想法（选填）...",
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
                text = "保存记录",
                onClick = {
                    val timestamp = initialTimestamp ?: System.currentTimeMillis()
                    onConfirm(
                        timestamp,
                        durationMinutes,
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
