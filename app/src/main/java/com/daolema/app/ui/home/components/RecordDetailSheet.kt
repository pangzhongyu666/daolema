package com.daolema.app.ui.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordDetailSheet(
    onDismiss: () -> Unit,
    onConfirm: (timestamp: Long, duration: Int?, mood: Int?, note: String?, tags: List<String>) -> Unit
) {
    var duration by remember { mutableFloatStateOf(0f) }
    var mood by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf<String>()) }

    val presetTags = listOf("睡前", "午后", "清晨", "周末", "工作日", "压力大", "无聊", "饮酒后", "游戏后")
    val moodEmojis = listOf("😫", "😕", "😐", "😊", "😄")

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                "📝 详细记录",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Duration slider
            Text("⏱ 时长：${if (duration > 0) "${duration.toInt()} 分钟" else "未设置"}")
            Slider(
                value = duration,
                onValueChange = { duration = it },
                valueRange = 0f..120f,
                steps = 23,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Mood selection
            Text("😊 心情", modifier = Modifier.padding(bottom = 8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                moodEmojis.forEachIndexed { index, emoji ->
                    val isSelected = mood == index + 1
                    FilterChip(
                        selected = isSelected,
                        onClick = { mood = if (isSelected) 0 else index + 1 },
                        label = { Text(emoji) }
                    )
                }
            }

            // Tags
            Text("🏷 标签", modifier = Modifier.padding(bottom = 8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                presetTags.forEach { tag ->
                    val isSelected = tag in selectedTags
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedTags = if (isSelected) selectedTags - tag else selectedTags + tag
                        },
                        label = { Text(tag) }
                    )
                }
            }

            // Note
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 500) note = it },
                label = { Text("备注") },
                placeholder = { Text("记录此刻的感受或原因...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    onConfirm(
                        System.currentTimeMillis(),
                        if (duration > 0) duration.toInt() else null,
                        if (mood > 0) mood else null,
                        note.takeIf { it.isNotBlank() },
                        selectedTags.toList()
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("确认记录")
            }
        }
    }
}
