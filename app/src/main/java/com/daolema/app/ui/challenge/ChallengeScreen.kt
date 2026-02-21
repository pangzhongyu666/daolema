package com.daolema.app.ui.challenge

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.ui.home.components.ChallengeBanner
import java.text.SimpleDateFormat
import java.util.*

// ─── Tokens ───────────────────────────────────────────────────────────────────
private val BgColor     = Color(0xFF0B0F18)
private val CardBg      = Color(0xFF131A26)
private val AccentBlue  = Color(0xFF4F8EF7)
private val GreenDone   = Color(0xFF34D399)
private val RedSoft     = Color(0xFFF87171)
private val TextPrimary = Color(0xFFE8EDF8)
private val TextMuted   = Color(0xFF5C6B85)
private val TextDim     = Color(0xFF2E3A4E)
private val BorderColor = Color.White.copy(alpha = 0.07f)

// ─── Screen ───────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(viewModel: ChallengeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showGiveUpDialog by remember { mutableStateOf(false) }

    if (uiState.showCreateDialog) {
        CreateChallengeDialog(
            onDismiss = viewModel::hideCreateDialog,
            onCreate  = viewModel::createChallenge
        )
    }

    if (showGiveUpDialog) {
        GiveUpDialog(
            onConfirm = { viewModel.abandonChallenge(); showGiveUpDialog = false },
            onDismiss = { showGiveUpDialog = false }
        )
    }

    Scaffold(
        containerColor = BgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.challenge_screen_title),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        letterSpacing = (-0.02).sp,
                        color = TextPrimary
                    )
                },
                windowInsets = WindowInsets(0.dp),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {

            // ── Active challenge or empty state ──────────────────────────
            item {
                if (uiState.activeChallenge != null) {
                    ActiveChallengeSection(
                        challenge   = uiState.activeChallenge!!,
                        streakDays  = uiState.currentStreakDays,
                        onGiveUp    = { showGiveUpDialog = true },
                        onComplete  = viewModel::completeChallenge
                    )
                } else {
                    CreateChallengeCard(
                        onQuickCreate  = viewModel::createChallenge,
                        onCustomCreate = viewModel::showCreateDialog
                    )
                }
            }

            // ── Past challenges ──────────────────────────────────────────
            if (uiState.pastChallenges.isNotEmpty()) {
                item {
                    SectionLabel(
                        text     = stringResource(R.string.challenge_past),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(uiState.pastChallenges) { challenge ->
                    PastChallengeItem(challenge = challenge)
                }
            }
        }
    }
}

// ─── Active section ───────────────────────────────────────────────────────────
@Composable
private fun ActiveChallengeSection(
    challenge:  Challenge,
    streakDays: Int,
    onGiveUp:   () -> Unit,
    onComplete: () -> Unit
) {
    val isComplete = streakDays >= challenge.targetDays

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChallengeBanner(challenge = challenge, streakDays = streakDays)

        // Complete CTA (only visible when target reached)
        if (isComplete) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GreenDone.copy(.12f))
                    .border(1.dp, GreenDone.copy(.28f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick  = onComplete,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        stringResource(R.string.challenge_claim_reward),
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp,
                        color      = GreenDone
                    )
                }
            }
        }

        // Give-up button — outlined, understated
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(RedSoft.copy(.08f))
                .border(1.dp, RedSoft.copy(.22f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick  = onGiveUp,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    stringResource(R.string.challenge_give_up),
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 13.5.sp,
                    color      = RedSoft
                )
            }
        }
    }
}

// ─── Empty / create card ──────────────────────────────────────────────────────
@Composable
private fun CreateChallengeCard(
    onQuickCreate:  (Int) -> Unit,
    onCustomCreate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardBg)
            .border(1.dp, BorderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🎯", fontSize = 44.sp)
        Spacer(Modifier.height(14.dp))

        Text(
            text       = stringResource(R.string.challenge_create_title),
            fontWeight = FontWeight.ExtraBold,
            fontSize   = 18.sp,
            color      = TextPrimary,
            letterSpacing = (-0.01).sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text       = stringResource(R.string.challenge_create_subtitle),
            fontSize   = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color      = TextMuted,
            textAlign  = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))

        // Quick-pick buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(7, 30, 90).forEach { days ->
                QuickDayButton(
                    days     = days,
                    onClick  = { onQuickCreate(days) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        TextButton(onClick = onCustomCreate) {
            Text(
                text       = stringResource(R.string.challenge_create_custom),
                fontWeight = FontWeight.SemiBold,
                fontSize   = 12.5.sp,
                color      = AccentBlue
            )
        }
    }
}

@Composable
private fun QuickDayButton(days: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AccentBlue.copy(.08f))
            .border(1.dp, AccentBlue.copy(.18f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        TextButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text       = "$days",
                    fontFamily = FontFamily.Monospace,
                    fontSize   = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color      = TextPrimary
                )
                Text(
                    text       = stringResource(R.string.challenge_days),
                    fontSize   = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color      = TextMuted,
                    letterSpacing = 0.04.sp
                )
            }
        }
    }
}

// ─── Past challenge item ──────────────────────────────────────────────────────
@Composable
private fun PastChallengeItem(challenge: Challenge) {
    val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
    val isCompleted = challenge.isCompleted
    val iconColor   = if (isCompleted) GreenDone else RedSoft
    val statusText  = if (isCompleted) stringResource(R.string.challenge_completed) else stringResource(R.string.challenge_failed)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icon box
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconColor.copy(.10f), RoundedCornerShape(10.dp))
                .border(1.dp, iconColor.copy(.18f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(if (isCompleted) "🏆" else "✕", fontSize = 15.sp, color = iconColor)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = "${challenge.targetDays}${stringResource(R.string.challenge_days)}${stringResource(R.string.challenge_name_suffix)}",
                fontSize   = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color      = TextPrimary
            )
            Text(
                text       = dateFormat.format(Date(challenge.startTime)),
                fontSize   = 11.sp,
                color      = TextMuted,
                modifier   = Modifier.padding(top = 2.dp)
            )
        }

        Text(
            text       = statusText,
            fontSize   = 11.sp,
            fontWeight = FontWeight.Bold,
            color      = iconColor
        )
    }
}

// ─── Give-up dialog ───────────────────────────────────────────────────────────
@Composable
private fun GiveUpDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardBg,
        titleContentColor = TextPrimary,
        textContentColor  = TextMuted,
        title = { Text(stringResource(R.string.challenge_give_up_title), fontWeight = FontWeight.Bold) },
        text  = { Text(stringResource(R.string.challenge_give_up_message)) },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(RedSoft.copy(.12f))
                    .border(1.dp, RedSoft.copy(.25f), RoundedCornerShape(10.dp))
            ) {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(R.string.confirm), color = RedSoft, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TextMuted)
            }
        }
    )
}

// ─── Create dialog ────────────────────────────────────────────────────────────
@Composable
private fun CreateChallengeDialog(onDismiss: () -> Unit, onCreate: (Int) -> Unit) {
    var days by remember { mutableFloatStateOf(30f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardBg,
        titleContentColor = TextPrimary,
        textContentColor  = TextMuted,
        title = {
            Text(stringResource(R.string.challenge_create_title), fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.challenge_target_label), color = TextMuted, fontSize = 13.sp)
                    Text(
                        "${days.toInt()} 天",
                        fontFamily = FontFamily.Monospace,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color      = AccentBlue
                    )
                }
                Slider(
                    value       = days,
                    onValueChange = { days = it },
                    valueRange  = 3f..365f,
                    colors      = SliderDefaults.colors(
                        thumbColor       = AccentBlue,
                        activeTrackColor = AccentBlue,
                        inactiveTrackColor = Color.White.copy(.08f)
                    )
                )
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentBlue.copy(.12f))
                    .border(1.dp, AccentBlue.copy(.25f), RoundedCornerShape(10.dp))
            ) {
                TextButton(onClick = { onCreate(days.toInt()) }) {
                    Text(stringResource(R.string.challenge_start), color = AccentBlue, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TextMuted)
            }
        }
    )
}

// ─── Section label ────────────────────────────────────────────────────────────
@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text  = text.uppercase(),
        fontSize   = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.12.sp,
        color = TextDim,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 2.dp)
    )
}