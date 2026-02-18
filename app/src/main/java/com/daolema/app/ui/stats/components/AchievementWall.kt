package com.daolema.app.ui.stats.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.daolema.app.domain.model.AchievementDef


@Composable
fun AchievementWall(allDefs: List<AchievementDef>, unlockedIds: Set<String>) {
    var selectedAchievement by remember { mutableStateOf<AchievementDef?>(null) }
    
    if (selectedAchievement != null) {
        AlertDialog(
            onDismissRequest = { selectedAchievement = null },
            icon = { Text(selectedAchievement!!.emoji, fontSize = 48.sp) },
            title = { Text(stringResource(selectedAchievement!!.titleResId)) },
            text = { Text(stringResource(selectedAchievement!!.descResId), textAlign = TextAlign.Center) },
            confirmButton = {
                TextButton(onClick = { selectedAchievement = null }) {
                    Text(stringResource(com.daolema.app.R.string.confirm))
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
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (isUnlocked) def.emoji else "🔒",
                fontSize = 28.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(def.titleResId),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                color = if (isUnlocked)
                    MaterialTheme.colorScheme.onPrimaryContainer
                else
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                maxLines = 2,
                minLines = 2 // Ensure uniform height
            )
        }
    }
}
