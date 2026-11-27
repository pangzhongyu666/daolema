package com.daolema.app.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daolema.app.domain.model.GoalType
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.AppDivider
import com.daolema.app.ui.components.AppIconButton
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.components.SectionHeader
import com.daolema.app.ui.home.components.*
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    innerPadding: PaddingValues = PaddingValues(0.dp)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = appColors()
    var showConfetti by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36
        }
    }

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..10 -> "早安 · 清醒的一天"
            in 11..13 -> "午安 · 稳住节奏"
            in 14..17 -> "下午好 · 保持专注"
            in 18..22 -> "晚安前 · 平静收尾"
            else -> "夜深了 · 早点休息"
        }
    }

    LaunchedEffect(uiState.newAchievements) {
        if (uiState.newAchievements.isNotEmpty()) {
            showConfetti = true
            delay(2800)
            showConfetti = false
        }
    }

    LaunchedEffect(uiState.quickRecordedToast) {
        if (uiState.quickRecordedToast) {
            snackbarHostState.showSnackbar("已记下本次记录")
            viewModel.consumeQuickRecordedToast()
        }
    }

    if (uiState.newAchievements.isNotEmpty()) {
        AchievementUnlockDialog(
            achievement = uiState.newAchievements.first(),
            onDismiss = viewModel::dismissAchievement
        )
    }
    uiState.relapseMessage?.let { msg ->
        RelapseRecoveryDialog(message = msg, onDismiss = viewModel::dismissRelapse)
    }
    if (uiState.showDetailSheet) {
        RecordDetailSheet(
            onDismiss = viewModel::hideDetailSheet,
            onConfirm = { ts, dur, mood, note, tags ->
                viewModel.recordWithDetails(ts, dur, mood, note, tags)
            },
            presetTags = uiState.customTags,
            onAddCustomTag = viewModel::addCustomTag
        )
    }
    uiState.editingRecord?.let { editing ->
        RecordDetailSheet(
            editingRecord = editing,
            presetTags = uiState.customTags,
            onAddCustomTag = viewModel::addCustomTag,
            onDismiss = viewModel::dismissEditRecord,
            onConfirm = { ts, dur, mood, note, tags ->
                viewModel.updateRecord(editing, ts, dur, mood, note, tags)
            }
        )
    }

    if (uiState.showLotteryDialog) {
        DailyLotteryDialog(
            odds = uiState.lotteryOdds,
            todayResult = uiState.todayLotteryResult,
            isStealthMode = uiState.isStealthMode,
            onDraw = viewModel::drawDailyLottery,
            onGoRecord = viewModel::showDetailSheet,
            onDismiss = viewModel::hideLotteryDialog
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CollapsibleTopBar(
                title = uiState.homeTitle,
                subtitle = greeting,
                isCollapsed = isScrolled,
                modifier = Modifier.statusBarsPadding(),
                trailing = {
                    AppIconButton(
                        icon = Icons.Rounded.Casino,
                        contentDescription = "今日一签",
                        isActive = uiState.todayLotteryResult != null,
                        onClick = viewModel::showLotteryDialog
                    )
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
                contentPadding = PaddingValues(top = 4.dp, bottom = DesignTokens.Spacing.xxl)
            ) {
                item(key = "streak_card") {
                    StreakTimerCard(
                        streak = uiState.streak,
                        challenge = uiState.activeChallenge,
                        visualMode = uiState.visualMode,
                        totalRootDays = uiState.totalRootDays,
                        onToggleVisualMode = viewModel::toggleVisualMode
                    )
                }

                item(key = "period_stats") {
                    PeriodStatsStrip(uiState = uiState)
                }

                val risk = uiState.risk
                if (risk != null && risk.isCurrentHourRisky) {
                    item(key = "risk_banner") {
                        RiskBanner(
                            risk = risk,
                            modifier = Modifier.animateItem()
                        )
                    }
                }

                item(key = "record_actions") {
                    RecordActionsRow(
                        onDetailedClick = viewModel::showDetailSheet,
                        onQuickClick = viewModel::quickRecord
                    )
                }

                if (uiState.recentRecords.isNotEmpty()) {
                    item(key = "recent_header") {
                        SectionHeader(
                            title = "最近记录",
                            modifier = Modifier.padding(top = DesignTokens.Spacing.xs)
                        )
                    }
                    items(
                        items = uiState.recentRecords.take(3),
                        key = { record -> record.id }
                    ) { record ->
                        RecentRecordItem(
                            record = record,
                            onClick = { viewModel.startEditRecord(record) },
                            modifier = Modifier.animateItem()
                        )
                    }
                } else {
                    item(key = "empty_hint") {
                        EmptyHomeHint(onRecordClick = viewModel::showDetailSheet)
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(innerPadding)
                .padding(horizontal = DesignTokens.Spacing.lg, vertical = DesignTokens.Spacing.sm)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = colors.bgElevated,
                contentColor = colors.textPrimary,
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            )
        }

        if (showConfetti) {
            ConfettiAnimation(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun PeriodStatsStrip(uiState: HomeViewModel.UiState) {
    val colors = appColors()
    val stats = listOf(
        Triple("今日", uiState.todayCount, colors.accentPrimary),
        Triple("本周", uiState.weekCount, colors.accentSecondary),
        Triple("本月", uiState.monthCount, colors.accentTertiary)
    )

    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg),
        elevation = DesignTokens.Elevation.sm
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = DesignTokens.Spacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                stats.forEachIndexed { index, (label, count, accent) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedContent(
                            targetState = count,
                            transitionSpec = {
                                (slideInVertically { it / 2 } + fadeIn(AppMotion.quickFade(160)))
                                    .togetherWith(slideOutVertically { -it / 2 } + fadeOut(AppMotion.quickFade(120)))
                            },
                            label = "stat_count_$index"
                        ) { targetCount ->
                            Text(
                                text = targetCount.toString(),
                                style = AppTextStyles.TabularDigit,
                                fontSize = 22.sp,
                                color = if (targetCount > 0) accent else colors.textPrimary
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMuted
                        )
                    }
                    if (index < stats.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(colors.borderSubtle)
                        )
                    }
                }
            }

            if (uiState.goalProgressList.isNotEmpty()) {
                AppDivider(modifier = Modifier.padding(horizontal = DesignTokens.Spacing.lg))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DesignTokens.Spacing.lg, vertical = DesignTokens.Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.goalProgressList.forEach { goal ->
                        val barColor = when {
                            goal.type == GoalType.MIN_INTERVAL_DAYS ->
                                if (goal.isWithinPlan) colors.success else colors.accentTertiary
                            goal.isWithinPlan -> colors.accentPrimary
                            else -> colors.warning
                        }
                        val animatedFraction by animateFloatAsState(
                            targetValue = goal.progressFraction,
                            animationSpec = AppMotion.gentleSpring(),
                            label = "home_goal_${goal.goal.id}"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = goal.type.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = goal.statusText,
                                    fontSize = 11.sp,
                                    color = barColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(colors.bgTertiary)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(
                                            animatedFraction.coerceAtLeast(if (goal.currentValue > 0) 0.04f else 0f)
                                        )
                                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                        .background(barColor)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordActionsRow(
    onDetailedClick: () -> Unit,
    onQuickClick: () -> Unit
) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current

    val primaryInteraction = remember { MutableInteractionSource() }
    val primaryPressed by primaryInteraction.collectIsPressedAsState()
    val primaryScale by animateFloatAsState(
        targetValue = if (primaryPressed) 0.97f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "primary_record_scale"
    )

    val quickInteraction = remember { MutableInteractionSource() }
    val quickPressed by quickInteraction.collectIsPressedAsState()
    val quickScale by animateFloatAsState(
        targetValue = if (quickPressed) 0.95f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "quick_record_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(DesignTokens.ButtonHeight.xl)
                .scale(primaryScale)
                .clip(RoundedCornerShape(DesignTokens.Radius.lg))
                .background(brush = colors.primaryGradient)
                .clickable(
                    interactionSource = primaryInteraction,
                    indication = null,
                    role = Role.Button
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDetailedClick()
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.md),
                tint = Color.White
            )
            Spacer(Modifier.width(DesignTokens.Spacing.sm))
            Text(
                text = "详细记录",
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = Color.White
            )
        }

        Row(
            modifier = Modifier
                .width(104.dp)
                .height(DesignTokens.ButtonHeight.xl)
                .scale(quickScale)
                .clip(RoundedCornerShape(DesignTokens.Radius.lg))
                .background(colors.bgSecondary)
                .border(
                    width = 1.dp,
                    color = colors.accentSecondary.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(DesignTokens.Radius.lg)
                )
                .clickable(
                    interactionSource = quickInteraction,
                    indication = null,
                    role = Role.Button
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onQuickClick()
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.sm),
                tint = colors.accentSecondary
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "快记",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.accentSecondary
            )
        }
    }
}

@Composable
private fun EmptyHomeHint(onRecordClick: () -> Unit) {
    val colors = appColors()
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg),
        onClick = onRecordClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.xl),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(DesignTokens.Radius.md))
                    .background(colors.accentPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = null,
                    tint = colors.accentPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "还没有记录",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "点此记下第一笔，开启计时与统计",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }
        }
    }
}
