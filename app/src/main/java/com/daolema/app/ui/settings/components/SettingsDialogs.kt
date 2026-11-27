package com.daolema.app.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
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
import com.daolema.app.security.StealthPreset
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
                    text = "安静记录，温柔自律。\n数据仅加密存于本地。",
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
        title = { Text("导出备份", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("选择格式", fontSize = 13.sp, color = colors.textSecondary)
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
                        "JSON：完整备份，适合迁移恢复"
                    } else {
                        "CSV：表格格式，便于外部查看"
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
        text = { Text("将永久清空记录、目标、挑战与成就，无法撤销，建议先导出备份。") },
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
        0 to "立即锁定",
        30 to "30 秒后",
        60 to "1 分钟后",
        300 to "5 分钟后"
    )
    var selected by remember(currentTimeout) { mutableIntStateOf(currentTimeout) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        title = { Text("切后台自动锁定", fontWeight = FontWeight.Bold) },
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

@Composable
fun StealthPresetDialog(
    currentPreset: StealthPreset,
    onDismiss: () -> Unit,
    onConfirm: (StealthPreset) -> Unit
) {
    val colors = appColors()
    var selected by remember(currentPreset) { mutableStateOf(currentPreset) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text("应用伪装", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "同步伪装桌面图标、名称及应用内标题，桌面刷新约需数秒。",
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(4.dp))
                StealthPreset.entries.forEach { preset ->
                    val isSelected = selected == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(DesignTokens.Radius.md))
                            .background(
                                if (isSelected) colors.accentPrimary.copy(alpha = 0.14f)
                                else colors.bgTertiary
                            )
                            .clickable { selected = preset }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { selected = preset },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.accentPrimary,
                                unselectedColor = colors.textMuted
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = preset.displayTitle,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) colors.accentPrimary else colors.textPrimary
                            )
                            Text(
                                text = preset.description,
                                fontSize = 11.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
                Text("应用", color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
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
fun WidgetTitleDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val colors = appColors()
    var title by remember(currentTitle) { mutableStateOf(currentTitle) }
    val presets = listOf("清心", "静修", "早睡", "读书", "晨跑")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = { Text("小组件标题", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "桌面组件仅展示此标题与天数，无敏感词。",
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    lineHeight = 17.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { preset ->
                        val isSelected = title == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                .background(
                                    if (isSelected) colors.accentPrimary.copy(alpha = 0.16f)
                                    else colors.bgTertiary
                                )
                                .clickable { title = preset }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = preset,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colors.accentPrimary else colors.textSecondary
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 10) title = it },
                    label = { Text("自定义标题") },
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
                onClick = { onConfirm(title) },
                enabled = title.isNotBlank(),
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
                Text(stringResource(R.string.cancel), color = colors.textSecondary)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagManageDialog(
    tags: List<String>,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onResetDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = appColors()
    var newTag by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSecondary,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("场景标签", fontWeight = FontWeight.Bold)
                TextButton(onClick = onResetDefault) {
                    Text("重置默认", fontSize = 12.sp, color = colors.accentPrimary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { if (it.length <= 16) newTag = it },
                        placeholder = { Text("新标签", fontSize = 13.sp, color = colors.textMuted) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(DesignTokens.Radius.md),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accentPrimary,
                            unfocusedBorderColor = colors.borderDefault,
                            cursorColor = colors.accentPrimary
                        )
                    )
                    IconButton(
                        onClick = {
                            val trimmed = newTag.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddTag(trimmed)
                                newTag = ""
                            }
                        },
                        enabled = newTag.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "新增标签",
                            tint = if (newTag.isNotBlank()) colors.accentPrimary else colors.textDisabled
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (tags.isEmpty()) {
                        Text(
                            text = "暂无标签，可点右上角重置默认。",
                            fontSize = 12.sp,
                            color = colors.textMuted
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tags.forEach { tag ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                        .background(colors.bgTertiary)
                                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(DesignTokens.Radius.full))
                                        .clickable { onRemoveTag(tag) }
                                        .padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        fontSize = 12.sp,
                                        color = colors.textPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "删除 $tag",
                                        modifier = Modifier.size(13.dp),
                                        tint = colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("完成", color = colors.accentPrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        shape = RoundedCornerShape(DesignTokens.Radius.xl)
    )
}
