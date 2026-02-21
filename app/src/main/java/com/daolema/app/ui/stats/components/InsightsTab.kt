package com.daolema.app.ui.stats.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.daolema.app.R
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.domain.model.Insight
import com.daolema.app.ui.theme.appColors

@Composable
fun InsightsTab(
    insights: List<Insight>,
    achievements: List<Achievement>,
    allAchievementDefs: List<AchievementDef>,
    unlockedAchievementIds: Set<String>
) {
    val colors = appColors()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (insights.isNotEmpty()) {
            Text(
                stringResource(R.string.stats_tab_insights),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            InsightCards(insights = insights)
            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.warning
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "成就墙",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary
            )
        }

        AchievementWall(
            allDefs = allAchievementDefs,
            unlockedIds = unlockedAchievementIds
        )
    }
}
