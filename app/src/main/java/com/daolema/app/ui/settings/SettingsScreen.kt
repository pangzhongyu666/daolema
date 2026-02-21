package com.daolema.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.daolema.app.R
import com.daolema.app.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showAboutDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }
    if (showExportDialog) {
        ExportDialog(
            onDismiss = { showExportDialog = false },
            onExport = { viewModel.exportCsv(Uri.EMPTY); showExportDialog = false }
        )
    }
    if (showClearDialog) {
        ClearDataDialog(
            onDismiss = { showClearDialog = false },
            onConfirm = { showClearDialog = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgPrimary)
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = 100.dp, y = (-80).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(AppColors.AccentSecondary.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    CircleShape
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                SettingsHeader()
            }

            item {
                SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
                    SettingsToggleItem(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.settings_theme_title),
                        subtitle = stringResource(R.string.settings_theme_dark),
                        checked = uiState.isDynamicColor,
                        onCheckedChange = viewModel::setDynamicColor
                    )
                    SettingsToggleItem(
                        icon = Icons.Rounded.DarkMode,
                        title = stringResource(R.string.settings_theme_dark),
                        subtitle = "当前使用深色主题",
                        checked = true,
                        onCheckedChange = {}
                    )
                    SettingsToggleItem(
                        icon = Icons.Rounded.Notifications,
                        title = "每日提醒",
                        subtitle = "开启每日总结提醒",
                        checked = uiState.isDailySummaryEnabled,
                        onCheckedChange = viewModel::setDailySummaryEnabled
                    )
                }
            }

            item {
                SettingsSection(title = stringResource(R.string.settings_section_data)) {
                    SettingsClickableItem(
                        icon = Icons.Rounded.CloudUpload,
                        title = stringResource(R.string.settings_export_title),
                        subtitle = stringResource(R.string.settings_export_desc),
                        onClick = { showExportDialog = true }
                    )
                    SettingsClickableItem(
                        icon = Icons.Rounded.DeleteForever,
                        title = stringResource(R.string.settings_clear_data),
                        subtitle = "删除所有导管记录",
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

            item {
                AppVersionBadge()
            }
        }
    }
}

@Composable
private fun SettingsHeader() {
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
            color = AppColors.TextPrimary,
            letterSpacing = (-0.5).sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "个性化你的使用体验",
            fontSize = 13.sp,
            color = AppColors.TextSecondary
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.1.sp,
            color = AppColors.TextMuted,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(AppColors.BgSecondary)
                .border(1.dp, AppColors.BorderDefault, RoundedCornerShape(18.dp)),
            content = content
        )
    }
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.AccentPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = AppColors.AccentPrimary
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = AppColors.TextSecondary,
                maxLines = 1
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.AccentPrimary,
                checkedTrackColor = AppColors.AccentPrimary.copy(alpha = 0.5f),
                uncheckedThumbColor = AppColors.TextMuted,
                uncheckedTrackColor = AppColors.BgTertiary
            )
        )
    }
}

@Composable
fun SettingsClickableItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val iconColor = if (isDestructive) AppColors.Danger else AppColors.AccentPrimary
    val iconBg = if (isDestructive) AppColors.Danger.copy(alpha = 0.12f) else AppColors.AccentPrimary.copy(alpha = 0.12f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = iconColor
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDestructive) AppColors.Danger else AppColors.TextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = AppColors.TextSecondary,
                maxLines = 1
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = AppColors.TextMuted
        )
    }
}

@Composable
private fun AppVersionBadge() {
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
            color = AppColors.TextMuted
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "v1.0.0",
            fontSize = 11.sp,
            color = AppColors.TextMuted.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgSecondary,
        titleContentColor = AppColors.TextPrimary,
        textContentColor = AppColors.TextSecondary,
        icon = {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(AppColors.AccentPrimary, AppColors.AccentSecondary)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = Color.White
                )
            }
        },
        title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "版本 1.0.0",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "帮助你更好地管理导管，\n记录每一次的状态与感受。",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.confirm), color = AppColors.AccentPrimary)
            }
        }
    )
}

@Composable
private fun ExportDialog(
    onDismiss: () -> Unit,
    onExport: (String) -> Unit
) {
    var selectedFormat by remember { mutableStateOf("json") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgSecondary,
        titleContentColor = AppColors.TextPrimary,
        title = { Text(stringResource(R.string.settings_export_title), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "选择导出格式：",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("JSON", "CSV").forEach { format ->
                        val isSelected = selectedFormat.equals(format, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) AppColors.AccentPrimary.copy(alpha = 0.15f)
                                    else AppColors.BgTertiary
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) AppColors.AccentPrimary.copy(alpha = 0.3f)
                                    else AppColors.BorderDefault,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedFormat = format.lowercase() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = format,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) AppColors.AccentPrimary else AppColors.TextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onExport(selectedFormat) }) {
                Text(stringResource(R.string.settings_export_title), color = AppColors.AccentPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = AppColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun ClearDataDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgSecondary,
        titleContentColor = AppColors.TextPrimary,
        textContentColor = AppColors.TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = AppColors.Danger
            )
        },
        title = { Text(stringResource(R.string.settings_clear_data), fontWeight = FontWeight.Bold) },
        text = { Text("此操作将删除所有导管记录，且无法恢复。确定要继续吗？") },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppColors.Danger.copy(alpha = 0.12f))
            ) {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(R.string.confirm), color = AppColors.Danger)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = AppColors.TextSecondary)
            }
        }
    )
}
