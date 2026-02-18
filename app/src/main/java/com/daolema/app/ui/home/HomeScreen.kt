package com.daolema.app.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.ui.home.components.*
import com.daolema.app.ui.theme.*
import kotlinx.coroutines.delay

// ─── Design tokens ───────────────────────────────────────────────────────────
private val BgDeep          = Color(0xFF080C14)
private val CardBg          = Color(0xFF111827)
private val PillBg          = Color(0xFF141D2E)
private val AccentBlue      = Color(0xFF4F8EF7)
private val AccentPurple    = Color(0xFF7C3AED)
private val GreenAlive      = Color(0xFF34D399)
private val AmberWarm       = Color(0xFFFBBF24)
private val RedRisk         = Color(0xFFF87171)
private val TextPrimary     = Color(0xFFEEF2FF)
private val TextMuted       = Color(0xFF6B7A99)
private val TextDim         = Color(0xFF3A4459)
private val BorderDefault   = Color.White.copy(alpha = 0.055f)
private val BorderAccent    = AccentBlue.copy(alpha = 0.20f)

private val AmbientGradient = Brush.radialGradient(
    0f to Color(0xFF0D1A35),
    0.55f to BgDeep,
    radius = 1800f
)
private val PrimaryGradient = Brush.linearGradient(
    listOf(AccentBlue, Color(0xFF3B72E0))
)

// ─── HomeScreen ──────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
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
            .background(brush = AmbientGradient)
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
                // Streak timer
                item { StreakTimerCard(streak = uiState.streak) }

                // Risk banner (conditional)
                uiState.risk?.let { risk ->
                    if (risk.isCurrentHourRisky) {
                        item { RiskBanner(risk = risk) }
                    }
                }

                // Challenge banner (conditional)
                uiState.activeChallenge?.let { ch ->
                    item {
                        ChallengeBanner(
                            challenge = ch,
                            streakDays = uiState.streak.currentDays
                        )
                    }
                }

                // CTA buttons
                item { ActionButtonRow(onQuick = viewModel::quickRecord, onDetail = viewModel::showDetailSheet) }

                // Recent records header + items
                if (uiState.recentRecords.isNotEmpty()) {
                    item { SectionHeader(title = "最近导管记录") }
                    items(uiState.recentRecords.take(3)) { record ->
                        RecentRecordItem(record = record)
                    }
                }
            }
        }

        // Confetti overlay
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

// ─── TopBar ──────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar() {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = (-0.02).sp
                ),
                color = TextPrimary
            )
        },
        windowInsets = WindowInsets(0.dp),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

// ─── Action buttons ───────────────────────────────────────────────────────────
@Composable
private fun ActionButtonRow(onQuick: () -> Unit, onDetail: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Primary – gradient fill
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
                    .background(brush = PrimaryGradient, shape = RoundedCornerShape(18.dp)),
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

        // Secondary – outlined
        OutlinedButton(
            onClick = onDetail,
            modifier = Modifier
                .weight(1f)
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = AccentBlue.copy(alpha = 0.07f),
                contentColor = AccentBlue
            ),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, AccentBlue.copy(0.35f))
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

// ─── Section header ───────────────────────────────────────────────────────────
@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp
        ),
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
}