package com.daolema.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.ui.navigation.AppBottomBar
import com.daolema.app.ui.navigation.AppNavGraph
import com.daolema.app.ui.theme.DaoLeMaTheme
import com.daolema.app.ui.theme.ThemeColors
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var prefs: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isSystemDark = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val bgColor = ThemeColors.getColors(isDark = isSystemDark).bgPrimary
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(bgColor.toArgb()))

        enableEdgeToEdge()
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            val darkMode = prefs.darkMode.collectAsStateWithLifecycle(initialValue = "system").value

            val isDarkTheme = when (darkMode) {
                "light" -> false
                "dark" -> true
                else -> systemInDarkTheme
            }

            val colors = ThemeColors.getColors(isDark = isDarkTheme)

            LaunchedEffect(colors.bgPrimary) {
                window.setBackgroundDrawable(colors.bgPrimary.toArgb().toDrawable())
            }

            DaoLeMaTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.bgPrimary),
                    color = colors.bgPrimary
                ) {
                    val navController = rememberNavController()
                    Scaffold(
                        containerColor = colors.bgPrimary,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = { AppBottomBar(navController = navController) }
                    ) { paddingValues ->
                        AppNavGraph(
                            navController = navController,
                            innerPadding = paddingValues
                        )
                    }
                }
            }
        }
    }
}
