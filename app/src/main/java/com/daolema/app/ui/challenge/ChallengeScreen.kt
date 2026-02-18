package com.daolema.app.ui.challenge

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.ui.home.components.ChallengeBanner
import com.daolema.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(viewModel: ChallengeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var showGiveUpDialog by remember { mutableStateOf(false) }

    if (uiState.showCreateDialog) {
        CreateChallengeDialog(
            onDismiss = viewModel::hideCreateDialog,
            onCreate = viewModel::createChallenge
        )
    }
    
    if (showGiveUpDialog) {
        AlertDialog(
            onDismissRequest = { showGiveUpDialog = false },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(stringResource(R.string.challenge_give_up_title)) },
            text = { Text(stringResource(R.string.challenge_give_up_message)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.abandonChallenge()
                        showGiveUpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedAccent)
                ) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showGiveUpDialog = false }) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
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
                    windowInsets = WindowInsets(0.dp),    // 去掉默认边距
                    title = {
                        Text(
                            "开始戒色",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = TextPrimary
                    ),
                )
            },
            floatingActionButton = {
                if (uiState.activeChallenge == null) {
                    FloatingActionButton(
                        onClick = viewModel::showCreateDialog,
                        containerColor = RoyalPurple,
                        contentColor = TextPrimary
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "创建挑战")
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Active Challenge
                item {
                    if (uiState.activeChallenge != null) {
                        ChallengeBanner(
                            challenge = uiState.activeChallenge!!,
                            streakDays = uiState.currentStreakDays
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = { showGiveUpDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = RedAccent
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, RedAccent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(stringResource(R.string.challenge_give_up), fontWeight = FontWeight.SemiBold)
                        }

                        if (uiState.currentStreakDays >= (uiState.activeChallenge?.targetDays ?: 999)) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = viewModel::completeChallenge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SuccessGreen
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("🏆 领取奖励", fontWeight = FontWeight.Bold)
                            }
                        }

                    } else {
                        // 创建挑战卡片
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                SurfaceElevated.copy(alpha = 0.8f),
                                                SurfaceDark.copy(alpha = 0.9f)
                                            )
                                        )
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "🚀",
                                        fontSize = 48.sp
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        stringResource(R.string.challenge_create_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "选择一个挑战目标，开始你的旅程",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(24.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        QuickChallengeButton(7, stringResource(R.string.challenge_days), CyberPink) { viewModel.createChallenge(7) }
                                        QuickChallengeButton(30, stringResource(R.string.challenge_days), RoyalPurple) { viewModel.createChallenge(30) }
                                        QuickChallengeButton(90, stringResource(R.string.challenge_days), NeonCyan) { viewModel.createChallenge(90) }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    TextButton(onClick = viewModel::showCreateDialog) {
                                        Text(
                                            stringResource(R.string.challenge_create_custom),
                                            color = AccentGradientStart
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Past Challenges
                if (uiState.pastChallenges.isNotEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.challenge_past),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    items(uiState.pastChallenges) { challenge ->
                        PastChallengeItem(challenge)
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun QuickChallengeButton(days: Int, unit: String, accentColor: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accentColor.copy(alpha = 0.2f),
            contentColor = accentColor
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$days",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                unit,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun PastChallengeItem(challenge: com.daolema.app.data.db.entity.Challenge) {
    val dateFormat = SimpleDateFormat("MM/dd", Locale.getDefault())
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "${challenge.targetDays}天挑战",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    dateFormat.format(Date(challenge.startTime)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
            Text(
                if (challenge.isCompleted) "✅ 完成" else "❌ 未完成",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateChallengeDialog(
    onDismiss: () -> Unit,
    onCreate: (Int) -> Unit
) {
    var days by remember { mutableFloatStateOf(14f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("创建挑战") },
        text = {
            Column {
                Text("选择目标天数：${days.toInt()} 天")
                Slider(
                    value = days,
                    onValueChange = { days = it },
                    valueRange = 3f..365f,
                    steps = 0
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(days.toInt()) }) {
                Text("开始挑战 🔥")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
