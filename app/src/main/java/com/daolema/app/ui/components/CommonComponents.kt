package com.daolema.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    elevation: Dp = DesignTokens.Elevation.sm,
    cornerRadius: Dp = DesignTokens.Radius.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "card_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    val cardModifier = modifier
        .scale(scale)
        .then(
            if (elevation > 0.dp && !colors.isDark) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.05f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(colors.bgSecondary)
        .border(width = 1.dp, color = colors.borderDefault, shape = shape)
        .then(
            if (onClick != null) {
                Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button
                ) { onClick() }
            } else {
                Modifier
            }
        )

    Column(
        modifier = cardModifier,
        content = content
    )
}

/**
 * 带滑动指示器的分段切换控件，适合统计页 Tab、趋势周期切换等场景。
 */
@Composable
fun <T> SlidingSegmentedControl(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.md))
            .background(colors.bgTertiary.copy(alpha = 0.85f))
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(DesignTokens.Radius.md))
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / items.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = AppMotion.snappySpring(),
            label = "segment_offset"
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                .width(segmentWidth)
                .height(36.dp)
                .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                .background(colors.bgSecondary)
                .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.sm))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.textPrimary else colors.textMuted,
                    animationSpec = AppMotion.quickFade(160),
                    label = "segment_text"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onItemSelected(item)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(item),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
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
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.965f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "primary_btn_scale"
    )

    val shape = RoundedCornerShape(DesignTokens.Radius.lg)
    Row(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.lg)
            .scale(scale)
            .clip(shape)
            .background(if (enabled) colors.accentPrimary else colors.textDisabled)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = DesignTokens.Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.md),
                tint = Color.White
            )
            Spacer(Modifier.width(DesignTokens.Spacing.sm))
        }
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
fun AppSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "secondary_btn_scale"
    )
    val shape = RoundedCornerShape(DesignTokens.Radius.lg)

    Row(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.lg)
            .scale(scale)
            .clip(shape)
            .background(colors.bgSecondary)
            .border(1.dp, colors.borderDefault, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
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
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = colors.textPrimary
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
        targetValue = if (isPressed) 0.965f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "danger_btn_scale"
    )
    val shape = RoundedCornerShape(DesignTokens.Radius.md)

    Box(
        modifier = modifier
            .height(DesignTokens.ButtonHeight.md)
            .scale(scale)
            .clip(shape)
            .background(colors.danger.copy(alpha = 0.1f))
            .border(1.dp, colors.danger.copy(alpha = 0.25f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = colors.danger
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val colors = appColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.xl, vertical = DesignTokens.Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary
        )
        trailing?.invoke()
    }
}

@Composable
fun MoodIndicator(
    mood: Int,
    size: Dp = DesignTokens.IconSize.lg,
    showLabel: Boolean = false
) {
    val colors = appColors()
    val (color, icon, label) = when (mood) {
        1 -> Triple(colors.moodVeryBad, Icons.Rounded.SentimentVeryDissatisfied, "低落")
        2 -> Triple(colors.moodBad, Icons.Rounded.SentimentDissatisfied, "沮丧")
        3 -> Triple(colors.moodNeutral, Icons.Rounded.SentimentNeutral, "平静")
        4 -> Triple(colors.moodGood, Icons.Rounded.SentimentSatisfied, "不错")
        5 -> Triple(colors.moodVeryGood, Icons.Rounded.SentimentVerySatisfied, "舒畅")
        else -> Triple(colors.moodNeutral, Icons.Rounded.SentimentNeutral, "未记录")
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .background(color.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(size * 0.6f),
                tint = color
            )
        }
        if (showLabel) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}

@Composable
fun PulsingDot(
    color: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_scale"
    )

    Box(
        modifier = modifier
            .size(7.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isActive: Boolean = false,
    tint: Color? = null
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.90f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "icon_btn_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isActive) colors.accentPrimary else colors.bgSecondary,
        animationSpec = AppMotion.quickFade(160),
        label = "icon_btn_bg"
    )

    Box(
        modifier = modifier
            .size(DesignTokens.TouchTarget.min)
            .scale(scale)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isActive) colors.accentPrimary else colors.borderDefault,
                shape = CircleShape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(DesignTokens.IconSize.md),
            tint = when {
                tint != null -> tint
                isActive -> Color.White
                else -> colors.textPrimary
            }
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
        color = colors.borderSubtle,
        thickness = 1.dp
    )
}
