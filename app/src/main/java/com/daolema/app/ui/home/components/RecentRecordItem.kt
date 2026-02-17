package com.daolema.app.ui.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daolema.app.data.db.entity.Record
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecentRecordItem(record: Record) {
    val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
    val moodEmojis = listOf("", "😫", "😕", "😐", "😊", "😄")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    dateFormat.format(Date(record.timestamp)),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (record.duration != null || record.tags != null) {
                    Text(
                        buildString {
                            record.duration?.let { append("时长${it}分钟  ") }
                            record.tags?.let { append(it) }
                        }.trim(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                record.note?.let {
                    Text(
                        it.take(50) + if (it.length > 50) "..." else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            record.mood?.let { mood ->
                Text(
                    moodEmojis.getOrElse(mood) { "😐" },
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}
