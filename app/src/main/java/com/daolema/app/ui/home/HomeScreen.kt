package com.daolema.app.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.ui.home.components.*
import com.daolema.app.ui.theme.appColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = appColors()
    var showConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.newAchievements) {
        if (uiState.newAchievements.isNotEmpty()) {
            showConfetti = true
            delay(3000)
            showConfetti = false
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
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { HomeTopBar() }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                item { StreakTimerCard(streak = uiState.streak) }

                uiState.risk?.let { risk ->
                    if (risk.isCurrentHourRisky) {
                        item { RiskBanner(risk = risk) }
                    }
                }

                uiState.activeChallenge?.let { ch ->
                    item {
                        ChallengeBanner(
                            challenge = ch,
                            streakDays = uiState.streak.currentDays
                        )
                    }
                }

                item { ActionButtonRow(onQuick = viewModel::quickRecord, onDetail = viewModel::showDetailSheet) }

                if (uiState.recentRecords.isNotEmpty()) {
                    item { SectionHeader(title = "最近导管记录") }
                    items(uiState.recentRecords.take(3)) { record ->
                        RecentRecordItem(record = record)
                    }
                }
            }
        }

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar() {
    val colors = appColors()
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = (-0.02).sp
                ),
                color = colors.textPrimary
            )
        },
        windowInsets = WindowInsets(0.dp),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

@Composable
private fun ActionButtonRow(onQuick: () -> Unit, onDetail: () -> Unit) {
    val colors = appColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onQuick,
            modifier = Modifier
                .weight(1f)
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(0.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = colors.primaryGradient, shape = RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.FlashOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.home_quick_record),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onDetail,
            modifier = Modifier
                .weight(1f)
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.accentPrimary.copy(alpha = 0.07f),
                contentColor = colors.accentPrimary
            ),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, colors.accentPrimary.copy(0.35f))
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                stringResource(R.string.home_details),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val colors = appColors()
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp
        ),
        color = colors.textMuted,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}
