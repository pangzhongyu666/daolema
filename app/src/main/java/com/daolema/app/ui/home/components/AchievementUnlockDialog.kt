package com.daolema.app.ui.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AchievementUnlockDialog(
    achievement: AchievementDef,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { isVisible = true }

    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.85f,
        animationSpec = AppMotion.playfulSpring(),
        label = "achievement_dialog_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .fillMaxWidth()
                .background(
                    color = colors.bgSecondary,
                    shape = RoundedCornerShape(DesignTokens.Radius.xl)
                )
                .border(1.dp, colors.accentSecondary.copy(alpha = 0.4f), RoundedCornerShape(DesignTokens.Radius.xl))
                .padding(DesignTokens.Spacing.xxl)
        ) {
            Text(
                text = "解锁新成就",
                fontSize = 12.sp,
                color = colors.accentSecondary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(84.dp)
                    .background(colors.accentSecondary.copy(alpha = 0.16f), CircleShape)
                    .border(1.5.dp, colors.accentSecondary.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(
                    imageVector = achievement.icon,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = colors.accentSecondary
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.lg))

            Text(
                text = stringResource(achievement.titleResId),
                fontSize = 22.sp,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = stringResource(achievement.descResId),
                fontSize = 14.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(DesignTokens.Spacing.xxl))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight.md),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            ) {
                Text("太棒了", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
    }
}
