package com.daolema.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.notification.NotificationHelper
import com.daolema.app.ui.navigation.AppBottomBar
import com.daolema.app.ui.navigation.AppNavGraph
import com.daolema.app.ui.theme.DaoLeMaTheme
import com.daolema.app.ui.theme.ThemeColors
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.core.graphics.drawable.toDrawable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var prefs: AppPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        requestNotificationPermission()
        
        val isSystemDark = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == 
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val bgColor = ThemeColors.getColors(isDark = isSystemDark).bgPrimary
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(bgColor.toArgb()))
        
        enableEdgeToEdge()
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            val darkMode by prefs.darkMode.collectAsStateWithLifecycle(initialValue = "system")
            val isAppLockEnabled by prefs.isAppLockEnabled.collectAsStateWithLifecycle(initialValue = false)
            val pinCode by prefs.pinCode.collectAsStateWithLifecycle(initialValue = null)
            val biometricEnabled by prefs.biometricEnabled.collectAsStateWithLifecycle(initialValue = false)
            
            val isDarkTheme = when (darkMode) {
                "light" -> false
                "dark" -> true
                else -> systemInDarkTheme
            }
            
            val colors = ThemeColors.getColors(isDark = isDarkTheme)
            
            var isUnlocked by remember { mutableStateOf(false) }
            
            LaunchedEffect(colors.bgPrimary) {
                window.setBackgroundDrawable(colors.bgPrimary.toArgb().toDrawable())
            }
            
            LaunchedEffect(Unit) {
                NotificationHelper.scheduleDailyNotification(this@MainActivity)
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

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
                    if (!isGranted) {
                        Toast.makeText(this, "请开启通知权限以接收提醒", Toast.LENGTH_LONG).show()
                    }
                }.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
