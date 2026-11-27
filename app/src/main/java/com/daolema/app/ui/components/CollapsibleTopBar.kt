package com.daolema.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun CollapsibleTopBar(
    title: String,
    isCollapsed: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = appColors()

    val headerHeight by animateDpAsState(
        targetValue = if (isCollapsed) 52.dp else 82.dp,
        animationSpec = AppMotion.snappySpring(),
        label = "header_height"
    )

    val titleSize by animateFloatAsState(
        targetValue = if (isCollapsed) 19f else 27f,
        animationSpec = AppMotion.snappySpring(),
        label = "title_size"
    )

    val subtitleAlpha by animateFloatAsState(
        targetValue = if (isCollapsed) 0f else 1f,
        animationSpec = AppMotion.quickFade(180),
        label = "subtitle_alpha"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(headerHeight)
            .padding(horizontal = DesignTokens.Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = titleSize.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                letterSpacing = (-0.4).sp,
                maxLines = 1
            )

            if (subtitle != null && subtitleAlpha > 0.02f) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.graphicsLayer { alpha = subtitleAlpha }
                )
            }
        }

        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
                content = trailing
            )
        }
    }
}
