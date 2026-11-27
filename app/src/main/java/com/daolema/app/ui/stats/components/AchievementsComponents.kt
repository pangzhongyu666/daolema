package com.daolema.app.ui.stats.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daolema.app.data.db.entity.Achievement
import com.daolema.app.domain.model.AchievementDef
import com.daolema.app.ui.components.AppCard
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.AppTextStyles
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

@Composable
fun AchievementsList(
    achievements: List<Achievement>,
    allDefs: List<AchievementDef>,
    modifier: Modifier = Modifier
) {
    val colors = appColors()
    val unlockedIds = remember(achievements) { achievements.map { it.id }.toSet() }
    val sortedDefs = remember(allDefs, unlockedIds) {
        allDefs.sortedByDescending { it.id in unlockedIds }
    }
    val progress = if (allDefs.isNotEmpty()) achievements.size.toFloat() / allDefs.size else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = AppMotion.gentleSpring(),
        label = "achievement_progress"
    )

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(DesignTokens.Spacing.sm),
        contentPadding = PaddingValues(
            start = DesignTokens.Spacing.lg,
            end = DesignTokens.Spacing.lg,
            top = 4.dp,
            bottom = DesignTokens.Spacing.xxl
        )
    ) {
        item(key = "ach_summary") {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(DesignTokens.Spacing.lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "成就收集进度",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${achievements.size} / ${allDefs.size}",
                            style = AppTextStyles.TabularDigit,
                            fontSize = 14.sp,
                            color = colors.accentSecondary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(DesignTokens.Radius.full))
                            .background(colors.bgTertiary)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .clip(RoundedCornerShape(DesignTokens.Radius.full))
                                .background(colors.accentSecondary)
                        )
                    }
                }
            }
        }

        items(items = sortedDefs, key = { it.id }) { def ->
            AchievementItem(
                def = def,
                isUnlocked = def.id in unlockedIds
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
            .clip(RoundedCornerShape(DesignTokens.Radius.lg))
            .background(if (isUnlocked) colors.bgSecondary else colors.bgSecondary.copy(alpha = 0.55f))
            .border(
                width = 1.dp,
                color = if (isUnlocked) colors.accentSecondary.copy(alpha = 0.3f) else colors.borderSubtle,
                shape = RoundedCornerShape(DesignTokens.Radius.lg)
            )
            .padding(horizontal = DesignTokens.Spacing.lg, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isUnlocked) colors.accentSecondary.copy(alpha = 0.16f) else colors.bgTertiary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = def.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isUnlocked) colors.accentSecondary else colors.textMuted
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.md))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(def.titleResId),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isUnlocked) colors.textPrimary else colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(def.descResId),
                fontSize = 12.sp,
                color = colors.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(DesignTokens.Spacing.sm))

        Icon(
            imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
            contentDescription = if (isUnlocked) "已解锁" else "未解锁",
            modifier = Modifier.size(18.dp),
            tint = if (isUnlocked) colors.success else colors.textDisabled
        )
    }
}
