package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.daolema.app.ui.theme.AppColors
import kotlin.math.roundToInt
import kotlin.math.sqrt

private val presetTags = listOf(
    "睡前", "午后", "清晨", "周末", "工作日", "压力大", "无聊", "饮酒后", "游戏后",
    "运动后", "约会", "通勤", "独处", "家庭聚会", "学习中", "看电影", "社交", "户外", "就医"
)

private data class MoodItem(
    val icon: ImageVector,
    val label: String,
    val color: Color
)

private val moodItems = listOf(
    MoodItem(Icons.Rounded.SentimentVeryDissatisfied, "极差", AppColors.MoodVeryBad),
    MoodItem(Icons.Rounded.SentimentDissatisfied, "沮丧", AppColors.MoodBad),
    MoodItem(Icons.Rounded.SentimentNeutral, "一般", AppColors.MoodNeutral),
    MoodItem(Icons.Rounded.SentimentSatisfied, "良好", AppColors.MoodGood),
    MoodItem(Icons.Rounded.SentimentVerySatisfied, "很好", AppColors.MoodVeryGood),
)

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
    onConfirm: (timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) -> Unit
) {
    var sliderPos by remember { mutableFloatStateOf(minutesToPosition(5)) }
    var mood by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }

    val durationMinutes = positionToMinutes(sliderPos)

    val sliderColors = SliderDefaults.colors(
        thumbColor = AppColors.AccentPrimary,
        activeTrackColor = AppColors.AccentPrimary,
        inactiveTrackColor = Color.White.copy(0.08f)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppColors.SurfaceOverlay,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .background(Color.White.copy(0.15f), CircleShape)
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Row(
                modifier = Modifier.padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "详细记录",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.TextPrimary,
                    letterSpacing = (-0.02).sp
                )
            }

            SheetSection(label = "导管时长") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${durationMinutes}",
                            fontWeight = FontWeight.Medium,
                            fontSize = 28.sp,
                            color = AppColors.AccentPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("分钟", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
                    }
                    Text("拖动调整（1-90 分钟）", fontSize = 10.sp, color = AppColors.TextMuted)
                }
                Slider(
                    value = sliderPos,
                    onValueChange = { sliderPos = it },
                    valueRange = 0f..1f,
                    colors = sliderColors
                )
            }

            SheetSection(label = "此刻心情") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moodItems.forEachIndexed { index, item ->
                        val isSelected = mood == index + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (isSelected) item.color.copy(0.18f) else Color.White.copy(0.04f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) item.color.copy(0.35f) else Color.White.copy(0.07f),
                                    RoundedCornerShape(13.dp)
                                )
                                .clickable { mood = if (isSelected) 0 else index + 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = if (isSelected) item.color else AppColors.TextMuted
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moodItems.forEachIndexed { index, item ->
                        Text(
                            text = item.label,
                            modifier = Modifier.weight(1f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mood == index + 1) item.color else AppColors.TextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            SheetSection(label = "场景标签") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    presetTags.forEach { tag ->
                        val isOn = tag in selectedTags
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isOn) AppColors.AccentPrimary.copy(0.15f) else Color.White.copy(0.04f)
                                )
                                .border(
                                    1.dp,
                                    if (isOn) AppColors.AccentPrimary.copy(0.3f) else Color.White.copy(0.07f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedTags = if (isOn) selectedTags - tag else selectedTags + tag
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isOn) AppColors.AccentPrimary else AppColors.TextSecondary
                            )
                        }
                    }
                }
            }

            SheetSection(label = "备注") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    placeholder = {
                        Text(
                            "记录此刻的感受或触发因素...",
                            color = AppColors.TextMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White.copy(0.04f),
                        focusedContainerColor = AppColors.AccentPrimary.copy(0.04f),
                        unfocusedBorderColor = AppColors.BorderDefault,
                        focusedBorderColor = AppColors.AccentPrimary.copy(0.35f),
                        unfocusedTextColor = AppColors.TextPrimary,
                        focusedTextColor = AppColors.TextPrimary,
                        cursorColor = AppColors.AccentPrimary
                    )
                )
                Text(
                    text = "${note.length}/500",
                    fontSize = 10.sp,
                    color = AppColors.TextMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .wrapContentWidth(Alignment.End)
                )
            }

            Spacer(Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(brush = AppColors.PrimaryGradient)
                    .clickable {
                        onConfirm(
                            System.currentTimeMillis(),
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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.02.sp
                )
            }
        }
    }
}

@Composable
private fun SheetSection(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Text(
            text = label.uppercase(),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp,
            color = AppColors.TextMuted,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        content()
    }
}
