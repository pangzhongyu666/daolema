package com.daolema.app.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.R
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
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(colors.accentPrimary, colors.accentSecondary)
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
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "帮助你更好地管理导管，\n记录每一次的状态与感受。",
                    fontSize = 13.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.confirm), color = colors.accentPrimary)
            }
        }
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
        title = { Text(stringResource(R.string.settings_export_title), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "选择导出格式：",
                    fontSize = 13.sp,
                    color = colors.textSecondary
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
                                    if (isSelected) colors.accentPrimary.copy(alpha = 0.15f)
                                    else colors.bgTertiary
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) colors.accentPrimary.copy(alpha = 0.3f)
                                    else colors.borderDefault,
                                    RoundedCornerShape(10.dp)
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
                    text = if (selectedFormat == "json") "JSON格式包含完整数据，适合备份" else "CSV格式适合在Excel中查看",
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedFormat) }) {
                Text("导出", color = colors.accentPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        }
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
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = colors.danger
            )
        },
        title = { Text(stringResource(R.string.settings_clear_data), fontWeight = FontWeight.Bold) },
        text = { Text("此操作将删除所有导管记录、挑战进度和成就，且无法恢复。确定要继续吗？") },
        confirmButton = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.danger.copy(alpha = 0.12f))
            ) {
                TextButton(
                    onClick = onConfirm,
                    enabled = !isClearing
                ) {
                    if (isClearing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.danger
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(stringResource(R.string.confirm), color = colors.danger)
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isClearing
            ) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        }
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
        "light" to "浅色模式",
        "dark" to "深色模式"
    )
    var selectedTheme by remember { mutableStateOf(currentTheme) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        title = { Text("主题设置", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                themes.forEach { (value, label) ->
                    val isSelected = selectedTheme == value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) colors.accentPrimary.copy(alpha = 0.15f)
                                else colors.bgTertiary
                            )
                            .clickable { selectedTheme = value }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colors.accentPrimary else colors.textPrimary
                        )
                    }
                    if (value != themes.last().first) {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedTheme) }) {
                Text(stringResource(R.string.confirm), color = colors.accentPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        }
    )
}

@Composable
fun ResultSnackbar(
    message: String,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    Snackbar(
        modifier = Modifier.padding(16.dp),
        containerColor = colors.bgElevated,
        contentColor = colors.textPrimary,
        dismissAction = {
            TextButton(onClick = onDismiss) {
                Text("确定", color = colors.accentPrimary)
            }
        }
    ) {
        Text(message)
    }
}
