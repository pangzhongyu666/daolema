package com.daolema.app.ui.stats

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.domain.model.StatsPeriod
import com.daolema.app.domain.model.StatsResult
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.stats.components.*
import com.daolema.app.ui.theme.appColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel(),
    innerPadding: PaddingValues = PaddingValues(0.dp)
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = appColors()
    var currentTabIndex by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgPrimary)
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-80).dp, y = (-40).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(colors.accentSecondary.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(colors.accentTertiary.copy(alpha = 0.10f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CollapsibleTopBar(
                title = "数据统计",
                subtitle = "洞察你的导管规律",
                isCollapsed = isScrolled,
                modifier = Modifier.statusBarsPadding()
            )

            StatsTabRow(
                selectedTab = currentTabIndex,
                onTabSelected = { currentTabIndex = it }
            )

            Spacer(Modifier.height(4.dp))

            AnimatedContent(
                targetState = currentTabIndex,
                transitionSpec = {
                    fadeIn(tween(220)) + slideInHorizontally(
                        initialOffsetX = { if (targetState > initialState) 60 else -60 },
                        animationSpec = tween(220)
                    ) togetherWith fadeOut(tween(150)) + slideOutHorizontally(
                        targetOffsetX = { if (targetState > initialState) -60 else 60 },
                        animationSpec = tween(150)
                    )
                },
                label = "tab_content"
            ) { tabIndex ->
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 40.dp)
                ) {
                    when (tabIndex) {
                        0 -> item {
                            OverviewTab(
                                stats = uiState.stats,
                                selectedPeriod = uiState.selectedPeriod,
                                onPeriodSelected = viewModel::setPeriod
                            )
                        }
                        1 -> item { CalendarTab(stats = uiState.stats) }
                        2 -> item {
                            InsightsTab(
                                insights = uiState.stats?.insights ?: emptyList(),
                                achievements = uiState.achievements,
                                allAchievementDefs = uiState.allAchievementDefs,
                                unlockedAchievementIds = uiState.achievements.map { it.id }.toSet()
                            )
                        }
                    }
                }
            }
        }
    }
}

private val tabLabels = listOf("概览", "日历", "洞察")

@Composable
private fun StatsTabRow(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val colors = appColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.bgSecondary)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        tabLabels.forEachIndexed { index, label ->
            val isSelected = selectedTab == index
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.accentPrimary else Color.Transparent,
                animationSpec = tween(250),
                label = "tab_bg_$index"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else colors.textSecondary,
                animationSpec = tween(250),
                label = "tab_text_$index"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTabSelected(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun OverviewTab(
    stats: StatsResult?,
    selectedPeriod: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PeriodSelector(selectedPeriod = selectedPeriod, onPeriodSelected = onPeriodSelected)

        if (stats == null) {
            EmptyStatsState()
            return@Column
        }

        SummaryRow(stats = stats)

        if (stats.weeklyData.isNotEmpty()) {
            SectionCard(title = stringResource(R.string.stats_distribution_weekly)) {
                WeeklyBarChart(
                    data = stats.weeklyData,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (stats.hourlyData.isNotEmpty()) {
            SectionCard(title = stringResource(R.string.stats_distribution_time)) {
                HourRadarChart(
                    data = stats.hourlyData,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (stats.moodTrend.isNotEmpty()) {
            SectionCard(title = stringResource(R.string.stats_mood_trend)) {
                MoodLineChart(
                    data = stats.moodTrend,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PeriodSelector(
    selectedPeriod: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit
) {
    val colors = appColors()
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(StatsPeriod.entries.size) { i ->
            val period = StatsPeriod.entries[i]
            val label = when (period) {
                StatsPeriod.WEEK -> stringResource(R.string.stats_period_week)
                StatsPeriod.MONTH -> stringResource(R.string.stats_period_month)
                StatsPeriod.YEAR -> stringResource(R.string.stats_period_year)
                StatsPeriod.ALL -> stringResource(R.string.stats_period_all)
            }
            val isSelected = selectedPeriod == period
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.warning else colors.bgSecondary,
                animationSpec = tween(200), label = "period_bg_$i"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) colors.bgPrimary else colors.textSecondary,
                animationSpec = tween(200), label = "period_text_$i"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onPeriodSelected(period) }
                    .padding(horizontal = 18.dp, vertical = 9.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(stats: StatsResult) {
    val colors = appColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatSummaryCard(
            value = "${stats.totalCount}",
            unit = "次",
            label = "总记录",
            accentColor = colors.accentPrimary,
            modifier = Modifier.weight(1f)
        )
        StatSummaryCard(
            value = "${"%.1f".format(stats.avgPerWeek)}",
            unit = "/周",
            label = "周均",
            accentColor = colors.warning,
            modifier = Modifier.weight(1f)
        )
        StatSummaryCard(
            value = "${"%.1f".format(stats.avgPerMonth)}",
            unit = "/月",
            label = "月均",
            accentColor = colors.accentSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatSummaryCard(
    value: String,
    unit: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.85f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "card_scale"
    )

    Box(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.bgSecondary)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    lineHeight = 28.sp
                )
                Text(
                    text = unit,
                    fontSize = 12.sp,
                    color = accentColor.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = colors.textSecondary,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.bgSecondary)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(colors.accentPrimary)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
        content()
    }
}

@Composable
private fun EmptyStatsState() {
    val colors = appColors()
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = EaseInOutSine), RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer(scaleX = pulse, scaleY = pulse)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(colors.accentSecondary.copy(alpha = 0.15f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Analytics,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = colors.accentSecondary.copy(alpha = 0.6f)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "暂无统计数据",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "完成几次导管记录后\n数据将会在这里呈现",
            fontSize = 13.sp,
            color = colors.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}
