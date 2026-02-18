package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.text.SimpleDateFormat
import java.util.*

// ─── Design tokens ────────────────────────────────────────────────────────────
private val CardBg       = Color(0xFF111827)
private val AccentBlue   = Color(0xFF4F8EF7)
private val AccentPurple = Color(0xFF7C3AED)
private val GreenAlive   = Color(0xFF34D399)
private val CyanBright   = Color(0xFF22D3EE)
private val AmberWarm    = Color(0xFFFBBF24)
private val RedSoft      = Color(0xFFF87171)
private val TextPrimary  = Color(0xFFEEF2FF)
private val TextMuted    = Color(0xFF6B7A99)
private val BorderColor  = Color.White.copy(alpha = 0.055f)

// Mood metadata: (emoji label, accent color, bar gradient)
private data class MoodMeta(val label: String, val color: Color, val barBrush: Brush)
private fun moodMeta(mood: Int): MoodMeta = when (mood) {
    1 -> MoodMeta("😫 极差", RedSoft,   Brush.verticalGradient(listOf(RedSoft, Color(0xFFF472B6))))
    2 -> MoodMeta("😕 沮丧", AmberWarm, Brush.verticalGradient(listOf(AmberWarm, Color(0xFFFB923C))))
    3 -> MoodMeta("😐 一般", TextMuted, Brush.verticalGradient(listOf(TextMuted, TextMuted.copy(.6f))))
    4 -> MoodMeta("😊 良好", GreenAlive, Brush.verticalGradient(listOf(GreenAlive, CyanBright)))
    5 -> MoodMeta("😄 很好", CyanBright, Brush.verticalGradient(listOf(GreenAlive, CyanBright)))
    else -> MoodMeta("——",   TextMuted, Brush.verticalGradient(listOf(TextMuted, TextMuted)))
}

// ─── Component ────────────────────────────────────────────────────────────────
@Composable
fun RecentRecordItem(record: Record) {
    val dateFormat = SimpleDateFormat("MM/dd  HH:mm", Locale.getDefault())
    val meta = record.mood?.let { moodMeta(it) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, BorderColor, RoundedCornerShape(18.dp))
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Left accent bar (mood-colored gradient)
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(
                        brush = meta?.barBrush
                            ?: Brush.verticalGradient(listOf(AccentBlue, AccentPurple))
                    )
            )

            // Main content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp, top = 13.dp, end = 14.dp, bottom = 13.dp)
            ) {
                // Row 1: date + mood chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dateFormat.format(Date(record.timestamp)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        letterSpacing = 0.01.sp
                    )
                    meta?.let {
                        MoodChip(label = it.label, color = it.color)
                    }
                }

                // Row 2: duration + tag chips
                if (record.duration != null || record.tags != null) {
                    Spacer(Modifier.height(7.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        record.duration?.let { DurationTag(minutes = it) }
                        record.tags?.let { TagLabel(text = it) }
                    }
                }

                // Row 3: note preview
                record.note?.let { note ->
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = note,
                        fontSize = 11.5.sp,
                        color = TextMuted,
                        lineHeight = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ─── Sub-composables ──────────────────────────────────────────────────────────
@Composable
private fun MoodChip(label: String, color: Color) {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(20.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, shape = androidx.compose.foundation.shape.CircleShape)
        )
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun DurationTag(minutes: Int) {
    Box(
        modifier = Modifier
            .background(AccentBlue.copy(alpha = 0.14f), RoundedCornerShape(7.dp))
            .border(1.dp, AccentBlue.copy(0.2f), RoundedCornerShape(7.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = "$minutes 分钟",
            fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
            color = AccentBlue, letterSpacing = 0.03.sp
        )
    }
}

@Composable
private fun TagLabel(text: String) {
    Box(
        modifier = Modifier
            .background(CyanBright.copy(alpha = 0.1f), RoundedCornerShape(7.dp))
            .border(1.dp, CyanBright.copy(0.18f), RoundedCornerShape(7.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp, fontWeight = FontWeight.Bold,
            color = CyanBright, letterSpacing = 0.03.sp
        )
    }
}