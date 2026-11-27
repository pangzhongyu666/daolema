package com.daolema.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.daolema.app.ui.challenge.ChallengeScreen
import com.daolema.app.ui.history.HistoryScreen
import com.daolema.app.ui.home.HomeScreen
import com.daolema.app.ui.settings.SettingsScreen
import com.daolema.app.ui.stats.StatsScreen
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    object Home : Screen("home", "首页", Icons.Outlined.Home, Icons.Rounded.Home)
    object Challenge : Screen("challenge", "挑战", Icons.Outlined.Flag, Icons.Rounded.Flag)
    object Stats : Screen("stats", "统计", Icons.Outlined.BarChart, Icons.Rounded.BarChart)
    object History : Screen("history", "记录", Icons.Outlined.History, Icons.Rounded.History)
    object Settings : Screen("settings", "设置", Icons.Outlined.Settings, Icons.Rounded.Settings)
}

val appScreens = listOf(
    Screen.Home,
    Screen.Challenge,
    Screen.Stats,
    Screen.History,
    Screen.Settings
)

@Composable
fun AppNavGraph(
    navController: NavHostController,
    innerPadding: PaddingValues = PaddingValues(0.dp)
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            fadeIn(animationSpec = AppMotion.quickFade(200)) +
                scaleIn(initialScale = 0.985f, animationSpec = AppMotion.quickFade(200))
        },
        exitTransition = {
            fadeOut(animationSpec = AppMotion.quickFade(140))
        },
        popEnterTransition = {
            fadeIn(animationSpec = AppMotion.quickFade(200))
        },
        popExitTransition = {
            fadeOut(animationSpec = AppMotion.quickFade(140))
        }
    ) {
        composable(Screen.Home.route) { HomeScreen(innerPadding = innerPadding) }
        composable(Screen.Challenge.route) { ChallengeScreen(innerPadding = innerPadding) }
        composable(Screen.Stats.route) { StatsScreen(innerPadding = innerPadding) }
        composable(Screen.History.route) { HistoryScreen(innerPadding = innerPadding) }
        composable(Screen.Settings.route) { SettingsScreen(innerPadding = innerPadding) }
    }
}

@Composable
fun AppBottomBar(navController: NavController) {
    val colors = appColors()
    val haptic = LocalHapticFeedback.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val selectedIndex = appScreens.indexOfFirst { currentDestination.isScreenSelected(it) }.coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = DesignTokens.Spacing.lg, vertical = DesignTokens.Spacing.sm)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 10.dp else 6.dp,
                    shape = RoundedCornerShape(DesignTokens.Radius.xl),
                    ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.4f else 0.08f),
                    spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.45f else 0.1f)
                )
                .clip(RoundedCornerShape(DesignTokens.Radius.xl))
                .background(colors.bgSecondary.copy(alpha = 0.97f))
                .border(
                    width = 1.dp,
                    color = colors.borderDefault,
                    shape = RoundedCornerShape(DesignTokens.Radius.xl)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemWidth = maxWidth / appScreens.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = AppMotion.snappySpring(),
                label = "nav_pill_offset"
            )

            // 滑动胶囊背景指示器（lambda offset 避免动画每帧重组）
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                    .width(itemWidth)
                    .height(52.dp)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.accentPrimary.copy(alpha = if (colors.isDark) 0.16f else 0.11f))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                appScreens.forEachIndexed { index, screen ->
                    val isSelected = index == selectedIndex
                    NavBarItem(
                        screen = screen,
                        isSelected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.NavBarItem(
    screen: Screen,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = appColors()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            isSelected -> 1.04f
            else -> 1f
        },
        animationSpec = AppMotion.playfulSpring(),
        label = "nav_item_scale"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) colors.accentPrimary else colors.textMuted,
        animationSpec = AppMotion.quickFade(180),
        label = "nav_item_color"
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .clip(RoundedCornerShape(18.dp))
            .semantics { selected = isSelected }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) screen.selectedIcon else screen.icon,
            contentDescription = screen.title,
            modifier = Modifier
                .size(22.dp)
                .scale(pressScale),
            tint = contentColor
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = screen.title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}

private fun NavDestination?.isScreenSelected(screen: Screen): Boolean {
    return this?.hierarchy?.any { it.route == screen.route } == true
}
