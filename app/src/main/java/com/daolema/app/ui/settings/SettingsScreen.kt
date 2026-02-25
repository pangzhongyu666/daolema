package com.daolema.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.settings.components.*
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.*

enum class PinDialogMode { SET, VERIFY }

@Composable
fun SettingsScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    var showClearConfirm by remember { mutableStateOf(false) }
    var showExportResult by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showVerifyPinDialog by remember { mutableStateOf(false) }
    var pinDialogMode by remember { mutableStateOf(PinDialogMode.SET) }
    
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportData(it, "json") }
    }
    
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importData(it) }
    }
    
    LaunchedEffect(uiState.exportResult, uiState.importResult) {
        showExportResult = uiState.exportResult ?: uiState.importResult
    }
    
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("清除所有数据") },
            text = { 
                Text("确定要清除所有数据吗？此操作无法撤销，包括所有记录、连续天数、成就和挑战数据都将被删除。") 
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllData()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.danger)
                ) {
                    Text("清除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
    
    if (showPinDialog) {
        PinCodeDialog(
            currentPin = "",
            mode = pinDialogMode,
            onDismiss = { showPinDialog = false },
            onConfirm = { pin ->
                if (pinDialogMode == PinDialogMode.SET) {
                    viewModel.setPinCode(pin)
                    viewModel.setAppLockEnabled(true)
                }
                showPinDialog = false
            }
        )
    }
    
    if (showVerifyPinDialog) {
        PinCodeDialog(
            currentPin = uiState.pinCode ?: "",
            mode = PinDialogMode.VERIFY,
            onDismiss = { showVerifyPinDialog = false },
            onConfirm = {
                viewModel.setAppLockEnabled(false)
                showVerifyPinDialog = false
            }
        )
    }
    
    if (showProfileDialog) {
        ProfileEditDialog(
            currentNickname = uiState.userNickname,
            onDismiss = { showProfileDialog = false },
            onNicknameChange = { viewModel.setUserNickname(it) },
            onConfirm = { showProfileDialog = false }
        )
    }
    
    if (showExportResult != null) {
        AlertDialog(
            onDismissRequest = { 
                showExportResult = null
                viewModel.clearExportResult()
                viewModel.clearImportResult()
            },
            title = { Text("操作结果") },
            text = { Text(showExportResult ?: "") },
            confirmButton = {
                TextButton(onClick = { 
                    showExportResult = null
                    viewModel.clearExportResult()
                    viewModel.clearImportResult()
                }) {
                    Text("确定")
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
            title = "设置",
            subtitle = "个性化你的体验",
            isCollapsed = false,
            modifier = Modifier.statusBarsPadding()
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
            contentPadding = PaddingValues(bottom = DesignTokens.Spacing.xxl)
        ) {
            item { 
                ProfileSection(
                    nickname = uiState.userNickname,
                    avatarUri = uiState.userAvatarUri,
                    onClick = { showProfileDialog = true }
                ) 
            }
            
            item { SettingsSection(title = "通知") {
                SettingsToggleItem(
                    icon = Icons.Rounded.Notifications,
                    title = "连续天数提醒",
                    subtitle = "连续3天以上时每天早上8点提醒",
                    checked = uiState.streakNotificationEnabled,
                    onCheckedChange = { viewModel.setStreakNotificationEnabled(it) }
                )
                HorizontalDivider(color = colors.borderDefault.copy(alpha = 0.3f))
                SettingsClickableItem(
                    icon = Icons.Rounded.NotificationImportant,
                    title = "测试通知",
                    subtitle = "点击发送测试通知",
                    onClick = { viewModel.sendTestNotification() }
                )
            }}
            
            item { SettingsSection(title = "外观") {
                SettingsClickableItem(
                    icon = Icons.Rounded.DarkMode,
                    title = "主题",
                    subtitle = when(uiState.darkMode) {
                        "dark" -> "始终深色"
                        "light" -> "始终浅色"
                        else -> "跟随系统"
                    },
                    onClick = {
                        val newMode = when(uiState.darkMode) {
                            "dark" -> "light"
                            "light" -> "system"
                            else -> "dark"
                        }
                        viewModel.setDarkMode(newMode)
                    }
                )
            }}
            
            item { SettingsSection(title = "云端备份") {
                SettingsClickableItem(
                    icon = Icons.Rounded.Cloud,
                    title = "云端备份",
                    subtitle = "功能开发中，敬请期待",
                    onClick = { }
                )
            }}
            
            item { SettingsSection(title = "本地数据管理") {
                SettingsClickableItem(
                    icon = Icons.Rounded.CloudUpload,
                    title = "导出数据",
                    subtitle = "导出为JSON文件",
                    onClick = { 
                        val fileName = "daolema_backup_${System.currentTimeMillis()}.json"
                        exportLauncher.launch(fileName)
                    }
                )
                HorizontalDivider(color = colors.borderDefault.copy(alpha = 0.3f))
                SettingsClickableItem(
                    icon = Icons.Rounded.CloudDownload,
                    title = "导入数据",
                    subtitle = "从文件恢复数据",
                    onClick = { 
                        importLauncher.launch(arrayOf("*/*"))
                    }
                )
                HorizontalDivider(color = colors.borderDefault.copy(alpha = 0.3f))
                SettingsClickableItem(
                    icon = Icons.Rounded.Delete,
                    title = "清除数据",
                    subtitle = "删除所有本地数据",
                    isDestructive = true,
                    onClick = { showClearConfirm = true }
                )
            }}
            
            item { SettingsSection(title = "关于") {
                SettingsClickableItem(
                    icon = Icons.Rounded.Info,
                    title = "版本信息",
                    subtitle = "v1.0.0",
                    onClick = { }
                )
            }}
            
            item { 
                Spacer(Modifier.height(DesignTokens.Spacing.lg))
                AppVersionFooter() 
            }
        }
    }
}

@Composable
private fun ProfileSection(
    nickname: String,
    avatarUri: String?,
    onClick: () -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "profile_scale"
    )
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg)
            .padding(bottom = DesignTokens.Spacing.md)
    ) {
        Text(
            text = "个人资料".uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp,
            color = colors.textMuted,
            modifier = Modifier.padding(horizontal = DesignTokens.Spacing.xs, vertical = DesignTokens.Spacing.sm)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale)
                .clip(RoundedCornerShape(DesignTokens.Radius.xl))
                .background(colors.bgSecondary)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.borderDefault.copy(alpha = 0.4f),
                            colors.borderSubtle.copy(alpha = 0.2f)
                        )
                    ),
                    shape = RoundedCornerShape(DesignTokens.Radius.xl)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) { onClick() }
                .padding(DesignTokens.Spacing.xl),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(brush = colors.accentGradient),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nickname.take(1),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
            
            Spacer(Modifier.width(DesignTokens.Spacing.lg))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nickname,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = 0.2.sp
                )
                Spacer(Modifier.height(DesignTokens.Spacing.xs))
            }
            
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.md),
                tint = colors.textMuted
            )
        }
    }
}

@Composable
private fun PinCodeDialog(
    currentPin: String,
    mode: PinDialogMode,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = appColors()
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(1) }
    var error by remember { mutableStateOf<String?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                when {
                    mode == PinDialogMode.VERIFY -> "验证 PIN 码"
                    step == 1 -> "设置 PIN 码"
                    else -> "确认 PIN 码"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    when {
                        mode == PinDialogMode.VERIFY -> "请输入 PIN 码以关闭应用锁"
                        step == 1 -> "请输入 4-6 位数字 PIN 码"
                        else -> "请再次输入 PIN 码确认"
                    },
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )
                if (error != null) {
                    Spacer(Modifier.height(DesignTokens.Spacing.sm))
                    Text(error ?: "", fontSize = 12.sp, color = colors.danger)
                }
                Spacer(Modifier.height(DesignTokens.Spacing.lg))
                OutlinedTextField(
                    value = when {
                        mode == PinDialogMode.VERIFY -> pin
                        step == 1 -> pin
                        else -> confirmPin
                    },
                    onValueChange = { 
                        if (it.all { c -> c.isDigit() } && it.length <= 6) {
                            error = null
                            if (mode == PinDialogMode.VERIFY) pin = it
                            else if (step == 1) pin = it else confirmPin = it
                        }
                    },
                    placeholder = { Text("输入 PIN 码") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.borderDefault
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        mode == PinDialogMode.VERIFY -> {
                            if (pin == currentPin) {
                                onConfirm(pin)
                            } else {
                                error = "PIN 码错误"
                                pin = ""
                            }
                        }
                        step == 1 && pin.length >= 4 -> {
                            step = 2
                        }
                        step == 2 && confirmPin == pin -> {
                            onConfirm(pin)
                        }
                    }
                },
                enabled = when {
                    mode == PinDialogMode.VERIFY -> pin.length >= 4
                    step == 1 -> pin.length >= 4
                    else -> confirmPin == pin
                }
            ) {
                Text(
                    when {
                        mode == PinDialogMode.VERIFY -> "验证"
                        step == 1 -> "下一步"
                        else -> "确认"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun ProfileEditDialog(
    currentNickname: String,
    onDismiss: () -> Unit,
    onNicknameChange: (String) -> Unit,
    onConfirm: () -> Unit
) {
    val colors = appColors()
    var nickname by remember { mutableStateOf(currentNickname) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑个人资料", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(brush = colors.accentGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nickname.take(1),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(DesignTokens.Spacing.lg))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { 
                        if (it.length <= 20) nickname = it
                    },
                    label = { Text("昵称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.borderDefault
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onNicknameChange(nickname)
                    onConfirm()
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

@Composable
private fun AppVersionFooter() {
    val colors = appColors()
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "导了吗",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textSecondary
        )
        Spacer(Modifier.height(DesignTokens.Spacing.xs))
        Text(
            text = "Version 1.0.0",
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = colors.textMuted
        )
    }
}
