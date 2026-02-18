package com.daolema.app.ui.stats.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.daolema.app.R
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.Insight

@Composable
fun InsightsTab(
    insights: List<Insight>,
    achievements: List<Achievement>, // Recent achievements?
    allAchievementDefs: List<AchievementDef>,
    unlockedAchievementIds: Set<String>
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Insights Section
        if (insights.isNotEmpty()) {
            Text(
                stringResource(R.string.stats_tab_insights),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            InsightCards(insights = insights)
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Achievements Section
        Text(
            "🏆 成就墙", // Could localize this if not already
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        
        AchievementWall(
            allDefs = allAchievementDefs,
            unlockedIds = unlockedAchievementIds
        )
    }
}
