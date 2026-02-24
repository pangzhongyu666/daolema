package com.daolema.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
import com.daolema.app.ui.theme.DesignTokens
import com.daolema.app.ui.theme.appColors

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    object Home : Screen("home", "首页", Icons.Rounded.Home, Icons.Rounded.Home)
    object Challenge : Screen("challenge", "挑战", Icons.Rounded.Flag, Icons.Rounded.Flag)
    object Stats : Screen("stats", "统计", Icons.Rounded.Analytics, Icons.Rounded.Analytics)
    object History : Screen("history", "记录", Icons.Rounded.History, Icons.Rounded.History)
    object Settings : Screen("settings", "设置", Icons.Rounded.Settings, Icons.Rounded.Settings)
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
            fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(150, easing = FastOutSlowInEasing))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(150, easing = FastOutSlowInEasing))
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
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val screensToShow = appScreens

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignTokens.Spacing.lg, vertical = DesignTokens.Spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = DesignTokens.Elevation.xl,
                    shape = RoundedCornerShape(DesignTokens.Radius.xl),
                    spotColor = Color.Black.copy(alpha = 0.15f)
                )
                .clip(RoundedCornerShape(DesignTokens.Radius.xl))
                .background(colors.bgSecondary.copy(alpha = 0.95f))
                .border(
                    width = 1.dp,
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            colors.borderDefault.copy(alpha = 0.5f),
                            colors.borderSubtle.copy(alpha = 0.3f)
                        )
                    ),
                    shape = RoundedCornerShape(DesignTokens.Radius.xl)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DesignTokens.Spacing.sm, vertical = DesignTokens.Spacing.sm),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                screensToShow.forEach { screen ->
                    NavBarItem(
                        screen = screen,
                        isSelected = currentDestination.isScreenSelected(screen),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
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
    
    val animatedProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "selection_progress"
    )

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) colors.accentPrimary else colors.textMuted,
        animationSpec = tween(200),
        label = "icon_color"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) colors.accentPrimary else colors.textMuted,
        animationSpec = tween(200),
        label = "text_color"
    )

    val bgAlpha = (animatedProgress * 0.12f)

    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(DesignTokens.Radius.md))
            .background(colors.accentPrimary.copy(alpha = bgAlpha))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(vertical = DesignTokens.Spacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.accentPrimary.copy(alpha = 0.15f))
                    )
                }
                Icon(
                    imageVector = if (isSelected) screen.selectedIcon else screen.icon,
                    contentDescription = screen.title,
                    modifier = Modifier.size(DesignTokens.IconSize.lg),
                    tint = iconColor
                )
            }

            Spacer(Modifier.height(DesignTokens.Spacing.xs))

            Text(
                text = screen.title,
                fontSize = 10.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                maxLines = 1,
                letterSpacing = 0.3.sp
            )

            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(tween(200)) + expandHorizontally(tween(200)),
                exit = fadeOut(tween(150)) + shrinkHorizontally(tween(150))
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = DesignTokens.Spacing.xs)
                        .width(16.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(colors.accentPrimary)
                )
            }
        }
    }
}

private fun NavDestination?.isScreenSelected(screen: Screen): Boolean {
    return this?.hierarchy?.any { it.route == screen.route } == true
}
