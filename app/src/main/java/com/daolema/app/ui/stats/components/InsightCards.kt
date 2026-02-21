package com.daolema.app.ui.stats.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daolema.app.domain.model.Insight
import com.daolema.app.domain.model.InsightLevel
import com.daolema.app.ui.theme.AppColors

@Composable
fun InsightCards(insights: List<Insight>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(insights) { insight ->
            InsightCard(insight = insight)
        }
    }
}

@Composable
private fun InsightCard(insight: Insight) {
    val (containerColor, icon, iconTint) = when (insight.level) {
        InsightLevel.INFO -> Triple(
            AppColors.BgTertiary,
            Icons.Rounded.Info,
            AppColors.Info
        )
        InsightLevel.WARNING -> Triple(
            AppColors.Danger.copy(alpha = 0.15f),
            Icons.Rounded.Warning,
            AppColors.Danger
        )
        InsightLevel.POSITIVE -> Triple(
            AppColors.Success.copy(alpha = 0.15f),
            Icons.Rounded.CheckCircle,
            AppColors.Success
        )
    }

    Card(
        modifier = Modifier.width(200.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = iconTint
            )
            Spacer(Modifier.height(8.dp))
            Text(
                insight.title,
                style = MaterialTheme.typography.titleSmall,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                insight.description,
                style = MaterialTheme.typography.bodySmall,
                color = AppColors.TextSecondary
            )
        }
    }
}
