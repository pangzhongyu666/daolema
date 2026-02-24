package com.daolema.app.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.home.components.*
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    innerPadding: PaddingValues = PaddingValues(0.dp)
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = appColors()
    var showConfetti by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CollapsibleTopBar(
                title = stringResource(R.string.app_name),
                subtitle = "坚持每一天，改变从现在开始",
                isCollapsed = isScrolled,
                modifier = Modifier.statusBarsPadding()
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
                contentPadding = PaddingValues(bottom = DesignTokens.Spacing.xxl)
            ) {
                item { StreakTimerCard(streak = uiState.streak, challenge = uiState.activeChallenge) }

                uiState.risk?.let { risk ->
                    if (risk.isCurrentHourRisky) {
                        item { RiskBanner(risk = risk) }
                    }
                }

                item { RecordButton(onClick = viewModel::showDetailSheet) }

                if (uiState.recentRecords.isNotEmpty()) {
                    item { SectionHeader(title = "最近记录") }
                    items(
                        items = uiState.recentRecords.take(3),
                        key = { record -> record.id }
                    ) { record ->
                        RecentRecordItem(record = record)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordButton(onClick: () -> Unit) {
    val colors = appColors()
    
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg)
            .height(DesignTokens.ButtonHeight.xl),
        shape = RoundedCornerShape(DesignTokens.Radius.lg),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = colors.primaryGradient, shape = RoundedCornerShape(DesignTokens.Radius.lg)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(DesignTokens.IconSize.md), tint = Color.White)
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                Text(
                    "记录一次",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White,
                    letterSpacing = 0.3.sp
                )
            }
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
        modifier = Modifier.padding(horizontal = DesignTokens.Spacing.xxl, vertical = DesignTokens.Spacing.xs)
    )
}
