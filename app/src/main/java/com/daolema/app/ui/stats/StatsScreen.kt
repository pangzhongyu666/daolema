package com.daolema.app.ui.stats

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.daolema.app.ui.stats.components.*

// ─── Design Tokens (与 HistoryScreen 保持一致) ────────────────────────────────

private val BackgroundPage = Color(0xFF13131C)
private val SurfaceCard    = Color(0xFF1E1E2A)
private val SurfaceDeep    = Color(0xFF0D0D15)
private val AccentTeal     = Color(0xFF2EC4B6)
private val AccentAmber    = Color(0xFFFF9F1C)
private val AccentRose     = Color(0xFFFF4D6D)
private val AccentViolet   = Color(0xFF9B8FFF)
private val NeutralMid     = Color(0xFF6B6B80)
private val TextPrimary    = Color(0xFFEAE8F0)
private val TextSecondary  = Color(0xFF9A98A8)
private val DividerColor   = Color(0xFF2A2A3A)

// ─── Screen ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var currentTabIndex by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPage)
    ) {
        // Ambient glow — top-left violet
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-80).dp, y = (-40).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentViolet.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        // Ambient glow — bottom-right teal
        Box(
            modifier = Modifier
                .size(220.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AccentTeal.copy(alpha = 0.10f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            StatsHeader()

            // Custom Tab Row
            StatsTabRow(
                selectedTab = currentTabIndex,
                onTabSelected = { currentTabIndex = it }
            )

            Spacer(Modifier.height(4.dp))

            // Content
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

// ─── Header ───────────────────────────────────────────────────────────────────

@Composable
private fun StatsHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 8.dp)
    ) {
        Text(
            text = "数据统计",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            letterSpacing = (-0.5).sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "洞察你的导管护理规律",
            fontSize = 13.sp,
            color = NeutralMid
        )
    }
}

// ─── Custom Tab Row ───────────────────────────────────────────────────────────

private val tabLabels = listOf("概览", "日历", "洞察")

@Composable
private fun StatsTabRow(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        tabLabels.forEachIndexed { index, label ->
            val isSelected = selectedTab == index
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) AccentTeal else Color.Transparent,
                animationSpec = tween(250),
                label = "tab_bg_$index"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF0D1A19) else NeutralMid,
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

// ─── Overview Tab ─────────────────────────────────────────────────────────────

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
        // Period Selector
        PeriodSelector(selectedPeriod = selectedPeriod, onPeriodSelected = onPeriodSelected)

        if (stats == null) {
            EmptyStatsState()
            return@Column
        }

        // Summary Cards Row
        SummaryRow(stats = stats)

        // Weekly Bar Chart
        if (stats.weeklyData.isNotEmpty()) {
            SectionCard(title = stringResource(R.string.stats_distribution_weekly)) {
                WeeklyBarChart(
                    data = stats.weeklyData,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Hourly Radar
        if (stats.hourlyData.isNotEmpty()) {
            SectionCard(title = stringResource(R.string.stats_distribution_time)) {
                HourRadarChart(
                    data = stats.hourlyData,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Mood Trend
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

// ─── Period Selector ──────────────────────────────────────────────────────────

@Composable
private fun PeriodSelector(
    selectedPeriod: StatsPeriod,
    onPeriodSelected: (StatsPeriod) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(StatsPeriod.entries.size) { i ->
            val period = StatsPeriod.entries[i]
            val label = when (period) {
                StatsPeriod.WEEK  -> stringResource(R.string.stats_period_week)
                StatsPeriod.MONTH -> stringResource(R.string.stats_period_month)
                StatsPeriod.YEAR  -> stringResource(R.string.stats_period_year)
                StatsPeriod.ALL   -> stringResource(R.string.stats_period_all)
            }
            val isSelected = selectedPeriod == period
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) AccentAmber else SurfaceCard,
                animationSpec = tween(200), label = "period_bg_$i"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF1A1000) else NeutralMid,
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

// ─── Summary Row ──────────────────────────────────────────────────────────────

@Composable
private fun SummaryRow(stats: StatsResult) {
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
            accentColor = AccentTeal,
            modifier = Modifier.weight(1f)
        )
        StatSummaryCard(
            value = "${"%.1f".format(stats.avgPerWeek)}",
            unit = "/周",
            label = "周均",
            accentColor = AccentAmber,
            modifier = Modifier.weight(1f)
        )
        StatSummaryCard(
            value = "${"%.1f".format(stats.avgPerMonth)}",
            unit = "/月",
            label = "月均",
            accentColor = AccentViolet,
            modifier = Modifier.weight(1f)
        )
    }
}

// ─── Stat Summary Card ────────────────────────────────────────────────────────

@Composable
fun StatSummaryCard(
    value: String,
    unit: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    // Animated entrance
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
            .background(SurfaceCard)
    ) {
        // Top accent line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accentColor.copy(alpha = 0.9f), accentColor.copy(alpha = 0.1f))
                    )
                )
                .align(Alignment.TopCenter)
        )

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
                color = NeutralMid,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// ─── Section Card ─────────────────────────────────────────────────────────────

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(AccentTeal)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
        content()
    }
}

// ─── Empty State ──────────────────────────────────────────────────────────────

@Composable
private fun EmptyStatsState() {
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
                        colors = listOf(AccentViolet.copy(alpha = 0.15f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("📊", fontSize = 36.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text("暂无统计数据", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary.copy(alpha = 0.7f))
        Spacer(Modifier.height(8.dp))
        Text(
            text = "完成几次导管护理记录后\n数据将会在这里呈现",
            fontSize = 13.sp, color = NeutralMid,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}