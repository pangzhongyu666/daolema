package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RecentRecordItem(
    record: Record,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "item_scale"
    )

    val moodColor = when (record.mood) {
        1 -> colors.moodVeryBad
        2 -> colors.moodBad
        3 -> colors.moodNeutral
        4 -> colors.moodGood
        5 -> colors.moodVeryGood
        else -> colors.moodNeutral
    }
    val dateFormat = remember { SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()) }
    val formattedDate = remember(record.timestamp) { dateFormat.format(Date(record.timestamp)) }
    
    val tags = record.tags?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg)
            .scale(scale)
            .shadow(
                elevation = DesignTokens.Elevation.sm,
                shape = RoundedCornerShape(DesignTokens.Radius.lg),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.borderDefault.copy(alpha = 0.4f),
                        colors.borderSubtle.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onClick() }
                } else Modifier
            )
            .padding(DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(moodColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (record.mood) {
                    1 -> Icons.Rounded.SentimentVeryDissatisfied
                    2 -> Icons.Rounded.SentimentDissatisfied
                    3 -> Icons.Rounded.SentimentNeutral
                    4 -> Icons.Rounded.SentimentSatisfied
                    5 -> Icons.Rounded.SentimentVerySatisfied
                    else -> Icons.Rounded.SentimentNeutral
                },
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.xl),
                tint = moodColor
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.lg))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
            ) {
                Text(
                    text = formattedDate,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    letterSpacing = 0.2.sp
                )
                record.duration?.let { dur ->
                    if (dur > 0) {
                        Box(
                            modifier = Modifier
                                .background(colors.bgTertiary, RoundedCornerShape(DesignTokens.Radius.xs))
                                .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs)
                        ) {
                            Text(
                                text = "${dur}分钟",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textMuted,
                                letterSpacing = 0.2.sp
                            )
                        }
                    }
                }
            }

            record.note?.let { note ->
                if (note.isNotBlank()) {
                    Spacer(Modifier.height(DesignTokens.Spacing.xs))
                    Text(
                        text = note,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        letterSpacing = 0.1.sp
                    )
                }
            }

            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(DesignTokens.Spacing.sm))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
                ) {
                    tags.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(colors.accentPrimary.copy(alpha = 0.08f), RoundedCornerShape(DesignTokens.Radius.full))
                                .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.accentPrimary,
                                letterSpacing = 0.2.sp
                            )
                        }
                    }
                    if (tags.size > 3) {
                        Text(
                            text = "+${tags.size - 3}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted,
                            modifier = Modifier.padding(horizontal = DesignTokens.Spacing.xs)
                        )
                    }
                }
            }
        }
    }
}
