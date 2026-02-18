package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentNeutral
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecentRecordItem(record: Record) {
    val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceLight.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    dateFormat.format(Date(record.timestamp)),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
                if (record.duration != null || record.tags != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        record.duration?.let {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RoyalPurple.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    "${it}分钟",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentGradientStart,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        record.tags?.let {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricBlue.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                record.note?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        it.take(50) + if (it.length > 50) "..." else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Mood icon with better colors
            record.mood?.let { mood ->
                val (icon, color) = when (mood) {
                    1 -> Icons.Rounded.SentimentVeryDissatisfied to RedAccent
                    2 -> Icons.Rounded.SentimentDissatisfied to RiskMedium
                    3 -> Icons.Rounded.SentimentNeutral to TextSecondary
                    4 -> Icons.Rounded.SentimentSatisfied to NeonCyan
                    5 -> Icons.Rounded.SentimentVerySatisfied to SuccessGreen
                    else -> Icons.Rounded.SentimentNeutral to TextSecondary
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = 0.15f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(26.dp)
                    )
                }
            }
        }
    }
}
