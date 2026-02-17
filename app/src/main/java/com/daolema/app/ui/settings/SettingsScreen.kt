package com.daolema.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    // Export success snackbar
    uiState.exportResult?.let { result ->
        LaunchedEffect(result) {
            // Auto-clear after a moment
            kotlinx.coroutines.delay(3000)
            viewModel.clearExportResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("⚙️ 设置") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Security section
            item {
                SettingSectionHeader("🔒 安全")
            }
            item {
                SwitchItem(
                    icon = Icons.Rounded.Fingerprint,
                    title = "App 锁",
                    subtitle = "启用生物识别/PIN 解锁",
                    checked = uiState.isAppLockEnabled,
                    onCheckedChange = viewModel::setAppLock
                )
            }
            item {
                SwitchItem(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "隐身模式",
                    subtitle = "更换应用图标和名称",
                    checked = uiState.isStealthMode,
                    onCheckedChange = viewModel::setStealthMode
                )
            }
            item { HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

            // Appearance section
            item {
                SettingSectionHeader("🎨 外观")
            }
            item {
                SwitchItem(
                    icon = Icons.Rounded.Palette,
                    title = "动态取色",
                    subtitle = "跟随壁纸颜色",
                    checked = uiState.isDynamicColor,
                    onCheckedChange = viewModel::setDynamicColor
                )
            }
            item { HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

            // Data section
            item {
                SettingSectionHeader("📦 数据管理")
            }
            item {
                ClickableItem(
                    icon = Icons.Rounded.FileOpen,
                    title = "导出 CSV",
                    subtitle = "将记录导出为表格文件",
                    onClick = { viewModel.exportCsv() }
                )
            }
            item {
                ClickableItem(
                    icon = Icons.Rounded.Code,
                    title = "导出 JSON",
                    subtitle = "包含全部数据的备份",
                    onClick = { viewModel.exportJson() }
                )
            }
            item { HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

            // About section
            item {
                SettingSectionHeader("ℹ️ 关于")
            }
            item {
                ClickableItem(
                    icon = Icons.Rounded.Info,
                    title = "版本",
                    subtitle = "1.0.0",
                    onClick = {}
                )
            }
            item {
                ClickableItem(
                    icon = Icons.Rounded.Security,
                    title = "隐私政策",
                    subtitle = "所有数据离线存储，零网络请求",
                    onClick = {}
                )
            }

            // Export result banner
            uiState.exportResult?.let { result ->
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            result,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun SettingSectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

@Composable
private fun SwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}
