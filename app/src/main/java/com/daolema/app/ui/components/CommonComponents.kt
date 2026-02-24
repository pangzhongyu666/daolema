package com.daolema.app.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: Dp = DesignTokens.Elevation.sm,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_scale"
    )
    
    val cardModifier = modifier
        .scale(scale)
        .shadow(
            elevation = elevation,
            shape = RoundedCornerShape(DesignTokens.Radius.lg),
            spotColor = colors.accentPrimary.copy(alpha = 0.08f)
        )
        .clip(RoundedCornerShape(DesignTokens.Radius.lg))
        .background(colors.bgSecondary)
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.borderDefault.copy(alpha = 0.6f),
                    colors.borderSubtle.copy(alpha = 0.3f)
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
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 0.96f
            else -> 1f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "button_scale"
    )

    val bgModifier = if (enabled) {
        Modifier.background(
            brush = colors.primaryGradient,
            shape = RoundedCornerShape(DesignTokens.Radius.lg)
        )
    } else {
        Modifier.background(
            color = colors.textDisabled,
            shape = RoundedCornerShape(DesignTokens.Radius.lg)
        )
    }

    Row(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.lg)
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .then(bgModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = DesignTokens.Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.sm),
                tint = Color.White
            )
            Spacer(Modifier.width(DesignTokens.Spacing.sm))
        }
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            letterSpacing = 0.3.sp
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "button_scale"
    )

    Row(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.lg)
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.accentPrimary.copy(alpha = 0.08f))
            .border(
                width = 1.5.dp,
                color = colors.accentPrimary.copy(alpha = 0.3f),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = DesignTokens.Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.sm),
                tint = colors.accentPrimary
            )
            Spacer(Modifier.width(DesignTokens.Spacing.sm))
        }
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.accentPrimary,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun AppDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "button_scale"
    )

    Box(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.md)
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.md))
            .background(colors.danger.copy(alpha = 0.1f))
            .border(
                width = 1.dp,
                color = colors.danger.copy(alpha = 0.25f),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = colors.danger,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun AppSuccessButton(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "button_scale"
    )

    Row(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.md)
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.md))
            .background(colors.success.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                color = colors.success.copy(alpha = 0.28f),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.xs),
                tint = colors.success
            )
            Spacer(Modifier.width(DesignTokens.Spacing.sm))
        }
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.success,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun MoodIndicator(
    mood: Int,
    size: Dp = DesignTokens.IconSize.lg,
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
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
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
                color = color,
                letterSpacing = 0.3.sp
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
            .background(color.copy(0.15f), RoundedCornerShape(DesignTokens.Radius.full))
            .border(1.dp, color.copy(0.25f), RoundedCornerShape(DesignTokens.Radius.full))
            .padding(horizontal = DesignTokens.Spacing.md, vertical = DesignTokens.Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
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
            .background(bgColor, RoundedCornerShape(DesignTokens.Radius.xs))
            .border(1.dp, borderColor, RoundedCornerShape(DesignTokens.Radius.xs))
            .padding(horizontal = DesignTokens.Spacing.md, vertical = DesignTokens.Spacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            letterSpacing = 0.5.sp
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
        modifier = modifier.padding(horizontal = DesignTokens.Spacing.xxl, vertical = DesignTokens.Spacing.xs)
    )
}

@Composable
fun AchievementIcon(
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = DesignTokens.IconSize.xl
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
    
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "chip_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.full))
            .background(bgColor)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onClick() }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = DesignTokens.Spacing.xl, vertical = DesignTokens.Spacing.md),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            letterSpacing = 0.2.sp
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
            .clip(RoundedCornerShape(DesignTokens.Radius.xs))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(DesignTokens.IconSize.xs),
            tint = color
        )
        Spacer(Modifier.width(DesignTokens.Spacing.xs))
        Text(
            text = text,
            fontSize = 11.sp,
            color = color,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.2.sp
        )
    }
}

@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color? = null
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "icon_button_scale"
    )

    Box(
        modifier = modifier
            .size(DesignTokens.TouchTarget.min)
            .scale(scale)
            .clip(CircleShape)
            .background(colors.bgTertiary.copy(alpha = 0.5f))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(DesignTokens.IconSize.lg),
            tint = tint ?: colors.textSecondary
        )
    }
}

@Composable
fun AppDivider(
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    HorizontalDivider(
        modifier = modifier,
        color = colors.borderDefault.copy(alpha = 0.5f),
        thickness = 0.8.dp
    )
}
