package com.daolema.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun CollapsibleTopBar(
    title: String,
    subtitle: String? = null,
    isCollapsed: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent
) {
    val colors = appColors()
    
    val headerHeight by animateDpAsState(
        targetValue = if (isCollapsed) 56.dp else 96.dp,
        animationSpec = tween(280, easing = EaseInOutCubic),
        label = "header_height"
    )
    
    val titleSize by animateFloatAsState(
        targetValue = if (isCollapsed) 18f else 26f,
        animationSpec = tween(280, easing = EaseInOutCubic),
        label = "title_size"
    )
    
    val titleWeight by animateFloatAsState(
        targetValue = if (isCollapsed) 600f else 800f,
        animationSpec = tween(280),
        label = "title_weight"
    )
    
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (isCollapsed) 0f else 1f,
        animationSpec = tween(200),
        label = "subtitle_alpha"
    )
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(headerHeight)
            .padding(horizontal = DesignTokens.Spacing.xxl),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontSize = titleSize.sp,
            fontWeight = FontWeight(weight = titleWeight.toInt()),
            color = colors.textPrimary,
            letterSpacing = (-0.5).sp,
            maxLines = 1
        )
        
        if (subtitle != null && subtitleAlpha > 0.01f) {
            Spacer(Modifier.height(DesignTokens.Spacing.xs))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = colors.textSecondary.copy(alpha = subtitleAlpha),
                maxLines = 1,
                letterSpacing = 0.2.sp
            )
        }
    }
}

@Composable
fun ScreenContainer(
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    val colors = appColors()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .background(colors.bgPrimary)
    ) {
        content(PaddingValues(0.dp))
    }
}
