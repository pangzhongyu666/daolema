package com.daolema.app.ui.challenge

import androidx.compose.animation.core.*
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.data.db.entity.Challenge
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChallengeScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsState()
    
    val presetTargets = listOf(3, 7, 14, 30, 60, 90, 100, 365, 999)
    var selectedTarget by remember { mutableStateOf<Int?>(7) }
    var customDays by remember { mutableStateOf("") }
    var isCustomMode by remember { mutableStateOf(false) }
    
    val finalTarget = if (isCustomMode) {
        customDays.toIntOrNull()?.takeIf { it > 0 } ?: selectedTarget ?: 7
    } else {
        selectedTarget ?: 7
    }
    
    if (uiState.showCreateDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideCreateDialog() },
            title = { 
                Text(
                    "创建新挑战",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        "选择目标天数：",
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(DesignTokens.Spacing.md))
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(160.dp),
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                    ) {
                        gridItems(presetTargets) { target ->
                            val isSelected = target == selectedTarget && !isCustomMode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                    .background(if (isSelected) colors.accentPrimary else colors.bgTertiary)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) colors.accentPrimary else colors.borderDefault,
                                        shape = RoundedCornerShape(DesignTokens.Radius.md)
                                    )
                                    .clickable { 
                                        selectedTarget = target
                                        isCustomMode = false
                                    }
                                    .padding(vertical = DesignTokens.Spacing.md),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${target}天",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else colors.textPrimary
                                )
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(DesignTokens.Spacing.lg))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (isCustomMode) colors.accentPrimary else colors.bgTertiary)
                                .border(
                                    width = 1.dp,
                                    color = if (isCustomMode) colors.accentPrimary else colors.borderDefault,
                                    shape = CircleShape
                                )
                                .clickable { 
                                    isCustomMode = !isCustomMode
                                    if (isCustomMode) selectedTarget = null
                                },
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
                            "自定义天数",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textPrimary
                        )
                    }
                    
                    if (isCustomMode) {
                        Spacer(Modifier.height(DesignTokens.Spacing.md))
                        OutlinedTextField(
                            value = customDays,
                            onValueChange = { 
                                if (it.all { c -> c.isDigit() } && it.length <= 4) {
                                    customDays = it
                                }
                            },
                            placeholder = { Text("输入天数 (1-9999)") },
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
                                Text(
                                    "天",
                                    fontSize = 14.sp,
                                    color = colors.textMuted,
                                    modifier = Modifier.padding(end = DesignTokens.Spacing.md)
                                )
                            }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.createChallenge(finalTarget) },
                    enabled = finalTarget > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentPrimary,
                        disabledContainerColor = colors.bgTertiary
                    )
                ) {
                    Text(
                        "开始挑战",
                        color = if (finalTarget > 0) Color.White else colors.textMuted
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideCreateDialog() }) {
                    Text("取消")
                }
            }
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(brush = colors.backgroundGradient)
    ) {
        CollapsibleTopBar(
            title = "挑战",
            subtitle = "突破自我，成就更好",
            isCollapsed = false,
            modifier = Modifier.statusBarsPadding()
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
            contentPadding = PaddingValues(
                start = DesignTokens.Spacing.lg,
                end = DesignTokens.Spacing.lg,
                bottom = DesignTokens.Spacing.xxl
            )
        ) {
            item { 
                if (uiState.activeChallenge != null) {
                    ActiveChallengeCard(
                        challenge = uiState.activeChallenge!!,
                        currentStreakDays = uiState.currentStreakDays,
                        onComplete = { viewModel.completeChallenge() },
                        onAbandon = { viewModel.abandonChallenge() }
                    )
                } else {
                    CreateChallengeCard(
                        onCreateClick = { viewModel.showCreateDialog() }
                    )
                }
            }
            
            if (uiState.pastChallenges.isNotEmpty()) {
                item { 
                    Text(
                        text = "历史挑战".uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.1.sp,
                        color = colors.textMuted,
                        modifier = Modifier.padding(vertical = DesignTokens.Spacing.sm)
                    )
                }
                items(
                    items = uiState.pastChallenges,
                    key = { it.id }
                ) { challenge ->
                    PastChallengeCard(challenge = challenge)
                }
            }
        }
    }
}

@Composable
private fun CreateChallengeCard(
    onCreateClick: () -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_scale"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.xl))
            .background(brush = colors.accentGradient)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onCreateClick() }
            .padding(DesignTokens.Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.xxl),
                tint = Color.White
            )
        }
        
        Spacer(Modifier.height(DesignTokens.Spacing.lg))
        
        Text(
            text = "开始新挑战",
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = (-0.5).sp
        )
        
        Spacer(Modifier.height(DesignTokens.Spacing.sm))
        
        Text(
            text = "设定目标天数，挑战自我",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.8f)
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
    
    val elapsedDays = ((System.currentTimeMillis() - challenge.startTime) / (1000 * 60 * 60 * 24)).toInt()
    val progress = (elapsedDays.toFloat() / challenge.targetDays.toFloat()).coerceIn(0f, 1f)
    val isCompleted = elapsedDays >= challenge.targetDays
    
    var showAbandonDialog by remember { mutableStateOf(false) }
    
    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            title = { Text("放弃挑战") },
            text = { Text("确定要放弃当前挑战吗？你的进度将会丢失。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAbandon()
                        showAbandonDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.danger)
                ) {
                    Text("放弃")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) {
                    Text("取消")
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
            Column {
                Text(
                    text = "进行中",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.8f),
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(DesignTokens.Spacing.xs))
                Text(
                    text = "${challenge.targetDays}天戒色",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        
        Spacer(Modifier.height(DesignTokens.Spacing.lg))
        
        Text(
            text = "已坚持 $elapsedDays 天，目标 ${challenge.targetDays} 天",
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.9f),
            lineHeight = 20.sp
        )
        
        Spacer(Modifier.height(DesignTokens.Spacing.lg))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$elapsedDays / ${challenge.targetDays} 天",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(DesignTokens.Spacing.xs))
                Text(
                    text = if (isCompleted) "恭喜完成挑战！" else "继续加油！",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(DesignTokens.Radius.full))
                    .background(Color.White.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                        .background(Color.White)
                )
            }
        }
        
        if (isCompleted) {
            Spacer(Modifier.height(DesignTokens.Spacing.lg))
            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = colors.accentPrimary
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(DesignTokens.Spacing.sm))
                Text("完成挑战", fontWeight = FontWeight.Bold)
            }
        } else {
            Spacer(Modifier.height(DesignTokens.Spacing.lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md)
            ) {
                OutlinedButton(
                    onClick = { showAbandonDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(DesignTokens.Radius.lg)
                ) {
                    Text("放弃", fontWeight = FontWeight.Medium)
                }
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
    
    val elapsedDays = if (challenge.endTime != null) {
        ((challenge.endTime!! - challenge.startTime) / (1000 * 60 * 60 * 24)).toInt()
    } else {
        ((System.currentTimeMillis() - challenge.startTime) / (1000 * 60 * 60 * 24)).toInt()
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(colors.bgSecondary)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.borderDefault.copy(alpha = 0.4f),
                        colors.borderSubtle.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(DesignTokens.Spacing.lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
                ) {
                    Text(
                        text = "${challenge.targetDays}天戒色",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        letterSpacing = 0.2.sp
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                if (challenge.isCompleted) colors.success.copy(alpha = 0.15f) 
                                else colors.danger.copy(alpha = 0.15f), 
                                RoundedCornerShape(DesignTokens.Radius.xs)
                            )
                            .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.xs)
                    ) {
                        Text(
                            text = if (challenge.isCompleted) "已完成" else "已放弃",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (challenge.isCompleted) colors.success else colors.danger
                        )
                    }
                }
                Spacer(Modifier.height(DesignTokens.Spacing.sm))
                Text(
                    text = "$startDate - $endDate · 坚持 $elapsedDays 天",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = colors.textSecondary,
                    lineHeight = 18.sp
                )
            }
            
            Icon(
                imageVector = if (challenge.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.xl),
                tint = if (challenge.isCompleted) colors.success else colors.danger
            )
        }
    }
}
