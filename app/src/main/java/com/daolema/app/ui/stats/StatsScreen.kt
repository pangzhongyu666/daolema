package com.daolema.app.ui.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.ui.stats.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("📊 数据统计") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Period filter
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatsPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = uiState.selectedPeriod == period,
                            onClick = { viewModel.setPeriod(period) },
                            label = {
                                Text(
                                    when (period) {
                                        StatsPeriod.WEEK -> "本周"
                                        StatsPeriod.MONTH -> "本月"
                                        StatsPeriod.YEAR -> "全年"
                                        StatsPeriod.ALL -> "全部"
                                    }
                                )
                            }
                        )
                    }
                }
            }

            uiState.stats?.let { stats ->
                // Summary cards
                item {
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
                }

                // Weekly bar chart
                if (stats.weeklyData.isNotEmpty()) {
                    item {
                        Text(
                            "📈 每周频率（近12周）",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        WeeklyBarChart(
                            data = stats.weeklyData,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Hourly radar
                if (stats.hourlyData.isNotEmpty()) {
                    item {
                        Text(
                            "🕐 时间分布",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        HourRadarChart(
                            data = stats.hourlyData,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Calendar heatmap
                if (stats.calendarData.isNotEmpty()) {
                    item {
                        Text(
                            "📅 日历热力图",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        CalendarHeatMap(
                            dailyCounts = stats.calendarData,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Mood trend
                if (stats.moodTrend.isNotEmpty()) {
                    item {
                        Text(
                            "😊 心情趋势",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        MoodLineChart(
                            data = stats.moodTrend,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Insights
                if (stats.insights.isNotEmpty()) {
                    item {
                        Text(
                            "💡 数据洞察",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    item {
                        InsightCards(insights = stats.insights)
                    }
                }
            }

            // Achievement wall
            item {
                Text(
                    "🏆 成就墙",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item {
                AchievementWall(
                    allDefs = uiState.allAchievementDefs,
                    unlockedIds = uiState.achievements.map { it.id }.toSet()
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun SummaryCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}
