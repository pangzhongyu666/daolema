package com.daolema.app.ui.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.daolema.app.domain.model.RiskLevel
import com.daolema.app.domain.model.RiskPrediction
import com.daolema.app.ui.theme.*

@Composable
fun RiskBanner(risk: RiskPrediction) {
    var expanded by remember { mutableStateOf(false) }

    val borderColor = when (risk.riskLevel) {
        RiskLevel.HIGH -> RiskHigh
        RiskLevel.MEDIUM -> RiskMedium
        RiskLevel.LOW -> RiskLow
    }

    val containerColor = borderColor.copy(alpha = 0.1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { expanded = !expanded }
            .animateContentSize()
            .border(1.dp, borderColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "⚠️ HIGH RISK ALERT",
                    style = MaterialTheme.typography.labelSmall,
                    color = borderColor
                )
                Text(
                    text = "${risk.peakHour}:00 - ${risk.peakHour + 1}:00",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
            }
            
            Spacer(Modifier.height(8.dp))
            
            Text(
                "Peak urge time detected based on your history.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = borderColor.copy(alpha = 0.2f))
                Spacer(Modifier.height(8.dp))
                Text(
                    "Historical relapses: ${risk.peakHourCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (risk.weekendMultiplier > 1.5f) {
                    Text(
                        "Risk increases by ${(risk.weekendMultiplier).toInt()}x on weekends.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RiskMedium
                    )
                }
            }
        }
    }
}
