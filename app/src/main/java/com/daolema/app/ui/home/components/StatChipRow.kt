package com.daolema.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.ui.theme.*

@Composable
fun StatChipRow(todayCount: Int, weekCount: Int, monthCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatChip(
            label = "TODAY",
            count = todayCount,
            gradientColors = listOf(CyberPink.copy(alpha = 0.8f), RoyalPurple.copy(alpha = 0.6f)),
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "WEEK",
            count = weekCount,
            gradientColors = listOf(RoyalPurple.copy(alpha = 0.8f), ElectricBlue.copy(alpha = 0.6f)),
            modifier = Modifier.weight(1f)
        )
        StatChip(
            label = "MONTH",
            count = monthCount,
            gradientColors = listOf(ElectricBlue.copy(alpha = 0.8f), NeonCyan.copy(alpha = 0.6f)),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatChip(
    label: String,
    count: Int,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.linearGradient(colors = gradientColors)
            )
    ) {
        // 内层毛玻璃效果
        Column(
            modifier = Modifier
                .background(SurfaceDark.copy(alpha = 0.4f))
                .padding(vertical = 18.dp, horizontal = 12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                ),
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextSecondary
            )
        }
    }
}
