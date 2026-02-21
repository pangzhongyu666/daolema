package com.daolema.app.ui.challenge

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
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
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.home.components.ChallengeBanner
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(
    viewModel: ChallengeViewModel = hiltViewModel(),
    innerPadding: PaddingValues = PaddingValues(0.dp)
) {
    val uiState by viewModel.uiState.collectAsState()
    val colors = appColors()
    var showGiveUpDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val isScrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    if (uiState.showCreateDialog) {
        CreateChallengeDialog(
            onDismiss = viewModel::hideCreateDialog,
            onCreate = viewModel::createChallenge
        )
    }

    if (showGiveUpDialog) {
        GiveUpDialog(
            onConfirm = { viewModel.abandonChallenge(); showGiveUpDialog = false },
            onDismiss = { showGiveUpDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgPrimary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CollapsibleTopBar(
                title = stringResource(R.string.challenge_screen_title),
                subtitle = "设定目标，挑战自我",
                isCollapsed = isScrolled,
                modifier = Modifier.statusBarsPadding()
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    if (uiState.activeChallenge != null) {
                        ActiveChallengeSection(
                            challenge = uiState.activeChallenge!!,
                            streakDays = uiState.currentStreakDays,
                            onGiveUp = { showGiveUpDialog = true },
                            onComplete = viewModel::completeChallenge
                        )
                    } else {
                        CreateChallengeCard(
                            onQuickCreate = viewModel::createChallenge,
                            onCustomCreate = viewModel::showCreateDialog
                        )
                    }
                }

                if (uiState.pastChallenges.isNotEmpty()) {
                    item {
                        SectionLabel(
                            text = stringResource(R.string.challenge_past),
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
}

@Composable
private fun ActiveChallengeSection(
    challenge: Challenge,
    streakDays: Int,
    onGiveUp: () -> Unit,
    onComplete: () -> Unit
) {
    val colors = appColors()
    val isComplete = streakDays >= challenge.targetDays

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ChallengeBanner(challenge = challenge, streakDays = streakDays)

        if (isComplete) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.success.copy(.12f))
                    .border(1.dp, colors.success.copy(.28f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.success
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.challenge_claim_reward),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = colors.success
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.danger.copy(.08f))
                .border(1.dp, colors.danger.copy(.22f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick = onGiveUp,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    stringResource(R.string.challenge_give_up),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = colors.danger
                )
            }
        }
    }
}

@Composable
private fun CreateChallengeCard(
    onQuickCreate: (Int) -> Unit,
    onCustomCreate: () -> Unit
) {
    val colors = appColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.bgSecondary)
            .border(1.dp, colors.borderDefault, RoundedCornerShape(18.dp))
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.Flag,
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = colors.accentPrimary
        )
        Spacer(Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.challenge_create_title),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = colors.textPrimary,
            letterSpacing = (-0.01).sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.challenge_create_subtitle),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(7, 30, 90).forEach { days ->
                QuickDayButton(
                    days = days,
                    onClick = { onQuickCreate(days) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        TextButton(onClick = onCustomCreate) {
            Text(
                text = stringResource(R.string.challenge_create_custom),
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = colors.accentPrimary
            )
        }
    }
}

@Composable
private fun QuickDayButton(days: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = appColors()
    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.accentPrimary.copy(.08f))
            .border(1.dp, colors.accentPrimary.copy(.18f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        TextButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$days",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary
                )
                Text(
                    text = stringResource(R.string.challenge_days),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textSecondary,
                    letterSpacing = 0.04.sp
                )
            }
        }
    }
}

@Composable
private fun PastChallengeItem(challenge: Challenge) {
    val colors = appColors()
    val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
    val isCompleted = challenge.isCompleted
    val iconColor = if (isCompleted) colors.success else colors.danger
    val statusText = if (isCompleted) stringResource(R.string.challenge_completed) else stringResource(R.string.challenge_failed)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.bgSecondary)
            .border(1.dp, colors.borderDefault, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconColor.copy(.10f), RoundedCornerShape(10.dp))
                .border(1.dp, iconColor.copy(.18f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Rounded.EmojiEvents else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = iconColor
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${challenge.targetDays}${stringResource(R.string.challenge_days)}${stringResource(R.string.challenge_name_suffix)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Text(
                text = dateFormat.format(Date(challenge.startTime)),
                fontSize = 11.sp,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Text(
            text = statusText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = iconColor
        )
    }
}

@Composable
private fun GiveUpDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = appColors()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text(stringResource(R.string.challenge_give_up_title), fontWeight = FontWeight.Bold) },
        text = { Text(stringResource(R.string.challenge_give_up_message)) },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.danger.copy(.12f))
                    .border(1.dp, colors.danger.copy(.25f), RoundedCornerShape(10.dp))
            ) {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(R.string.confirm), color = colors.danger, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun CreateChallengeDialog(onDismiss: () -> Unit, onCreate: (Int) -> Unit) {
    val colors = appColors()
    var days by remember { mutableFloatStateOf(30f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(stringResource(R.string.challenge_create_title), fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.challenge_target_label), color = colors.textSecondary, fontSize = 13.sp)
                    Text(
                        "${days.toInt()} 天",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.accentPrimary
                    )
                }
                Slider(
                    value = days,
                    onValueChange = { days = it },
                    valueRange = 3f..365f,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.accentPrimary,
                        activeTrackColor = colors.accentPrimary,
                        inactiveTrackColor = Color.White.copy(.08f)
                    )
                )
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.accentPrimary.copy(.12f))
                    .border(1.dp, colors.accentPrimary.copy(.25f), RoundedCornerShape(10.dp))
            ) {
                TextButton(onClick = { onCreate(days.toInt()) }) {
                    Text(stringResource(R.string.challenge_start), color = colors.accentPrimary, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val colors = appColors()
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.12.sp,
        color = colors.textMuted,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 2.dp)
    )
}
