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
import com.daolema.app.ui.theme.AppColors

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = modifier
        .clip(RoundedCornerShape(18.dp))
        .background(AppColors.BgSecondary)
        .border(1.dp, AppColors.BorderDefault, RoundedCornerShape(18.dp))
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
    val bgModifier = if (enabled) {
        Modifier.background(brush = AppColors.PrimaryGradient, shape = RoundedCornerShape(18.dp))
    } else {
        Modifier.background(AppColors.TextDisabled, shape = RoundedCornerShape(18.dp))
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
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.AccentPrimary.copy(alpha = 0.07f))
            .border(1.5.dp, AppColors.AccentPrimary.copy(0.35f), RoundedCornerShape(18.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = AppColors.AccentPrimary)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = AppColors.AccentPrimary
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
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.Danger.copy(alpha = 0.08f))
            .border(1.dp, AppColors.Danger.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = AppColors.Danger
        )
    }
}

@Composable
fun MoodIndicator(
    mood: Int,
    size: Dp = 24.dp,
    showLabel: Boolean = false
) {
    val (color, icon) = when (mood) {
        1 -> AppColors.MoodVeryBad to Icons.Rounded.SentimentVeryDissatisfied
        2 -> AppColors.MoodBad to Icons.Rounded.SentimentDissatisfied
        3 -> AppColors.MoodNeutral to Icons.Rounded.SentimentNeutral
        4 -> AppColors.MoodGood to Icons.Rounded.SentimentSatisfied
        5 -> AppColors.MoodVeryGood to Icons.Rounded.SentimentVerySatisfied
        else -> AppColors.MoodNeutral to Icons.Rounded.SentimentNeutral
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
    val (color, label) = when {
        isHigh -> AppColors.RiskHigh to "高风险"
        isMedium -> AppColors.RiskMedium to "中等风险"
        else -> AppColors.RiskLow to "低风险"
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
    val bgColor = when {
        isComplete -> AppColors.Success.copy(alpha = 0.10f)
        isDanger -> AppColors.Danger.copy(alpha = 0.10f)
        isActive -> AppColors.AccentPrimary.copy(alpha = 0.10f)
        else -> Color.White.copy(alpha = 0.03f)
    }
    val borderColor = when {
        isComplete -> AppColors.Success.copy(alpha = 0.22f)
        isDanger -> AppColors.Danger.copy(alpha = 0.22f)
        isActive -> AppColors.AccentPrimary.copy(alpha = 0.22f)
        else -> AppColors.BorderDefault
    }
    val textColor = when {
        isComplete -> AppColors.Success
        isDanger -> AppColors.Danger
        isActive -> AppColors.AccentPrimary
        else -> AppColors.TextMuted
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
    Text(
        text = title.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.1.sp,
        color = AppColors.TextMuted,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}

@Composable
fun AchievementIcon(
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
            contentDescription = null,
            modifier = Modifier.size(size),
            tint = if (isUnlocked) AppColors.Warning else AppColors.TextMuted
        )
    }
}

@Composable
fun PulsingDot(
    color: Color = AppColors.Success,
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
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.AccentPrimary else AppColors.BgTertiary,
        animationSpec = tween(200),
        label = "chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else AppColors.TextSecondary,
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
    color: Color = AppColors.AccentPrimary,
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
