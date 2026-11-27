package com.daolema.app.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.BuildConfig
import com.daolema.app.R
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val colors = appColors()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        icon = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(brush = colors.primaryGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spa,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = Color.White
                )
            }
        },
        title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "版本 ${BuildConfig.VERSION_NAME}",
                    fontSize = 13.sp,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "安静记录，温柔自律。\n所有数据均加密存储在本地设备。",
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.confirm), color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@Composable
fun ExportFormatDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = appColors()
    var selectedFormat by remember { mutableStateOf("json") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        title = { Text("导出本地备份", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("选择导出格式", fontSize = 13.sp, color = colors.textSecondary)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("JSON", "CSV").forEach { format ->
                        val isSelected = selectedFormat.equals(format, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(DesignTokens.Radius.md))
                                .background(
                                    if (isSelected) colors.accentPrimary.copy(alpha = 0.16f)
                                    else colors.bgTertiary
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) colors.accentPrimary else colors.borderSubtle,
                                    shape = RoundedCornerShape(DesignTokens.Radius.md)
                                )
                                .clickable { selectedFormat = format.lowercase() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = format,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colors.accentPrimary else colors.textSecondary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (selectedFormat == "json") {
                        "JSON 包含记录、挑战与成就的完整备份，适合迁移恢复"
                    } else {
                        "CSV 表格格式适合在 Excel 或 Numbers 中查看分析"
                    },
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    lineHeight = 17.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedFormat) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(DesignTokens.Radius.md)
            ) {
                Text("下一步", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@Composable
fun ClearDataDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    isClearing: Boolean
) {
    val colors = appColors()
    AlertDialog(
        onDismissRequest = { if (!isClearing) onDismiss() },
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = colors.danger
            )
        },
        title = { Text("清除所有本地数据？", fontWeight = FontWeight.Bold) },
        text = { Text("将永久删除全部记录、连续天数、挑战进度和已解锁成就，且无法撤销。建议先导出备份。") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isClearing,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.danger)
            ) {
                if (isClearing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.danger
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("确认清除", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isClearing) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = appColors()
    val themes = listOf(
        "system" to "跟随系统",
        "light" to "浅色（宣纸暖白）",
        "dark" to "深色（松烟墨）"
    )
    var selectedTheme by remember(currentTheme) { mutableStateOf(currentTheme) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        title = { Text("外观主题", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                themes.forEach { (value, label) ->
                    val isSelected = selectedTheme == value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(
                                if (isSelected) colors.accentPrimary.copy(alpha = 0.14f)
                                else colors.bgTertiary
                            )
                            .clickable { selectedTheme = value }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedTheme = value },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.accentPrimary,
                                unselectedColor = colors.textMuted
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colors.accentPrimary else colors.textPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedTheme) }) {
                Text(stringResource(R.string.confirm), color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@Composable
fun AutoLockTimeoutDialog(
    currentTimeout: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val colors = appColors()
    val options = listOf(
        0 to "切到后台立即锁定",
        30 to "30 秒后锁定",
        60 to "1 分钟后锁定",
        300 to "5 分钟后锁定"
    )
    var selected by remember(currentTimeout) { mutableIntStateOf(currentTimeout) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        title = { Text("自动锁定时机", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (seconds, label) ->
                    val isSelected = selected == seconds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(
                                if (isSelected) colors.accentPrimary.copy(alpha = 0.14f)
                                else colors.bgTertiary
                            )
                            .clickable { selected = seconds }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selected = seconds },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.accentPrimary,
                                unselectedColor = colors.textMuted
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colors.accentPrimary else colors.textPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
                Text(stringResource(R.string.confirm), color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}
