package com.daolema.app.ui.stats.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.ui.theme.appColors

@Composable
fun AchievementWall(allDefs: List<AchievementDef>, unlockedIds: Set<String>) {
    val colors = appColors()
    var selectedAchievement by remember { mutableStateOf<AchievementDef?>(null) }

    if (selectedAchievement != null) {
        AlertDialog(
            onDismissRequest = { selectedAchievement = null },
            containerColor = colors.bgSecondary,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            icon = {
                Icon(
                    imageVector = if (selectedAchievement!!.id in unlockedIds) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (selectedAchievement!!.id in unlockedIds) colors.warning else colors.textMuted
                )
            },
            title = { Text(stringResource(selectedAchievement!!.titleResId)) },
            text = { Text(stringResource(selectedAchievement!!.descResId), textAlign = TextAlign.Center) },
            confirmButton = {
                TextButton(onClick = { selectedAchievement = null }) {
                    Text(stringResource(com.daolema.app.R.string.confirm), color = colors.accentPrimary)
                }
            }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(allDefs) { def ->
            val isUnlocked = def.id in unlockedIds
            AchievementItem(
                def = def,
                isUnlocked = isUnlocked,
                onClick = { selectedAchievement = def }
            )
        }
    }
}

@Composable
private fun AchievementItem(def: AchievementDef, isUnlocked: Boolean, onClick: () -> Unit) {
    val colors = appColors()
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked)
                colors.warning.copy(alpha = 0.15f)
            else
                colors.bgTertiary.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = if (isUnlocked) colors.warning else colors.textMuted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(def.titleResId),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = if (isUnlocked)
                    colors.textPrimary
                else
                    colors.textMuted,
                maxLines = 2,
                minLines = 2
            )
        }
    }
}
