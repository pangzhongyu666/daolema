package com.daolema.app.ui.challenge

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeScreen(viewModel: ChallengeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.showCreateDialog) {
        CreateChallengeDialog(
            onDismiss = viewModel::hideCreateDialog,
            onCreate = viewModel::createChallenge
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("🎯 挑战模式") })
        },
        floatingActionButton = {
            if (uiState.activeChallenge == null) {
                FloatingActionButton(onClick = viewModel::showCreateDialog) {
                    Text("➕")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Active challenge
            uiState.activeChallenge?.let { challenge ->
                item {
                    ActiveChallengeCard(
                        challenge = challenge,
                        streakDays = uiState.currentStreakDays,
                        onComplete = viewModel::completeChallenge,
                        onAbandon = viewModel::abandonChallenge
                    )
                }
            }

            if (uiState.activeChallenge == null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(32.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🏁", style = MaterialTheme.typography.displayLarge)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "设置一个禁欲挑战目标",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "比如 7 天、14 天、或者 30 天",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(7, 14, 30, 90).forEach { days ->
                                    OutlinedButton(onClick = { viewModel.createChallenge(days) }) {
                                        Text("${days}天")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Past challenges
            if (uiState.pastChallenges.isNotEmpty()) {
                item {
                    Text(
                        "📜 历史挑战",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(uiState.pastChallenges) { challenge ->
                    PastChallengeItem(challenge = challenge)
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ActiveChallengeCard(
    challenge: com.daolema.app.data.db.entity.Challenge,
    streakDays: Int,
    onComplete: () -> Unit,
    onAbandon: () -> Unit
) {
    val progress = (streakDays.toFloat() / challenge.targetDays).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(600),
        label = "progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("进行中的挑战", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Text(
                "Day $streakDays / ${challenge.targetDays}",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text("${(progress * 100).toInt()}% 完成",
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (streakDays >= challenge.targetDays) {
                    Button(onClick = onComplete) { Text("🎉 完成挑战") }
                }
                TextButton(
                    onClick = onAbandon,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("放弃") }
            }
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
