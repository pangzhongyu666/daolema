package com.daolema.app.ui.stats

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daolema.app.data.db.entity.Record
import com.daolema.app.domain.model.Insight
import com.daolema.app.domain.model.InsightLevel
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.components.SectionHeader
import com.daolema.app.ui.components.SlidingSegmentedControl
import com.daolema.app.ui.stats.components.*
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.Calendar

enum class StatsTab {
    OVERVIEW, CALENDAR, TREND, ACHIEVEMENTS
}

@Composable
fun StatsScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: StatsViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(StatsTab.OVERVIEW) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
            .padding(innerPadding)
    ) {
        CollapsibleTopBar(
            title = "统计",
            subtitle = "看见规律，更温柔地了解自己",
            isCollapsed = false,
            modifier = Modifier.statusBarsPadding()
        )

        SlidingSegmentedControl(
            items = StatsTab.entries,
            selectedItem = selectedTab,
            labelProvider = { tab ->
                when (tab) {
                    StatsTab.OVERVIEW -> "概览"
                    StatsTab.CALENDAR -> "日历"
                    StatsTab.TREND -> "趋势"
                    StatsTab.ACHIEVEMENTS -> "成就"
                }
            },
            onItemSelected = { selectedTab = it },
            modifier = Modifier
                .padding(horizontal = DesignTokens.Spacing.lg)
                .padding(bottom = DesignTokens.Spacing.md)
        )

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(AppMotion.quickFade(200)).togetherWith(fadeOut(AppMotion.quickFade(140)))
            },
            modifier = Modifier.weight(1f),
            label = "stats_tab_content"
        ) { tab ->
            when (tab) {
                StatsTab.OVERVIEW -> OverviewContent(uiState = uiState)
                StatsTab.CALENDAR -> CalendarContent(viewModel = viewModel)
                StatsTab.TREND -> TrendContent(viewModel = viewModel)
                StatsTab.ACHIEVEMENTS -> AchievementsContent(uiState = uiState)
            }
        }
    }
}

@Composable
private fun OverviewContent(uiState: StatsViewModel.UiState) {
    val listState = rememberLazyListState()
    val stats = uiState.stats

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
        contentPadding = PaddingValues(
            start = DesignTokens.Spacing.lg,
            end = DesignTokens.Spacing.lg,
            top = 4.dp,
            bottom = DesignTokens.Spacing.xxl
        )
    ) {
        item(key = "overview_cards") {
            StatsOverviewCards(
                totalCount = stats?.totalCount ?: 0,
                avgMood = stats?.avgMood,
                avgIntervalDays = stats?.avgIntervalDays ?: 0f,
                challengeSuccessRate = stats?.challengeSuccessRate ?: 0,
                totalChallenges = stats?.totalChallenges ?: 0
            )
        }

        if (stats != null) {
            item(key = "mood_dist") {
                MoodDistributionSection(moodDistribution = stats.moodDistribution)
            }

            if (stats.insights.isNotEmpty()) {
                item(key = "insights_header") {
                    SectionHeader(
                        title = "数据洞察",
                        modifier = Modifier.padding(horizontal = 0.dp, vertical = 2.dp)
                    )
                }
                items(items = stats.insights, key = { it.title }) { insight ->
                    InsightCard(insight = insight)
                }
            }
        }
    }
}

@Composable
private fun InsightCard(insight: Insight) {
    val colors = appColors()
    val accent = when (insight.level) {
        InsightLevel.POSITIVE -> colors.success
        InsightLevel.WARNING -> colors.warning
        InsightLevel.INFO -> colors.accentTertiary
    }
    val icon = when (insight.emoji) {
        "clock" -> Icons.Rounded.Schedule
        "calendar" -> Icons.Rounded.DateRange
        "trend_down" -> Icons.AutoMirrored.Rounded.TrendingDown
        "trend_up" -> Icons.AutoMirrored.Rounded.TrendingUp
        "rhythm" -> Icons.Rounded.Timeline
        "mood" -> Icons.Rounded.SentimentSatisfied
        else -> Icons.Rounded.Lightbulb
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(DesignTokens.Radius.sm))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = insight.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = insight.description,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun CalendarContent(viewModel: StatsViewModel) {
    val calendarData by viewModel.calendarData.collectAsStateWithLifecycle()
    val recordsForDate by viewModel.recordsForSelectedDate.collectAsStateWithLifecycle()

    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var showAddRecordSheet by remember { mutableStateOf(false) }

    val todayEnd = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }
    val isFutureDate = selectedDate != null && selectedDate!!.timeInMillis > todayEnd

    if (showAddRecordSheet && selectedDate != null) {
        AddRecordForDateSheet(
            date = selectedDate!!,
            onDismiss = { showAddRecordSheet = false },
            onAdd = { timestamp, duration, mood, note, tags ->
                viewModel.addRecordForDate(
                    Record(
                        timestamp = timestamp,
                        duration = duration,
                        mood = mood,
                        note = note,
                        tags = tags.joinToString(",").takeIf { it.isNotBlank() }
                    )
                )
                showAddRecordSheet = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = DesignTokens.Spacing.lg)
    ) {
        CalendarView(
            calendarData = calendarData,
            selectedDate = selectedDate,
            recordsForDate = recordsForDate,
            isFutureDate = isFutureDate,
            onDateSelected = { date ->
                selectedDate = date
                viewModel.loadRecordsForDate(date.timeInMillis)
            },
            onAddRecord = { showAddRecordSheet = true },
            onMonthChanged = { month ->
                val start = (month.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val end = (month.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }.timeInMillis
                viewModel.loadCalendarData(start, end)
            }
        )
    }
}

@Composable
private fun TrendContent(viewModel: StatsViewModel) {
    val dailyData by viewModel.dailyTrendData.collectAsStateWithLifecycle()
    val monthlyData by viewModel.monthlyTrendData.collectAsStateWithLifecycle()
    val yearlyData by viewModel.yearlyTrendData.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = DesignTokens.Spacing.lg)
    ) {
        TrendChartView(
            dailyData = dailyData,
            monthlyData = monthlyData,
            yearlyData = yearlyData,
            onLoadDailyData = { year, month ->
                viewModel.loadDailyTrendForMonth(year, month)
            },
            onLoadMonthlyData = { year ->
                viewModel.loadMonthlyTrendForYear(year)
            }
        )
    }
}

@Composable
private fun AchievementsContent(uiState: StatsViewModel.UiState) {
    AchievementsList(
        achievements = uiState.achievements,
        allDefs = uiState.allAchievementDefs,
        modifier = Modifier.fillMaxSize()
    )
}
