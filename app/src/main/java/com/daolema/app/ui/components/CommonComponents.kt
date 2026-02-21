package com.daolema.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.appColors

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()
    val cardModifier = modifier
        .clip(RoundedCornerShape(18.dp))
        .background(colors.bgSecondary)
        .border(1.dp, colors.borderDefault, RoundedCornerShape(18.dp))
        .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)

    Column(
        modifier = cardModifier,
        content = content
    )
}

@Composable
fun AppPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = appColors()
    val bgModifier = if (enabled) {
        Modifier.background(brush = colors.primaryGradient, shape = RoundedCornerShape(18.dp))
    } else {
        Modifier.background(colors.textDisabled, shape = RoundedCornerShape(18.dp))
    }

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .then(bgModifier)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun AppSecondaryButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.accentPrimary.copy(alpha = 0.07f))
            .border(1.5.dp, colors.accentPrimary.copy(0.35f), RoundedCornerShape(18.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.accentPrimary)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.accentPrimary
            )
        }
    }
}

@Composable
fun AppDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.danger.copy(alpha = 0.08f))
            .border(1.dp, colors.danger.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = colors.danger
        )
    }
}

@Composable
fun MoodIndicator(
    mood: Int,
    size: Dp = 24.dp,
    showLabel: Boolean = false
) {
    val colors = appColors()
    val (color, icon) = when (mood) {
        1 -> colors.moodVeryBad to Icons.Rounded.SentimentVeryDissatisfied
        2 -> colors.moodBad to Icons.Rounded.SentimentDissatisfied
        3 -> colors.moodNeutral to Icons.Rounded.SentimentNeutral
        4 -> colors.moodGood to Icons.Rounded.SentimentSatisfied
        5 -> colors.moodVeryGood to Icons.Rounded.SentimentVerySatisfied
        else -> colors.moodNeutral to Icons.Rounded.SentimentNeutral
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .background(color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(size * 0.6f),
                tint = color
            )
        }
        if (showLabel) {
            val label = when (mood) {
                1 -> "极差"
                2 -> "沮丧"
                3 -> "一般"
                4 -> "良好"
                5 -> "很好"
                else -> "——"
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}

@Composable
fun RiskIndicator(
    isHigh: Boolean = false,
    isMedium: Boolean = false,
    showLabel: Boolean = true
) {
    val colors = appColors()
    val (color, label) = when {
        isHigh -> colors.riskHigh to "高风险"
        isMedium -> colors.riskMedium to "中等风险"
        else -> colors.riskLow to "低风险"
    }

    Row(
        modifier = Modifier
            .background(color.copy(0.15f), RoundedCornerShape(20.dp))
            .border(1.dp, color.copy(0.25f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        if (showLabel) {
            Text(
                label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.07.sp,
                color = color
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    isActive: Boolean = false,
    isComplete: Boolean = false,
    isDanger: Boolean = false
) {
    val colors = appColors()
    val bgColor = when {
        isComplete -> colors.success.copy(alpha = 0.10f)
        isDanger -> colors.danger.copy(alpha = 0.10f)
        isActive -> colors.accentPrimary.copy(alpha = 0.10f)
        else -> Color.White.copy(alpha = 0.03f)
    }
    val borderColor = when {
        isComplete -> colors.success.copy(alpha = 0.22f)
        isDanger -> colors.danger.copy(alpha = 0.22f)
        isActive -> colors.accentPrimary.copy(alpha = 0.22f)
        else -> colors.borderDefault
    }
    val textColor = when {
        isComplete -> colors.success
        isDanger -> colors.danger
        isActive -> colors.accentPrimary
        else -> colors.textMuted
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(7.dp))
            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.1.sp,
        color = colors.textMuted,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}

@Composable
fun AchievementIcon(
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val colors = appColors()
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
            contentDescription = null,
            modifier = Modifier.size(size),
            tint = if (isUnlocked) colors.warning else colors.textMuted
        )
    }
}

@Composable
fun PulsingDot(
    color: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotScale"
    )

    Box(
        modifier = modifier
            .size((6 * scale).dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun TagChip(
    text: String,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) colors.accentPrimary else colors.bgTertiary,
        animationSpec = tween(200),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else colors.textSecondary,
        animationSpec = tween(200),
        label = "chip_text"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun InfoChip(
    icon: ImageVector,
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(11.dp),
            tint = color
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}
