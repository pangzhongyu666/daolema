package com.daolema.app.ui.stats.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.R
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AchievementsList(
    achievements: List<Achievement>,
    allDefs: List<AchievementDef>
) {
    val colors = appColors()
    val unlockedIds = achievements.map { it.id }.toSet()
    
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm)
    ) {
        Text(
            text = "已解锁 ${achievements.size}/${allDefs.size}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            modifier = Modifier.padding(bottom = DesignTokens.Spacing.sm)
        )
        
        allDefs.forEach { def ->
            val isUnlocked = def.id in unlockedIds
            AchievementItem(
                def = def,
                isUnlocked = isUnlocked
            )
        }
    }
}

@Composable
private fun AchievementItem(
    def: AchievementDef,
    isUnlocked: Boolean
) {
    val colors = appColors()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(DesignTokens.Radius.md))
            .background(if (isUnlocked) colors.accentPrimary.copy(alpha = 0.08f) else colors.bgTertiary.copy(alpha = 0.3f))
            .padding(DesignTokens.Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isUnlocked) colors.warning.copy(alpha = 0.2f) else colors.bgTertiary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = def.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isUnlocked) colors.warning else colors.textMuted
            )
        }
        
        Spacer(Modifier.width(DesignTokens.Spacing.md))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(def.titleResId),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isUnlocked) colors.textPrimary else colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(def.descResId),
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        if (isUnlocked) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.sm),
                tint = colors.success
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                modifier = Modifier.size(DesignTokens.IconSize.sm),
                tint = colors.textMuted
            )
        }
    }
}
