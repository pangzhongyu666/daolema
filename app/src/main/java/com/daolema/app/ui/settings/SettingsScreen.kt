package com.daolema.app.ui.settings

import android.app.Activity
import android.content.Intent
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.ui.components.CollapsibleTopBar
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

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
            verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.md),
            contentPadding = PaddingValues(
                start = DesignTokens.Spacing.lg,
                end = DesignTokens.Spacing.lg,
                bottom = DesignTokens.Spacing.xxl
            )
        ) {
            item { ProfileSection() }
            
            item { SettingsSection(title = "通知设置") {
                SettingItem(
                    icon = Icons.Rounded.Notifications,
                    title = "每日摘要",
                    subtitle = "每日记录提醒",
                    trailing = { 
                        TrailingToggle(
                            checked = uiState.isDailySummaryEnabled, 
                            onCheckedChange = { viewModel.setDailySummaryEnabled(it) }
                        ) 
                    }
                )
                SettingItem(
                    icon = Icons.Rounded.Warning,
                    title = "目标警告",
                    subtitle = "接近目标时提醒",
                    trailing = { 
                        TrailingToggle(
                            checked = uiState.isGoalWarningEnabled,
                            onCheckedChange = { viewModel.setGoalWarningEnabled(it) }
                        ) 
                    }
                )
                SettingItem(
                    icon = Icons.Rounded.PriorityHigh,
                    title = "风险提醒",
                    subtitle = "高风险时段提醒",
                    trailing = { 
                        TrailingToggle(
                            checked = uiState.isRiskAlertEnabled,
                            onCheckedChange = { viewModel.setRiskAlertEnabled(it) }
                        ) 
                    }
                )
            }}
            
            item { SettingsSection(title = "外观") {
                SettingItem(
                    icon = Icons.Rounded.DarkMode,
                    title = "主题",
                    subtitle = when(uiState.darkMode) {
                        "dark" -> "始终深色"
                        "light" -> "始终浅色"
                        else -> "跟随系统"
                    },
                    trailing = { TrailingChevron() },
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
            
            item { SettingsSection(title = "数据管理") {
                SettingItem(
                    icon = Icons.Rounded.CloudUpload,
                    title = "导出数据",
                    subtitle = "导出为JSON文件",
                    trailing = { TrailingChevron() },
                    onClick = { 
                        val fileName = "daolema_backup_${System.currentTimeMillis()}.json"
                        exportLauncher.launch(fileName)
                    }
                )
                SettingItem(
                    icon = Icons.Rounded.CloudDownload,
                    title = "导入数据",
                    subtitle = "从文件恢复数据",
                    trailing = { TrailingChevron() },
                    onClick = { 
                        importLauncher.launch(arrayOf("application/json", "text/csv", "*/*"))
                    }
                )
                SettingItem(
                    icon = Icons.Rounded.Delete,
                    title = "清除数据",
                    subtitle = "删除所有本地数据",
                    trailing = { TrailingChevron() },
                    isDestructive = true,
                    onClick = { showClearConfirm = true }
                )
            }}
            
            item { SettingsSection(title = "关于") {
                SettingItem(
                    icon = Icons.Rounded.Info,
                    title = "版本信息",
                    subtitle = "v1.0.0",
                    trailing = { TrailingChevron() }
                )
                SettingItem(
                    icon = Icons.Rounded.Code,
                    title = "开源许可",
                    subtitle = "查看开源项目",
                    trailing = { TrailingChevron() }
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
private fun ProfileSection() {
    val colors = appColors()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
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
            .padding(DesignTokens.Spacing.xxl)
    ) {
        Row(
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
                    text = "D",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
            
            Spacer(Modifier.width(DesignTokens.Spacing.lg))
            
            Column {
                Text(
                    text = "导了吗用户",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    letterSpacing = 0.2.sp
                )
                Spacer(Modifier.height(DesignTokens.Spacing.xs))
                Text(
                    text = "坚持每一天",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = appColors()
    
    Column {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp,
            color = colors.textMuted,
            modifier = Modifier.padding(vertical = DesignTokens.Spacing.sm)
        )
        
        Column(
            modifier = Modifier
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
                ),
            content = content
        )
    }
}

@Composable
private fun SettingItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
    isDestructive: Boolean = false,
    onClick: () -> Unit = {}
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "item_scale"
    )
    
    val iconColor = when {
        isDestructive -> colors.danger
        else -> colors.accentPrimary
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(DesignTokens.Spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.sm),
                tint = iconColor
            )
        }
        
        Spacer(Modifier.width(DesignTokens.Spacing.lg))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDestructive) colors.danger else colors.textPrimary,
                letterSpacing = 0.2.sp
            )
            Spacer(Modifier.height(DesignTokens.Spacing.xs))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = colors.textMuted
            )
        }
        
        trailing()
    }
}

@Composable
private fun TrailingChevron() {
    val colors = appColors()
    Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        modifier = Modifier.size(DesignTokens.IconSize.sm),
        tint = colors.textMuted
    )
}

@Composable
private fun TrailingToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = appColors()
    
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = colors.accentPrimary,
            uncheckedThumbColor = colors.textMuted,
            uncheckedTrackColor = colors.bgTertiary
        )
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
        Spacer(Modifier.height(DesignTokens.Spacing.xxl))
        Text(
            text = "Made with ❤️",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMuted.copy(alpha = 0.6f)
        )
    }
}
