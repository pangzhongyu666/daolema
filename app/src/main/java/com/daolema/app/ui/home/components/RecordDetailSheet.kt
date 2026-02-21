package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.math.sqrt

// ─── Tokens ───────────────────────────────────────────────────────────────────
private val SheetBg      = Color(0xFF0F1624)
private val AccentBlue   = Color(0xFF4F8EF7)
private val GreenAlive   = Color(0xFF34D399)
private val CyanBright   = Color(0xFF22D3EE)
private val AmberWarm    = Color(0xFFFBBF24)
private val RedSoft      = Color(0xFFF87171)
private val TextPrimary  = Color(0xFFEEF2FF)
private val TextMuted    = Color(0xFF6B7A99)
private val TextDim      = Color(0xFF3A4459)
private val BorderColor  = Color.White.copy(alpha = 0.07f)
private val PrimaryGrad  = Brush.linearGradient(listOf(AccentBlue, Color(0xFF3B72E0)))

// 增加更多场景标签，便于快速选择
private val presetTags = listOf(
    "睡前", "午后", "清晨", "周末", "工作日", "压力大", "无聊", "饮酒后", "游戏后",
    "运动后", "约会", "通勤", "独处", "家庭聚会", "学习中", "看电影", "社交", "户外", "就医"
)
private val moodItems  = listOf(
    Triple("😫", "极差", RedSoft),
    Triple("😕", "沮丧", AmberWarm),
    Triple("😐", "一般", TextMuted),
    Triple("😊", "良好", GreenAlive),
    Triple("😄", "很好", CyanBright),
)

// 非线性映射：使用 pos^2 映射（pos in 0..1 -> minutes in 1..90）
// 这样靠近短时（尤其 5–20 分钟）时，minutes 对 position 的敏感度更低，便于精细调节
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

// ─── Component ────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordDetailSheet(
    onDismiss: () -> Unit,
    onConfirm: (timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) -> Unit
) {
    // slider position 0..1; map to minutes 1..90 with non-linear mapping so small minutes change quickly
    // default to 5 minutes on open (adjustable)
    var sliderPos by remember { mutableFloatStateOf(minutesToPosition(5)) }
    var mood         by remember { mutableIntStateOf(0) }
    var note         by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }

    val durationMinutes = positionToMinutes(sliderPos)

    // slider colors reused in the UI
    val sliderColors = SliderDefaults.colors(
        thumbColor         = AccentBlue,
        activeTrackColor   = AccentBlue,
        inactiveTrackColor = Color.White.copy(0.08f)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = SheetBg,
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
            // ── Title ──────────────────────────────────────────────────────
            Row(
                modifier = Modifier.padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "详细记录",
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary, letterSpacing = (-0.02).sp
                )
            }

            // ── Duration ───────────────────────────────────────────────────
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
                            fontWeight = FontWeight.Medium, fontSize = 28.sp,
                            color = AccentBlue,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("分钟", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
                    }
                    // 说明：范围 1-90 分钟；5–20 分钟区间调节更精细，便于精准选择短时长
                    Text("拖动调整（1–90 分钟，5–20 分钟区间更精细）", fontSize = 10.sp, color = TextDim)
                }
                Slider(
                    value = sliderPos,
                    onValueChange = { sliderPos = it },
                    valueRange = 0f..1f,
                    colors = sliderColors
                )
            }

            // ── Mood ───────────────────────────────────────────────────────
            SheetSection(label = "此刻心情") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moodItems.forEachIndexed { index, (emoji, _, color) ->
                        val isSelected = mood == index + 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (isSelected) color.copy(0.18f) else Color.White.copy(0.04f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) color.copy(0.35f) else Color.White.copy(0.07f),
                                    RoundedCornerShape(13.dp)
                                )
                                .clickable { mood = if (isSelected) 0 else index + 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
                // mood label row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moodItems.forEachIndexed { index, (_, label, color) ->
                        Text(
                            text = label,
                            modifier = Modifier.weight(1f),
                            fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            color = if (mood == index + 1) color else TextDim,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // ── Tags ───────────────────────────────────────────────────────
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
                                    if (isOn) AccentBlue.copy(0.15f) else Color.White.copy(0.04f)
                                )
                                .border(
                                    1.dp,
                                    if (isOn) AccentBlue.copy(0.3f) else Color.White.copy(0.07f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedTags = if (isOn) selectedTags - tag else selectedTags + tag
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                color = if (isOn) AccentBlue else TextMuted
                            )
                        }
                    }
                }
            }

            // ── Note ───────────────────────────────────────────────────────
            SheetSection(label = "备注") {
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 500) note = it },
                    placeholder = {
                        Text(
                            "记录此刻的感受或触发因素...\n例如：工作压力大，下班后难以放松",
                            color = TextDim, fontSize = 12.sp, lineHeight = 17.sp
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor  = Color.White.copy(0.04f),
                        focusedContainerColor    = AccentBlue.copy(0.04f),
                        unfocusedBorderColor     = BorderColor,
                        focusedBorderColor       = AccentBlue.copy(0.35f),
                        unfocusedTextColor       = TextPrimary,
                        focusedTextColor         = TextPrimary,
                        cursorColor              = AccentBlue
                    )
                )
                // character count
                Text(
                    text = "${note.length}/500",
                    fontSize = 10.sp, color = TextDim,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .wrapContentWidth(Alignment.End)
                )
            }

            Spacer(Modifier.height(6.dp))

            // ── Confirm button ─────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PrimaryGrad)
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
                    text = "✓  确认记录",
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    letterSpacing = 0.02.sp
                )
            }
        }
    }
}

// ─── Helper ───────────────────────────────────────────────────────────────────
@Composable
private fun SheetSection(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Text(
            text = label.uppercase(),
            fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp, color = TextDim,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        content()
    }
}