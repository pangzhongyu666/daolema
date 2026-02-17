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
import com.daolema.app.ui.home.components.*
import com.daolema.app.ui.theme.MainBackgroundGradient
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
            topBar = {
                TopAppBar(
                    title = { Text("DaoLeMa", color = MaterialTheme.colorScheme.onBackground) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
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
                        Button(
                            onClick = viewModel::quickRecord,
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 6.dp,
                                pressedElevation = 2.dp
                            )
                        ) {
                            Text("⚡ Quick Record")
                        }
                        OutlinedButton(
                            onClick = viewModel::showDetailSheet,
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onBackground
                            )
                        ) {
                            Text("📝 Details")
                        }
                    }
                }

                // Recent records header
                if (uiState.recentRecords.isNotEmpty()) {
                    item {
                        Text(
                            "Recent Activity",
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
