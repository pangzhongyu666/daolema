package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AchievementUnlockDialog(
    achievement: AchievementDef,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val rotateTransition = rememberInfiniteTransition(label = "rotate")
    val rotation by rotateTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .scale(scale)
                .fillMaxWidth()
                .background(
                    color = colors.bgSecondary,
                    shape = RoundedCornerShape(DesignTokens.Radius.xl)
                )
                .border(2.dp, colors.warning.copy(alpha = 0.5f), RoundedCornerShape(DesignTokens.Radius.xl))
                .padding(DesignTokens.Spacing.xxxl)
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                withTransform({ rotate(rotation) }) {
                    val rayCount = 12
                    for (i in 0 until rayCount) {
                        withTransform({ rotate(360f / rayCount * i) }) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(colors.warning.copy(alpha = 0.1f), Color.Transparent)
                                ),
                                topLeft = androidx.compose.ui.geometry.Offset(-20f, -150f),
                                size = androidx.compose.ui.geometry.Size(40f, 150f)
                            )
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "ACHIEVEMENT UNLOCKED!",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.warning,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(DesignTokens.Spacing.xxl))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(colors.warning.copy(alpha = 0.3f), colors.warning)
                            ),
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                }

                Spacer(Modifier.height(DesignTokens.Spacing.xxl))

                Text(
                    stringResource(achievement.titleResId),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(DesignTokens.Spacing.sm))

                Text(
                    stringResource(achievement.descResId),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(Modifier.height(DesignTokens.Spacing.xxxl))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.warning,
                        contentColor = colors.bgPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.lg)
                ) {
                    Text("AWESOME!", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
