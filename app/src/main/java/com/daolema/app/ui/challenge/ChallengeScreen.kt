package com.daolema.app.ui.challenge

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.domain.model.GoalProgress
import com.daolema.app.domain.model.GoalType
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.components.SectionHeader
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChallengeScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36 }
    }

    if (uiState.showCreateDialog) {
        CreateChallengeDialog(
            onDismiss = viewModel::hideCreateDialog,
            onConfirm = { target -> viewModel.createChallenge(target) }
        )
    }

    if (uiState.showGoalDialog) {
        val existingForType = uiState.editingGoalType?.let { t ->
            uiState.goalProgressList.find { it.type == t }?.targetValue
        }
        RhythmGoalDialog(
            initialType = uiState.editingGoalType ?: GoalType.WEEKLY_LIMIT,
            initialValue = existingForType,
            onDismiss = viewModel::hideGoalDialog,
            onConfirm = { type, value -> viewModel.saveGoal(type, value) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
            .padding(innerPadding)
    ) {
        CollapsibleTopBar(
            title = "挑战",
            subtitle = "立个小目标，一步步走稳",
            isCollapsed = isScrolled,
            modifier = Modifier.statusBarsPadding()
        )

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
            item(key = "active_or_create") {
                val active = uiState.activeChallenge
                if (active != null) {
                    ActiveChallengeCard(
                        challenge = active,
                        currentStreakDays = uiState.currentStreakDays,
                        onComplete = viewModel::completeChallenge,
                        onAbandon = viewModel::abandonChallenge
                    )
                } else {
                    CreateChallengeCard(onCreateClick = viewModel::showCreateDialog)
                }
            }

            item(key = "rhythm_goals_section") {
                RhythmGoalsSection(
                    goals = uiState.goalProgressList,
                    onAddClick = { viewModel.showGoalDialog(null) },
                    onEditClick = { viewModel.showGoalDialog(it.type) },
                    onRemoveClick = { viewModel.removeGoal(it.goal.id) }
                )
            }

            if (uiState.pastChallenges.isNotEmpty()) {
                item(key = "past_header") {
                    SectionHeader(
                        title = "历史挑战",
                        modifier = Modifier.padding(top = DesignTokens.Spacing.sm, start = 0.dp, end = 0.dp)
                    )
                }
                items(
                    items = uiState.pastChallenges,
                    key = { it.id }
                ) { challenge ->
                    PastChallengeCard(
                        challenge = challenge,
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateChallengeDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val colors = appColors()
    val presetTargets = listOf(3, 7, 14, 21, 30, 60, 90, 180, 365)
    var selectedTarget by remember { mutableStateOf<Int?>(7) }
    var customDays by remember { mutableStateOf("") }
    var isCustomMode by remember { mutableStateOf(false) }

    val finalTarget = if (isCustomMode) {
        customDays.toIntOrNull()?.takeIf { it in 1..9999 }
    } else {
        selectedTarget
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text("挑战目标", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column {
                Text(
                    text = "选择目标天数",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(DesignTokens.Spacing.md))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(162.dp),
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                ) {
                    gridItems(presetTargets) { target ->
                        val isSelected = target == selectedTarget && !isCustomMode
                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                .background(if (isSelected) colors.accentPrimary else colors.bgTertiary)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) colors.accentPrimary else colors.borderSubtle,
                                    shape = RoundedCornerShape(DesignTokens.Radius.md)
                                )
                                .clickable {
                                    selectedTarget = target
                                    isCustomMode = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${target} 天",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else colors.textPrimary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(DesignTokens.Spacing.md))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.Radius.md))
                        .clickable {
                            isCustomMode = !isCustomMode
                            if (isCustomMode) selectedTarget = null
                        }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isCustomMode) colors.accentPrimary else colors.bgTertiary)
                            .border(
                                width = 1.dp,
                                color = if (isCustomMode) colors.accentPrimary else colors.borderDefault,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCustomMode) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = Color.White
                            )
                        }
                    }
                    Text(
                        text = "自定义天数",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    )
                }

                if (isCustomMode) {
                    Spacer(Modifier.height(DesignTokens.Spacing.sm))
                    OutlinedTextField(
                        value = customDays,
                        onValueChange = {
                            if (it.all { c -> c.isDigit() } && it.length <= 4) {
                                customDays = it
                            }
                        },
                        placeholder = { Text("1–9999 天") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(DesignTokens.Radius.md),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentPrimary,
                            unfocusedBorderColor = colors.borderDefault,
                            focusedContainerColor = colors.bgTertiary,
                            unfocusedContainerColor = colors.bgTertiary,
                            cursorColor = colors.accentPrimary
                        ),
                        trailingIcon = {
                            Text("天", fontSize = 14.sp, color = colors.textMuted, modifier = Modifier.padding(end = 12.dp))
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { finalTarget?.let(onConfirm) },
                enabled = finalTarget != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = colors.bgTertiary
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            ) {
                Text("开始挑战", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@Composable
private fun CreateChallengeCard(onCreateClick: () -> Unit) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "create_challenge_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.xl))
            .background(brush = colors.primaryGradient)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCreateClick()
            }
            .padding(DesignTokens.Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = Color.White
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.lg))

        Text(
            text = "开启新挑战",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "选一个切合实际的天数，每天收获清晰反馈",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun ActiveChallengeCard(
    challenge: Challenge,
    currentStreakDays: Int,
    onComplete: () -> Unit,
    onAbandon: () -> Unit
) {
    val colors = appColors()

    val elapsedDays = ((System.currentTimeMillis() - challenge.startTime) / 86_400_000L).toInt()
    val effectiveDays = minOf(elapsedDays, currentStreakDays).coerceAtLeast(0)
    val progress = (effectiveDays.toFloat() / challenge.targetDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val isCompleted = effectiveDays >= challenge.targetDays
    val remainingDays = (challenge.targetDays - effectiveDays).coerceAtLeast(0)

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = AppMotion.gentleSpring(),
        label = "active_challenge_progress"
    )

    var showAbandonDialog by remember { mutableStateOf(false) }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("结束挑战？", fontWeight = FontWeight.Bold) },
            text = { Text("本次挑战将记入历史，可随时重开。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAbandon()
                        showAbandonDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.danger)
                ) {
                    Text("放弃", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text("继续坚持", color = colors.accentPrimary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.xl))
            .background(brush = colors.primaryGradient)
            .padding(DesignTokens.Spacing.xxl)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isCompleted) "已达成" else "进行中",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${challenge.targetDays} 天目标",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isCompleted) "很出色，收下这份成就吧" else "还差 $remainingDays 天",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            // 环形完成度
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 6.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.22f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color.White,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(animatedProgress * 100).toInt()}%",
                    style = AppTextStyles.TabularDigit,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.height(DesignTokens.Spacing.xl))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "已坚持 $effectiveDays / ${challenge.targetDays} 天",
                style = AppTextStyles.TabularDigit,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = "起于 ${SimpleDateFormat("MM/dd", Locale.getDefault()).format(Date(challenge.startTime))}",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.78f)
            )
        }

        Spacer(Modifier.height(DesignTokens.Spacing.lg))

        if (isCompleted) {
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight.md),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = colors.accentPrimary
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("领取徽章", fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedButton(
                onClick = { showAbandonDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DesignTokens.ButtonHeight.sm),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            ) {
                Text("放弃挑战", fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun PastChallengeCard(
    challenge: Challenge,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val dateFormat = remember { SimpleDateFormat("MM/dd", Locale.getDefault()) }
    val startDate = remember(challenge.startTime) { dateFormat.format(Date(challenge.startTime)) }
    val endDate = remember(challenge.endTime) {
        challenge.endTime?.let { dateFormat.format(Date(it)) } ?: "进行中"
    }
    val elapsedDays = remember(challenge.startTime, challenge.endTime) {
        val end = challenge.endTime ?: System.currentTimeMillis()
        ((end - challenge.startTime) / 86_400_000L).toInt().coerceAtLeast(0)
    }

    val accent = if (challenge.isCompleted) colors.success else colors.textMuted

    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DesignTokens.Spacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${challenge.targetDays} 天挑战",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.Radius.full))
                            .background(accent.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (challenge.isCompleted) "已完成" else "未完成",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = accent
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$startDate – $endDate · 坚持 $elapsedDays 天",
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )
            }

            Icon(
                imageVector = if (challenge.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RemoveCircleOutline,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = accent
            )
        }
    }
}

@Composable
private fun RhythmGoalsSection(
    goals: List<GoalProgress>,
    onAddClick: () -> Unit,
    onEditClick: (GoalProgress) -> Unit,
    onRemoveClick: (GoalProgress) -> Unit
) {
    val colors = appColors()

    Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = DesignTokens.Spacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "节律目标",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
                Text(
                    text = "循序渐进控频",
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                    .background(colors.accentPrimary.copy(alpha = 0.12f))
                    .clickable(onClick = onAddClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = colors.accentPrimary
                )
                Text(
                    text = if (goals.isEmpty()) "设定" else "管理",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.accentPrimary
                )
            }
        }

        if (goals.isEmpty()) {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onAddClick
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(DesignTokens.Spacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(colors.accentSecondary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = colors.accentSecondary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "暂无节律目标",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "可设周/月上限或最小间隔",
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        } else {
            goals.forEach { progress ->
                val accent = when {
                    progress.type == GoalType.MIN_INTERVAL_DAYS ->
                        if (progress.isWithinPlan) colors.success else colors.accentTertiary
                    progress.isWithinPlan -> colors.accentPrimary
                    else -> colors.warning
                }
                val animatedProgress by animateFloatAsState(
                    targetValue = progress.progressFraction,
                    animationSpec = AppMotion.gentleSpring(),
                    label = "goal_progress_${progress.goal.id}"
                )

                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onEditClick(progress) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(DesignTokens.Spacing.lg)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = progress.type.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                        .background(accent.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (progress.type == GoalType.MIN_INTERVAL_DAYS) {
                                            "≥ ${progress.targetValue} 天"
                                        } else {
                                            "≤ ${progress.targetValue} ${progress.type.unit}"
                                        },
                                        style = AppTextStyles.TabularDigit,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = accent
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onRemoveClick(progress) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "关闭目标",
                                    modifier = Modifier.size(16.dp),
                                    tint = colors.textMuted
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = progress.statusText,
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )

                        Spacer(Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                .background(colors.bgTertiary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(
                                        animatedProgress.coerceAtLeast(if (progress.currentValue > 0) 0.04f else 0f)
                                    )
                                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                    .background(accent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RhythmGoalDialog(
    initialType: GoalType,
    initialValue: Int?,
    onDismiss: () -> Unit,
    onConfirm: (GoalType, Int) -> Unit
) {
    val colors = appColors()
    var selectedType by remember(initialType) { mutableStateOf(initialType) }
    var valueText by remember(selectedType, initialValue) {
        mutableStateOf(
            (if (selectedType == initialType && initialValue != null) initialValue else selectedType.presetValues[1])
                .toString()
        )
    }

    val parsedValue = valueText.toIntOrNull()?.takeIf { it in selectedType.range }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text("节律目标", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GoalType.entries.forEach { type ->
                        val isSelected = type == selectedType
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                .background(if (isSelected) colors.accentPrimary else colors.bgTertiary)
                                .clickable { selectedType = type },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (type) {
                                    GoalType.WEEKLY_LIMIT -> "每周上限"
                                    GoalType.MONTHLY_LIMIT -> "每月上限"
                                    GoalType.MIN_INTERVAL_DAYS -> "最小间隔"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else colors.textSecondary
                            )
                        }
                    }
                }

                Text(
                    text = selectedType.description,
                    fontSize = 12.sp,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedType.presetValues.forEach { preset ->
                        val isSelected = parsedValue == preset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                .background(if (isSelected) colors.accentPrimary.copy(alpha = 0.16f) else colors.bgTertiary)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) colors.accentPrimary else colors.borderSubtle,
                                    shape = RoundedCornerShape(DesignTokens.Radius.md)
                                )
                                .clickable { valueText = preset.toString() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = preset.toString(),
                                style = AppTextStyles.TabularDigit,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) colors.accentPrimary else colors.textPrimary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = valueText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 2) {
                            valueText = input
                        }
                    },
                    label = { Text("自定义（${selectedType.range.first}–${selectedType.range.last}）") },
                    trailingIcon = {
                        Text(
                            text = selectedType.unit,
                            fontSize = 12.sp,
                            color = colors.textMuted,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.borderDefault,
                        focusedContainerColor = colors.bgTertiary,
                        unfocusedContainerColor = colors.bgTertiary,
                        cursorColor = colors.accentPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsedValue?.let { onConfirm(selectedType, it) } },
                enabled = parsedValue != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = colors.bgTertiary
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            ) {
                Text("保存", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}
