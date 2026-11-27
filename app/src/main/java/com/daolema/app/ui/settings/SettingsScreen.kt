package com.daolema.app.ui.settings

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daolema.app.BuildConfig
import com.daolema.app.security.BiometricHelper
import com.daolema.app.ui.components.AppDivider
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.settings.components.*
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

enum class PinDialogMode { SET, VERIFY }

@Composable
fun SettingsScreen(
    innerPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val colors = appColors()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36 }
    }

    var showClearConfirm by remember { mutableStateOf(false) }
    var showExportFormatDialog by remember { mutableStateOf(false) }
    var showExportResult by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showVerifyPinDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showTimeoutDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showStealthDialog by remember { mutableStateOf(false) }
    var showWidgetTitleDialog by remember { mutableStateOf(false) }
    var showTagManageDialog by remember { mutableStateOf(false) }
    var biometricMessage by remember { mutableStateOf<String?>(null) }
    var pinDialogMode by remember { mutableStateOf(PinDialogMode.SET) }
    val activity = LocalActivity.current as? FragmentActivity

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportData(it, "json") }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { viewModel.exportData(it, "csv") }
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
        ClearDataDialog(
            onDismiss = { showClearConfirm = false },
            onConfirm = {
                viewModel.clearAllData()
                showClearConfirm = false
            },
            isClearing = uiState.isClearing
        )
    }

    if (showExportFormatDialog) {
        ExportFormatDialog(
            onDismiss = { showExportFormatDialog = false },
            onConfirm = { format ->
                showExportFormatDialog = false
                val stamp = System.currentTimeMillis()
                if (format == "csv") {
                    exportCsvLauncher.launch("daolema_records_$stamp.csv")
                } else {
                    exportJsonLauncher.launch("daolema_backup_$stamp.json")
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

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = uiState.darkMode,
            onDismiss = { showThemeDialog = false },
            onConfirm = { mode ->
                viewModel.setDarkMode(mode)
                showThemeDialog = false
            }
        )
    }

    if (showTimeoutDialog) {
        AutoLockTimeoutDialog(
            currentTimeout = uiState.autoLockTimeout,
            onDismiss = { showTimeoutDialog = false },
            onConfirm = { seconds ->
                viewModel.setAutoLockTimeout(seconds)
                showTimeoutDialog = false
            }
        )
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }

    if (showStealthDialog) {
        StealthPresetDialog(
            currentPreset = uiState.stealthPreset,
            onDismiss = { showStealthDialog = false },
            onConfirm = { preset ->
                viewModel.setStealthPreset(preset)
                showStealthDialog = false
            }
        )
    }

    if (showWidgetTitleDialog) {
        WidgetTitleDialog(
            currentTitle = uiState.widgetTitle,
            onDismiss = { showWidgetTitleDialog = false },
            onConfirm = { newTitle ->
                viewModel.setWidgetTitle(newTitle)
                showWidgetTitleDialog = false
            }
        )
    }

    if (showTagManageDialog) {
        TagManageDialog(
            tags = uiState.customTags,
            onAddTag = viewModel::addCustomTag,
            onRemoveTag = viewModel::removeCustomTag,
            onResetDefault = viewModel::resetDefaultTags,
            onDismiss = { showTagManageDialog = false }
        )
    }

    if (biometricMessage != null) {
        AlertDialog(
            onDismissRequest = { biometricMessage = null },
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("无法启用生物识别", fontWeight = FontWeight.Bold) },
            text = { Text(biometricMessage ?: "") },
            confirmButton = {
                TextButton(onClick = { biometricMessage = null }) {
                    Text("知道了", color = colors.accentPrimary)
                }
            },
            shape = RoundedCornerShape(DesignTokens.Radius.xl)
        )
    }

    if (showProfileDialog) {
        ProfileEditDialog(
            currentNickname = uiState.userNickname,
            onDismiss = { showProfileDialog = false },
            onNicknameChange = viewModel::setUserNickname,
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
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("操作提示", fontWeight = FontWeight.Bold) },
            text = { Text(showExportResult ?: "") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExportResult = null
                        viewModel.clearExportResult()
                        viewModel.clearImportResult()
                    }
                ) {
                    Text("确定", color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
                }
            },
            shape = RoundedCornerShape(DesignTokens.Radius.xl)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = colors.backgroundGradient)
            .padding(innerPadding)
    ) {
        CollapsibleTopBar(
            title = "设置",
            subtitle = "隐私与偏好",
            isCollapsed = isScrolled,
            modifier = Modifier.statusBarsPadding()
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = DesignTokens.Spacing.xxl)
        ) {
            item(key = "profile") {
                ProfileSection(
                    nickname = uiState.userNickname,
                    onClick = { showProfileDialog = true }
                )
            }

            item(key = "appearance") {
                SettingsSection(title = "外观") {
                    SettingsClickableItem(
                        icon = Icons.Rounded.DarkMode,
                        title = "主题",
                        subtitle = when (uiState.darkMode) {
                            "dark" -> "松烟墨"
                            "light" -> "宣纸暖白"
                            else -> "跟随系统"
                        },
                        onClick = { showThemeDialog = true }
                    )
                    AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsClickableItem(
                        icon = Icons.Rounded.LocalOffer,
                        title = "场景标签",
                        subtitle = "共 ${uiState.customTags.size} 个",
                        onClick = { showTagManageDialog = true }
                    )
                    AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsClickableItem(
                        icon = Icons.Rounded.Widgets,
                        title = "桌面小组件",
                        subtitle = "标题：${uiState.widgetTitle}",
                        onClick = { showWidgetTitleDialog = true }
                    )
                }
            }

            item(key = "security") {
                SettingsSection(title = "隐私与安全") {
                    SettingsClickableItem(
                        icon = Icons.Rounded.VisibilityOff,
                        title = "应用伪装",
                        subtitle = if (uiState.stealthPreset.isDisguised) {
                            uiState.stealthPreset.displayTitle
                        } else {
                            "默认"
                        },
                        onClick = { showStealthDialog = true }
                    )
                    AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleItem(
                        icon = Icons.Rounded.PhonelinkLock,
                        title = "防截屏与后台隐身",
                        subtitle = "禁止截屏，遮挡多任务预览",
                        checked = uiState.isScreenSecureEnabled,
                        onCheckedChange = viewModel::setScreenSecureEnabled
                    )
                    AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleItem(
                        icon = Icons.Rounded.Lock,
                        title = "应用锁",
                        subtitle = if (uiState.isAppLockEnabled) "已开启" else "未开启",
                        checked = uiState.isAppLockEnabled,
                        onCheckedChange = { enable ->
                            if (enable) {
                                pinDialogMode = PinDialogMode.SET
                                showPinDialog = true
                            } else {
                                showVerifyPinDialog = true
                            }
                        }
                    )

                    if (uiState.isAppLockEnabled) {
                        AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsClickableItem(
                            icon = Icons.Rounded.Pin,
                            title = "修改 PIN 码",
                            subtitle = "4–6 位数字",
                            onClick = {
                                pinDialogMode = PinDialogMode.SET
                                showPinDialog = true
                            }
                        )
                        AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsClickableItem(
                            icon = Icons.Rounded.Timer,
                            title = "自动锁定",
                            subtitle = when (uiState.autoLockTimeout) {
                                0 -> "立即"
                                30 -> "30 秒后"
                                60 -> "1 分钟后"
                                300 -> "5 分钟后"
                                else -> "${uiState.autoLockTimeout} 秒后"
                            },
                            onClick = { showTimeoutDialog = true }
                        )
                        AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsToggleItem(
                            icon = Icons.Rounded.Fingerprint,
                            title = "生物识别",
                            subtitle = "指纹或面容解锁",
                            checked = uiState.biometricEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    if (activity == null) {
                                        biometricMessage = "暂不支持调起生物识别。"
                                    } else {
                                        when (BiometricHelper.biometricAvailability(activity)) {
                                            BiometricManager.BIOMETRIC_SUCCESS -> viewModel.setBiometricEnabled(true)
                                            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                                                biometricMessage = "尚未录入指纹或面容，请先在系统「设置 → 密码与安全」中录入。"
                                            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                                                biometricMessage = "设备不支持生物识别。"
                                            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                                                biometricMessage = "生物识别暂不可用，请稍后重试。"
                                            else ->
                                                biometricMessage = "生物识别不可用，请检查系统设置。"
                                        }
                                    }
                                } else {
                                    viewModel.setBiometricEnabled(false)
                                }
                            }
                        )
                    }
                }
            }

            item(key = "data") {
                SettingsSection(title = "数据") {
                    SettingsClickableItem(
                        icon = Icons.Rounded.UploadFile,
                        title = "导出备份",
                        subtitle = "JSON / CSV",
                        onClick = { showExportFormatDialog = true }
                    )
                    AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsClickableItem(
                        icon = Icons.Rounded.Download,
                        title = "导入数据",
                        subtitle = "从 JSON / CSV 恢复",
                        onClick = { importLauncher.launch(arrayOf("*/*")) }
                    )
                    AppDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsClickableItem(
                        icon = Icons.Rounded.DeleteOutline,
                        title = "清除数据",
                        subtitle = "清空本地加密库",
                        isDestructive = true,
                        onClick = { showClearConfirm = true }
                    )
                }
            }

            item(key = "about") {
                SettingsSection(title = "关于") {
                    SettingsClickableItem(
                        icon = Icons.Rounded.Info,
                        title = "关于",
                        subtitle = "v${BuildConfig.VERSION_NAME} · 本地加密",
                        onClick = { showAboutDialog = true }
                    )
                }
            }

            item(key = "footer") {
                Spacer(Modifier.height(DesignTokens.Spacing.sm))
                AppVersionFooter()
            }
        }
    }
}

@Composable
private fun ProfileSection(
    nickname: String,
    onClick: () -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = AppMotion.snappySpring(),
        label = "profile_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg)
            .padding(bottom = DesignTokens.Spacing.md)
            .scale(scale)
            .clip(RoundedCornerShape(DesignTokens.Radius.xl))
            .background(colors.bgSecondary)
            .border(1.dp, colors.borderDefault, RoundedCornerShape(DesignTokens.Radius.xl))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(brush = colors.primaryGradient),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nickname.trim().take(1).ifEmpty { "我" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.md))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nickname,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "修改昵称",
                fontSize = 12.sp,
                color = colors.textMuted
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = colors.textMuted
        )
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
    var step by remember { mutableIntStateOf(1) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(
                text = when {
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
                    text = when {
                        mode == PinDialogMode.VERIFY -> "输入 PIN 码以关闭应用锁"
                        step == 1 -> "输入 4–6 位数字"
                        else -> "再次输入确认"
                    },
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error ?: "", fontSize = 12.sp, color = colors.danger)
                }
                Spacer(Modifier.height(DesignTokens.Spacing.md))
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
                    placeholder = { Text("输入 4–6 位数字") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.borderDefault,
                        cursorColor = colors.accentPrimary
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
                                error = "PIN 码不正确"
                                pin = ""
                            }
                        }
                        step == 1 && pin.length >= 4 -> step = 2
                        step == 2 && confirmPin == pin -> onConfirm(pin)
                        else -> error = "两次输入不一致"
                    }
                },
                enabled = when {
                    mode == PinDialogMode.VERIFY -> pin.length >= 4
                    step == 1 -> pin.length >= 4
                    else -> confirmPin.length >= 4
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            ) {
                Text(
                    when {
                        mode == PinDialogMode.VERIFY -> "验证"
                        step == 1 -> "下一步"
                        else -> "完成"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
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
    var nickname by remember(currentNickname) { mutableStateOf(currentNickname) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text("修改昵称", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(brush = colors.primaryGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nickname.trim().take(1).ifEmpty { "我" },
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(Modifier.height(DesignTokens.Spacing.lg))
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { if (it.length <= 20) nickname = it },
                    label = { Text("昵称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DesignTokens.Radius.md),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.accentPrimary,
                        unfocusedBorderColor = colors.borderDefault,
                        cursorColor = colors.accentPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nickname.isNotBlank()) onNicknameChange(nickname)
                    onConfirm()
                },
                enabled = nickname.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            ) {
                Text("保存", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@Composable
private fun AppVersionFooter() {
    val colors = appColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = DesignTokens.Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "导了吗 · v${BuildConfig.VERSION_NAME}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMuted
        )
    }
}
