package com.daolema.app.ui.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.domain.model.StatsResult
import com.daolema.app.ui.stats.components.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.draw.clip
import com.daolema.app.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(uiState.selectedPeriod.ordinal.takeIf { it < 3 } ?: 0) } // Just use local state for tab, or sync with VM if needed. Actually VM calculates stats based on period. Tab is separate.
    // VM has selectedPeriod, but Tab is for View (Overview/Calendar/Insights).
    // Let's use local state for Tab.
    var currentTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),    // 去掉默认边距
                title = { Text(stringResource(R.string.nav_stats)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            StatsTabRow(selectedTab = currentTabIndex, onTabSelected = { currentTabIndex = it })

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Content
                when (currentTabIndex) {
                    0 -> item {
                        OverviewTab(
                            stats = uiState.stats,
                            rawInsights = uiState.stats?.insights ?: emptyList(),
                            risk = null,
                            selectedPeriod = uiState.selectedPeriod,
                            onPeriodSelected = viewModel::setPeriod
                        )
                    }
                    1 -> item { CalendarTab(stats = uiState.stats) }
                    2 -> item {
                        InsightsTab(
                            insights = uiState.stats?.insights ?: emptyList(),
                            achievements = uiState.achievements, // This is List<Achievement>
                            allAchievementDefs = uiState.allAchievementDefs,
                            unlockedAchievementIds = uiState.achievements.map { it.id }.toSet()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsTabRow(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    TabRow(
        selectedTabIndex = selectedTab,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        Tab(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            text = { Text(stringResource(R.string.stats_tab_overview)) }
        )
        Tab(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            text = { Text(stringResource(R.string.stats_tab_calendar)) }
        )
        Tab(
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) },
            text = { Text(stringResource(R.string.stats_tab_insights)) }
        )
    }
}

@Composable
private fun OverviewTab(
    stats: StatsResult?,
    rawInsights: List<com.daolema.app.domain.model.Insight>,
    risk: Any?, // Placeholder if needed
    selectedPeriod: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Period filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatsPeriod.entries.forEach { period ->
                FilterChip(
                    selected = selectedPeriod == period,
                    onClick = { onPeriodSelected(period) },
                    label = {
                        Text(
                            when (period) {
                                StatsPeriod.WEEK -> stringResource(R.string.stats_period_week)
                                StatsPeriod.MONTH -> stringResource(R.string.stats_period_month)
                                StatsPeriod.YEAR -> stringResource(R.string.stats_period_year)
                                StatsPeriod.ALL -> stringResource(R.string.stats_period_all)
                            }
                        )
                    }
                )
            }
        }

        if (stats != null) {
            // Summary cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryCard("${stats.totalCount}次", "总记录", Modifier.weight(1f))
                SummaryCard("${"%.1f".format(stats.avgPerWeek)}/周", "平均", Modifier.weight(1f))
                SummaryCard("${"%.1f".format(stats.avgPerMonth)}/月", "平均", Modifier.weight(1f))
                SummaryCard("${stats.stabilityScore}", "稳定性", Modifier.weight(1f))
            }

            // Weekly bar chart
            if (stats.weeklyData.isNotEmpty()) {
                Text(
                    stringResource(R.string.stats_distribution_weekly),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                WeeklyBarChart(
                    data = stats.weeklyData,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Hourly radar
            if (stats.hourlyData.isNotEmpty()) {
                Text(
                    stringResource(R.string.stats_distribution_time),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                HourRadarChart(
                    data = stats.hourlyData,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Calendar heatmap (Removed from Overview to reduce clutter)
            /* 
            if (stats.calendarData.isNotEmpty()) {
                ...
            }
            */

            // Mood trend
            if (stats.moodTrend.isNotEmpty()) {
                Text(
                    stringResource(R.string.stats_mood_trend),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                MoodLineChart(
                    data = stats.moodTrend,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            
            // Insights Preview (Removed from Overview)
        }
    }
}

@Composable
fun SummaryCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp), // Fixed height for uniformity
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value, 
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label, 
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
