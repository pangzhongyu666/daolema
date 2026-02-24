package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val presetTags = listOf(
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
        MoodItem(Icons.Rounded.SentimentVeryDissatisfied, "极差", colors.moodVeryBad),
        MoodItem(Icons.Rounded.SentimentDissatisfied, "沮丧", colors.moodBad),
        MoodItem(Icons.Rounded.SentimentNeutral, "一般", colors.moodNeutral),
        MoodItem(Icons.Rounded.SentimentSatisfied, "良好", colors.moodGood),
        MoodItem(Icons.Rounded.SentimentVerySatisfied, "很好", colors.moodVeryGood),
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
    initialTimestamp: Long? = null
) {
    val colors = appColors()
    var sliderPos by remember { mutableFloatStateOf(minutesToPosition(5)) }
    var mood by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }
    var customTagInput by remember { mutableStateOf("") }
    var isAddingCustomTag by remember { mutableStateOf(false) }

    val durationMinutes = positionToMinutes(sliderPos)
    val moodItemsList = moodItems()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val sliderColors = SliderDefaults.colors(
        thumbColor = colors.accentPrimary,
        activeTrackColor = colors.accentPrimary,
        inactiveTrackColor = colors.textMuted.copy(alpha = 0.15f)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bgSecondary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = DesignTokens.Spacing.sm, bottom = DesignTokens.Spacing.xs)
                    .size(width = 36.dp, height = 4.dp)
                    .background(colors.textMuted.copy(alpha = 0.3f), CircleShape)
            )
        },
        shape = RoundedCornerShape(topStart = DesignTokens.Radius.xl, topEnd = DesignTokens.Radius.xl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.Spacing.lg)
                .padding(bottom = DesignTokens.Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                "记录",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.padding(bottom = DesignTokens.Spacing.md)
            )

            SheetSectionCompact(label = "导管时长") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)) {
                        Text(
                            text = "${durationMinutes}",
                            fontWeight = FontWeight.Medium,
                            fontSize = 24.sp,
                            color = colors.accentPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("分钟", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textSecondary)
                    }
                    Text("拖动调整（1-90分钟）", fontSize = 9.sp, color = colors.textMuted)
                }
                Slider(
                    value = sliderPos,
                    onValueChange = { sliderPos = it },
                    valueRange = 0f..1f,
                    colors = sliderColors,
                    modifier = Modifier.padding(top = DesignTokens.Spacing.xs)
                )
            }

            SheetSectionCompact(label = "此刻心情") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                ) {
                    moodItemsList.forEachIndexed { index, item ->
                        val isSelected = mood == index + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                .background(
                                    if (isSelected) item.color.copy(0.18f) else colors.bgTertiary.copy(alpha = 0.5f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) item.color.copy(0.35f) else colors.borderDefault,
                                    RoundedCornerShape(DesignTokens.Radius.md)
                                )
                                .clickable { mood = if (isSelected) 0 else index + 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(DesignTokens.IconSize.lg),
                                tint = if (isSelected) item.color else colors.textMuted
                            )
                        }
                    }
                }
            }

            SheetSectionCompact(label = "场景标签") {
                Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                    ) {
                        presetTags.forEach { tag ->
                            val isOn = tag in selectedTags
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                                    .background(
                                        if (isOn) colors.accentPrimary.copy(0.15f) else colors.bgTertiary.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isOn) colors.accentPrimary.copy(0.3f) else colors.borderDefault,
                                        RoundedCornerShape(DesignTokens.Radius.sm)
                                    )
                                    .clickable {
                                        selectedTags = if (isOn) selectedTags - tag else selectedTags + tag
                                    }
                                    .padding(horizontal = DesignTokens.Spacing.md, vertical = DesignTokens.Spacing.xs)
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isOn) colors.accentPrimary else colors.textSecondary
                                )
                            }
                        }
                        
                        selectedTags.filter { it !in presetTags }.forEach { customTag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                                    .background(colors.accentPrimary.copy(0.15f))
                                    .border(
                                        1.dp,
                                        colors.accentPrimary.copy(0.3f),
                                        RoundedCornerShape(DesignTokens.Radius.sm)
                                    )
                                    .padding(horizontal = DesignTokens.Spacing.md, vertical = DesignTokens.Spacing.xs)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
                                ) {
                                    Text(
                                        text = customTag,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.accentPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "移除",
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable { selectedTags = selectedTags - customTag },
                                        tint = colors.accentPrimary
                                    )
                                }
                            }
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                                .background(colors.bgTertiary.copy(alpha = 0.5f))
                                .border(
                                    1.dp,
                                    colors.borderDefault,
                                    RoundedCornerShape(DesignTokens.Radius.sm)
                                )
                                .clickable { isAddingCustomTag = true }
                                .padding(horizontal = DesignTokens.Spacing.md, vertical = DesignTokens.Spacing.xs),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = colors.textMuted
                                )
                                Text(
                                    text = "自定义",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textMuted
                                )
                            }
                        }
                    }
                    
                    if (isAddingCustomTag) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customTagInput,
                                onValueChange = { customTagInput = it },
                                placeholder = { 
                                    Text(
                                        "输入标签...", 
                                        fontSize = 12.sp, 
                                        color = colors.textMuted 
                                    ) 
                                },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 12.sp,
                                    color = colors.textPrimary
                                ),
                                shape = RoundedCornerShape(DesignTokens.Radius.sm),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = colors.bgTertiary.copy(alpha = 0.3f),
                                    focusedContainerColor = colors.bgTertiary.copy(alpha = 0.3f),
                                    unfocusedBorderColor = colors.borderDefault,
                                    focusedBorderColor = colors.accentPrimary,
                                    cursorColor = colors.accentPrimary
                                )
                            )
                            
                            TextButton(
                                onClick = {
                                    if (customTagInput.isNotBlank()) {
                                        selectedTags = selectedTags + customTagInput.trim()
                                        customTagInput = ""
                                        isAddingCustomTag = false
                                    }
                                },
                                enabled = customTagInput.isNotBlank(),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = colors.accentPrimary,
                                    disabledContentColor = colors.textMuted
                                )
                            ) {
                                Text("添加", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            
                            IconButton(
                                onClick = {
                                    customTagInput = ""
                                    isAddingCustomTag = false
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "取消",
                                    modifier = Modifier.size(16.dp),
                                    tint = colors.textMuted
                                )
                            }
                        }
                    }
                }
            }

            SheetSectionCompact(label = "备注") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    placeholder = {
                        Text(
                            "记录感受或触发因素...",
                            color = colors.textMuted,
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(72.dp),
                    maxLines = 3,
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = colors.bgTertiary.copy(alpha = 0.5f),
                        focusedContainerColor = colors.accentPrimary.copy(alpha = 0.04f),
                        unfocusedBorderColor = colors.borderDefault,
                        focusedBorderColor = colors.accentPrimary.copy(alpha = 0.35f),
                        unfocusedTextColor = colors.textPrimary,
                        focusedTextColor = colors.textPrimary,
                        cursorColor = colors.accentPrimary
                    )
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.sm))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight.md)
                    .clip(RoundedCornerShape(DesignTokens.Radius.lg))
                    .background(brush = colors.primaryGradient)
                    .clickable {
                        val timestamp = initialTimestamp ?: System.currentTimeMillis()
                        onConfirm(
                            timestamp,
                            durationMinutes,
                            if (mood > 0) mood else null,
                            note.takeIf { it.isNotBlank() },
                            selectedTags.toList()
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "确认记录",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(Modifier.height(DesignTokens.Spacing.md))
        }
    }
}

@Composable
private fun SheetSectionCompact(label: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = appColors()
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = DesignTokens.Spacing.sm)) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textMuted,
            modifier = Modifier.padding(bottom = DesignTokens.Spacing.xs)
        )
        content()
    }
}
