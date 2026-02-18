package com.daolema.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.daolema.app.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import com.daolema.app.ui.home.components.AchievementUnlockDialog
import com.daolema.app.ui.home.components.ChallengeBanner
import com.daolema.app.ui.home.components.ConfettiAnimation
import com.daolema.app.ui.home.components.RecentRecordItem
import com.daolema.app.ui.home.components.RecordDetailSheet
import com.daolema.app.ui.home.components.RelapseRecoveryDialog
import com.daolema.app.ui.home.components.RiskBanner
import com.daolema.app.ui.home.components.StatChipRow
import com.daolema.app.ui.home.components.StreakTimerCard
import com.daolema.app.ui.theme.MainBackgroundGradient
import com.daolema.app.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showConfetti by remember { mutableStateOf(false) }

    // Trigger confetti when achievements are unlocked
    LaunchedEffect(uiState.newAchievements) {
        if (uiState.newAchievements.isNotEmpty()) {
            showConfetti = true
            delay(3000)
            showConfetti = false
        }
    }

    // Achievement unlock dialog
    if (uiState.newAchievements.isNotEmpty()) {
        AchievementUnlockDialog(
            achievement = uiState.newAchievements.first(),
            onDismiss = viewModel::dismissAchievement
        )
    }

    // Relapse recovery dialog
    uiState.relapseMessage?.let { message ->
        RelapseRecoveryDialog(
            message = message,
            onDismiss = viewModel::dismissRelapse
        )
    }

    // Detail record sheet
    if (uiState.showDetailSheet) {
        RecordDetailSheet(
            onDismiss = viewModel::hideDetailSheet,
            onConfirm = { timestamp, duration, mood, note, tags ->
                viewModel.recordWithDetails(timestamp, duration, mood, note, tags)
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = MainBackgroundGradient)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            // Remove default TopBar padding/inset handling if custom needed, but usually Scaffold handles it.
            // User said "TopBar too wide" (maybe too tall?). Let's use a smaller, cleaner header or just custom Row.
            topBar = {
                TopAppBar(title = { Text(stringResource(R.string.app_name)) },
                    windowInsets = WindowInsets(0.dp),    // 去掉默认边距
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = TextPrimary
                    )
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp) // Space for FAB/Nav
            ) {
                // Streak Timer (redesigned)
                item {
                    StreakTimerCard(streak = uiState.streak)
                }

                // Stats chips
                item {
                    StatChipRow(
                        todayCount = uiState.todayCount,
                        weekCount = uiState.weekCount,
                        monthCount = uiState.monthCount
                    )
                }

                // Risk banner
                uiState.risk?.let { risk ->
                    if (risk.isCurrentHourRisky) {
                        item {
                            RiskBanner(risk = risk)
                        }
                    }
                }

                // Challenge banner
                uiState.activeChallenge?.let { challenge ->
                    item {
                        ChallengeBanner(
                            challenge = challenge,
                            streakDays = uiState.streak.currentDays
                        )
                    }
                }

                // Action buttons
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 主按钮 - 渐变背景
                        Button(
                            onClick = viewModel::quickRecord,
                            modifier = Modifier.weight(1f).height(58.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 8.dp,
                                pressedElevation = 4.dp
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Rounded.FlashOn, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.home_quick_record),
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                            )
                        }
                        // 次按钮 - 更明显的边框
                        OutlinedButton(
                            onClick = viewModel::showDetailSheet,
                            modifier = Modifier.weight(1f).height(58.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                stringResource(R.string.home_details),
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Recent records header
                if (uiState.recentRecords.isNotEmpty()) {
                    item {
                        Text(
                            "最近导管记录",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    items(uiState.recentRecords) { record ->
                        RecentRecordItem(record = record)
                    }
                }
            }
        }

        // Confetti Overlay
        AnimatedVisibility(
            visible = showConfetti,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            ConfettiAnimation()
        }
    }
}
