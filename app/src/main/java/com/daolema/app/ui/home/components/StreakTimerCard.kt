package com.daolema.app.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.domain.model.StreakState
import com.daolema.app.ui.theme.*
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StreakTimerCard(streak: StreakState) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(320.dp), // Height for the circular timer
        contentAlignment = Alignment.Center
    ) {
        // Background glow
        Box(
            modifier = Modifier
                .size(280.dp)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    alpha = 0.3f
                }
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(GoldAccent.copy(alpha = 0.2f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        // Circular Progress
        CircularTimer(
            modifier = Modifier.size(260.dp),
            progress = (streak.currentSeconds % 60) / 60f // Seconds progress
        )
        
        // Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "CURRENT STREAK",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(8.dp))
            
            Text(
                text = "${streak.currentDays}",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 80.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = GoldAccent
            )
            Text(
                text = "DAYS",
                style = MaterialTheme.typography.titleMedium,
                color = GoldLight
            )

            Spacer(Modifier.height(16.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeUnitSmall(value = streak.currentHours, label = "H")
                Text(":", color = TextSecondary)
                TimeUnitSmall(value = streak.currentMinutes, label = "M")
                Text(":", color = TextSecondary)
                TimeUnitSmall(value = streak.currentSeconds, label = "S")
            }
        }
    }
}

@Composable
private fun CircularTimer(
    modifier: Modifier = Modifier,
    progress: Float
) {
    val brush = Brush.sweepGradient(
        colors = listOf(
            GoldAccent.copy(alpha = 0.1f),
            GoldAccent
        )
    )
    
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500, easing = LinearOutSlowInEasing), 
        label = "progress"
    )

    Canvas(modifier = modifier) {
        val strokeWidth = 12.dp.toPx()
        val radius = size.minDimension / 2 - strokeWidth / 2
        
        // Track
        drawCircle(
            color = SurfaceLight,
            radius = radius,
            style = Stroke(width = strokeWidth)
        )
        
        // Progress
        drawArc(
            brush = brush,
            startAngle = -90f,
            sweepAngle = 360f * animatedProgress,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
            size = Size(size.width - strokeWidth, size.height - strokeWidth)
        )
        
        // Glow dot at the end
        val angle = (360f * animatedProgress - 90f) * (Math.PI / 180f)
        val cx = center.x + radius * cos(angle).toFloat()
        val cy = center.y + radius * sin(angle).toFloat()
        
        drawCircle(
            color = GoldAccent,
            radius = 8.dp.toPx(),
            center = Offset(cx, cy)
        )
    }
}

@Composable
private fun TimeUnitSmall(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "%02d".format(value),
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}
