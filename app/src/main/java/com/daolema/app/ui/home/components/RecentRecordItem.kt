package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.components.InfoChip
import com.daolema.app.ui.components.MoodIndicator
import com.daolema.app.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecentRecordItem(record: Record) {
    val dateFormat = SimpleDateFormat("MM/dd  HH:mm", Locale.getDefault())
    val mood = record.mood ?: 3
    val moodColor = when (mood) {
        1 -> AppColors.MoodVeryBad
        2 -> AppColors.MoodBad
        3 -> AppColors.MoodNeutral
        4 -> AppColors.MoodGood
        5 -> AppColors.MoodVeryGood
        else -> AppColors.MoodNeutral
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.SurfaceCard)
            .border(1.dp, AppColors.BorderDefault, RoundedCornerShape(18.dp))
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(moodColor, moodColor.copy(alpha = 0.3f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, top = 13.dp, end = 14.dp, bottom = 13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateFormat.format(Date(record.timestamp)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary,
                        letterSpacing = 0.01.sp
                    )
                    MoodIndicator(mood = mood, size = 20.dp, showLabel = true)
                }

                if (record.duration != null || record.tags != null) {
                    Spacer(Modifier.height(7.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        record.duration?.let { 
                            InfoChip(
                                icon = Icons.Rounded.AccessTime,
                                text = "$it 分钟",
                                color = AppColors.AccentPrimary
                            )
                        }
                        record.tags?.let { 
                            InfoChip(
                                icon = Icons.Rounded.Label,
                                text = it,
                                color = AppColors.AccentTertiary
                            )
                        }
                    }
                }

                record.note?.let { note ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = note,
                        fontSize = 11.5.sp,
                        color = AppColors.TextSecondary,
                        lineHeight = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
