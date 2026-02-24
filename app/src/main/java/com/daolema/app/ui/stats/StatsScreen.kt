package com.daolema.app.ui.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.data.db.entity.Record
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.stats.components.*
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.util.*

enum class StatsTab {
    OVERVIEW, CALENDAR, TREND, ACHIEVEMENTS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: StatsViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf(StatsTab.OVERVIEW) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(brush = colors.backgroundGradient)
    ) {
        CollapsibleTopBar(
            title = "数据统计",
            subtitle = "追踪你的进步",
            isCollapsed = false,
            modifier = Modifier.statusBarsPadding()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = DesignTokens.Spacing.lg)
                .padding(bottom = DesignTokens.Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.xs)
        ) {
            StatsTab.values().forEach { tab ->
                val isSelected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(DesignTokens.Radius.md))
                        .background(if (isSelected) colors.accentPrimary else colors.bgSecondary)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.accentPrimary else colors.borderDefault,
                            shape = RoundedCornerShape(DesignTokens.Radius.md)
                        )
                        .clickable { selectedTab = tab }
                        .padding(vertical = DesignTokens.Spacing.sm),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when(tab) {
                            StatsTab.OVERVIEW -> "概览"
                            StatsTab.CALENDAR -> "日历"
                            StatsTab.TREND -> "趋势"
                            StatsTab.ACHIEVEMENTS -> "成就"
                        },
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else colors.textSecondary
                    )
                }
            }
        }

        when (selectedTab) {
            StatsTab.OVERVIEW -> OverviewContent(uiState = uiState)
            StatsTab.CALENDAR -> CalendarContent(viewModel = viewModel)
            StatsTab.TREND -> TrendContent(viewModel = viewModel)
            StatsTab.ACHIEVEMENTS -> AchievementsContent(uiState = uiState)
        }
    }
}

@Composable
private fun OverviewContent(uiState: StatsViewModel.UiState) {
    val colors = appColors()
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
        contentPadding = PaddingValues(
            start = DesignTokens.Spacing.lg,
            end = DesignTokens.Spacing.lg,
            bottom = DesignTokens.Spacing.xxl
        )
    ) {
        item { 
            Text(
                text = "概览".uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.1.sp,
                color = colors.textMuted,
                modifier = Modifier.padding(vertical = DesignTokens.Spacing.sm)
            )
        }
        
        item {
            StatsOverviewCards(
                totalCount = uiState.stats?.totalCount ?: 0,
                avgMood = uiState.stats?.avgMood,
                avgIntervalDays = uiState.stats?.avgIntervalDays ?: 0f,
                challengeSuccessRate = uiState.stats?.challengeSuccessRate ?: 0,
                totalChallenges = uiState.stats?.totalChallenges ?: 0
            )
        }
        
        if (uiState.stats != null) {
            item { MoodDistributionSection(moodDistribution = uiState.stats!!.moodDistribution) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarContent(viewModel: StatsViewModel) {
    val calendarData by viewModel.calendarData.collectAsState()
    val recordsForDate by viewModel.recordsForSelectedDate.collectAsState()
    
    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var showAddRecordSheet by remember { mutableStateOf(false) }
    
    val today = Calendar.getInstance()
    val isFutureDate = selectedDate != null && selectedDate!!.timeInMillis > today.timeInMillis
    
    LaunchedEffect(Unit) {
        val now = Calendar.getInstance()
        val start = (now.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = (now.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
        }.timeInMillis
        viewModel.loadCalendarData(start, end)
    }

    if (showAddRecordSheet && selectedDate != null) {
        AddRecordForDateSheet(
            date = selectedDate!!,
            onDismiss = { showAddRecordSheet = false },
            onAdd = { timestamp, duration, mood, note, tags ->
                viewModel.addRecordForDate(
                    com.daolema.app.data.db.entity.Record(
                        timestamp = timestamp,
                        duration = duration,
                        mood = mood ?: 3,
                        note = note
                    )
                )
                showAddRecordSheet = false
                selectedDate?.let { viewModel.loadRecordsForDate(it.timeInMillis) }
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
                }.timeInMillis
                viewModel.loadCalendarData(start, end)
            }
        )
    }
}

@Composable
private fun TrendContent(viewModel: StatsViewModel) {
    val dailyData by viewModel.dailyTrendData.collectAsState()
    val monthlyData by viewModel.monthlyTrendData.collectAsState()
    val yearlyData by viewModel.yearlyTrendData.collectAsState()
    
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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
        contentPadding = PaddingValues(
            start = DesignTokens.Spacing.lg,
            end = DesignTokens.Spacing.lg,
            bottom = DesignTokens.Spacing.xxl
        )
    ) {
        item {
            AchievementsList(
                achievements = uiState.achievements,
                allDefs = uiState.allAchievementDefs
            )
        }
    }
}
