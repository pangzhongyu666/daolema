package com.daolema.app.ui.stats.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daolema.app.domain.model.Insight
import com.daolema.app.domain.model.InsightLevel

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
    val containerColor = when (insight.level) {
        InsightLevel.INFO -> MaterialTheme.colorScheme.surfaceVariant
        InsightLevel.WARNING -> MaterialTheme.colorScheme.errorContainer
        InsightLevel.POSITIVE -> MaterialTheme.colorScheme.primaryContainer
    }

    Card(
        modifier = Modifier.width(200.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(insight.emoji, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            Text(insight.title, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
                insight.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}
