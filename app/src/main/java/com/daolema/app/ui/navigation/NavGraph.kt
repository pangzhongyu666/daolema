package com.daolema.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.daolema.app.ui.home.HomeScreen
import com.daolema.app.ui.stats.StatsScreen
import com.daolema.app.ui.history.HistoryScreen
import com.daolema.app.ui.challenge.ChallengeScreen
import com.daolema.app.ui.settings.SettingsScreen

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Screen("home", "主页", Icons.Rounded.Home)
    data object Stats : Screen("stats", "统计", Icons.Rounded.BarChart)
    data object History : Screen("history", "历史", Icons.Rounded.List)
    data object Challenge : Screen("challenge", "挑战", Icons.Rounded.Flag)
    data object Settings : Screen("settings", "设置", Icons.Rounded.Settings)
}

val bottomNavScreens = listOf(
    Screen.Home,
    Screen.Stats,
    Screen.History,
    Screen.Challenge,
    Screen.Settings
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavScreens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Stats.route) { StatsScreen() }
            composable(Screen.History.route) { HistoryScreen() }
            composable(Screen.Challenge.route) { ChallengeScreen() }
            composable(Screen.Settings.route) { SettingsScreen() }
        }
    }
}
