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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.daolema.app.R
import com.daolema.app.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    // Export CSV Launcher
    val csvLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { viewModel.exportCsv(it) }
    }

    // Export JSON Launcher
    val jsonLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportJson(it) }
    }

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
            TopAppBar(title = { Text("设置") },
                windowInsets = WindowInsets(0.dp),    // 去掉默认边距
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Appearance section
            item {
                SettingSectionHeader(stringResource(R.string.settings_theme_title))
            }
            item { HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

            // Data section
            item {
                SettingSectionHeader(stringResource(R.string.settings_export_title))
            }
            
            item {
                ClickableItem(
                    icon = Icons.Rounded.FileOpen,
                    title = stringResource(R.string.settings_export_csv),
                    subtitle = "Excel 可读格式",
                    onClick = { 
                        csvLauncher.launch("daolema_export_${System.currentTimeMillis()}.csv")
                    }
                )
            }

            item {
                ClickableItem(
                    icon = Icons.Rounded.Code,
                    title = stringResource(R.string.settings_export_json),
                    subtitle = "完整数据备份",
                    onClick = { 
                        jsonLauncher.launch("daolema_backup_${System.currentTimeMillis()}.json")
                    }
                )
            }
            item { HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

            // About section
            item {
                SettingSectionHeader(stringResource(R.string.settings_about))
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
                    subtitle = "本地存储，无网络权限",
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
