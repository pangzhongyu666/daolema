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
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.daolema.app.R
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
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Home, contentDescription = stringResource(R.string.nav_home)) },
                    label = { Text(stringResource(R.string.nav_home)) },
                    selected = currentDestination?.hierarchy?.any { it.route == "home" } == true,
                    onClick = {
                        navController.navigate("home") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.BarChart, contentDescription = stringResource(R.string.nav_stats)) },
                    label = { Text(stringResource(R.string.nav_stats)) },
                    selected = currentDestination?.hierarchy?.any { it.route == "stats" } == true,
                    onClick = {
                        navController.navigate("stats") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.List, contentDescription = stringResource(R.string.nav_history)) },
                    label = { Text(stringResource(R.string.nav_history)) },
                    selected = currentDestination?.hierarchy?.any { it.route == "history" } == true,
                    onClick = {
                        navController.navigate("history") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Flag, contentDescription = stringResource(R.string.nav_challenge)) },
                    label = { Text(stringResource(R.string.nav_challenge)) },
                    selected = currentDestination?.hierarchy?.any { it.route == "challenge" } == true,
                    onClick = {
                        navController.navigate("challenge") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.nav_settings)) },
                    label = { Text(stringResource(R.string.nav_settings)) },
                    selected = currentDestination?.hierarchy?.any { it.route == "settings" } == true,
                    onClick = {
                        navController.navigate("settings") {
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
