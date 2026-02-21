package com.daolema.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daolema.app.R
import com.daolema.app.ui.settings.components.*
import com.daolema.app.ui.theme.appColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = appColors()

    var showAboutDialog by remember { mutableStateOf(false) }
    var showExportFormatDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var selectedExportFormat by remember { mutableStateOf("json") }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        uri?.let { viewModel.exportData(it, selectedExportFormat) }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.importData(it) }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.exportResult) {
        uiState.exportResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearExportResult()
        }
    }

    LaunchedEffect(uiState.importResult) {
        uiState.importResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearImportResult()
        }
    }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }

    if (showExportFormatDialog) {
        ExportFormatDialog(
            onDismiss = { showExportFormatDialog = false },
            onConfirm = { format ->
                selectedExportFormat = format
                val extension = if (format == "csv") "csv" else "json"
                val fileName = "daolema_export_${System.currentTimeMillis()}.$extension"
                exportLauncher.launch(fileName)
                showExportFormatDialog = false
            }
        )
    }

    if (showClearDialog) {
        ClearDataDialog(
            onDismiss = { showClearDialog = false },
            onConfirm = {
                viewModel.clearAllData()
                showClearDialog = false
            },
            isClearing = uiState.isClearing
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

    Scaffold(
        containerColor = colors.bgPrimary,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 88.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.bgElevated,
                    contentColor = colors.textPrimary
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .offset(x = 100.dp, y = (-80).dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(colors.accentSecondary.copy(alpha = 0.12f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item { SettingsHeader() }

                item {
                    SettingsSection(title = "外观") {
                        SettingsClickableItem(
                            icon = Icons.Rounded.Palette,
                            title = "主题模式",
                            subtitle = when (uiState.darkMode) {
                                "light" -> "浅色模式"
                                "dark" -> "深色模式"
                                else -> "跟随系统"
                            },
                            onClick = { showThemeDialog = true }
                        )
                    }
                }

                item {
                    SettingsSection(title = "提醒") {
                        SettingsToggleItem(
                            icon = Icons.Rounded.Notifications,
                            title = "每日提醒",
                            subtitle = "开启每日总结提醒",
                            checked = uiState.isDailySummaryEnabled,
                            onCheckedChange = viewModel::setDailySummaryEnabled
                        )
                        SettingsToggleItem(
                            icon = Icons.Rounded.Warning,
                            title = "目标提醒",
                            subtitle = "接近目标时发出提醒",
                            checked = uiState.isGoalWarningEnabled,
                            onCheckedChange = viewModel::setGoalWarningEnabled
                        )
                        SettingsToggleItem(
                            icon = Icons.Rounded.Timer,
                            title = "风险提醒",
                            subtitle = "高风险时段发出提醒",
                            checked = uiState.isRiskAlertEnabled,
                            onCheckedChange = viewModel::setRiskAlertEnabled
                        )
                    }
                }

                item {
                    SettingsSection(title = stringResource(R.string.settings_section_data)) {
                        SettingsClickableItem(
                            icon = Icons.Rounded.CloudUpload,
                            title = stringResource(R.string.settings_export_title),
                            subtitle = stringResource(R.string.settings_export_desc),
                            onClick = { showExportFormatDialog = true }
                        )
                        SettingsClickableItem(
                            icon = Icons.Rounded.CloudDownload,
                            title = "导入数据",
                            subtitle = "从JSON或CSV文件导入",
                            onClick = {
                                importLauncher.launch(arrayOf("*/*"))
                            }
                        )
                        SettingsClickableItem(
                            icon = Icons.Rounded.DeleteForever,
                            title = stringResource(R.string.settings_clear_data),
                            subtitle = "删除所有数据",
                            isDestructive = true,
                            onClick = { showClearDialog = true }
                        )
                    }
                }

                item {
                    SettingsSection(title = stringResource(R.string.settings_about)) {
                        SettingsClickableItem(
                            icon = Icons.Rounded.Info,
                            title = stringResource(R.string.settings_about),
                            subtitle = "版本 1.0.0",
                            onClick = { showAboutDialog = true }
                        )
                        SettingsClickableItem(
                            icon = Icons.Rounded.Star,
                            title = "给个好评",
                            subtitle = "喜欢这个应用吗？",
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}"))
                                    context.startActivity(intent)
                                }
                            }
                        )
                        SettingsClickableItem(
                            icon = Icons.Rounded.Feedback,
                            title = "反馈建议",
                            subtitle = "告诉我们你的想法",
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:")
                                    putExtra(Intent.EXTRA_EMAIL, arrayOf("support@daolema.app"))
                                    putExtra(Intent.EXTRA_SUBJECT, "导管反馈")
                                }
                                context.startActivity(intent)
                            }
                        )
                    }
                }

                item { AppVersionBadge() }
            }
        }
    }
}

@Composable
private fun SettingsHeader() {
    val colors = appColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_settings),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            letterSpacing = (-0.5).sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "个性化你的使用体验",
            fontSize = 13.sp,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun AppVersionBadge() {
    val colors = appColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textMuted
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "v1.0.0",
            fontSize = 11.sp,
            color = colors.textMuted.copy(alpha = 0.6f)
        )
    }
}
