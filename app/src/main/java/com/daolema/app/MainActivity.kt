package com.daolema.app

import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.daolema.app.data.preferences.AppPreferences
import com.daolema.app.security.StealthPreset
import com.daolema.app.ui.lock.AppLockScreen
import com.daolema.app.ui.lock.AppLockViewModel
import com.daolema.app.ui.navigation.AppBottomBar
import com.daolema.app.ui.navigation.AppNavGraph
import com.daolema.app.ui.theme.AppMotion
import com.daolema.app.ui.theme.DaoLeMaTheme
import com.daolema.app.ui.theme.ThemeColors
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 继承 FragmentActivity 以完整支持 AndroidX BiometricPrompt（指纹/人脸解锁）。
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var prefs: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val isSystemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val initialBg = ThemeColors.getColors(isDark = isSystemDark).bgPrimary
        window.setBackgroundDrawable(initialBg.toArgb().toDrawable())

        enableEdgeToEdge()
        setContent {
            val systemInDarkTheme = isSystemInDarkTheme()
            val darkMode by prefs.darkMode.collectAsStateWithLifecycle(initialValue = "system")
            val isScreenSecure by prefs.isScreenSecureEnabled.collectAsStateWithLifecycle(initialValue = false)
            val stealthPresetKey by prefs.stealthPreset.collectAsStateWithLifecycle(initialValue = "none")
            val stealthPreset = StealthPreset.fromKey(stealthPresetKey)

            LaunchedEffect(isScreenSecure) {
                if (isScreenSecure) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val isDarkTheme = when (darkMode) {
                "light" -> false
                "dark" -> true
                else -> systemInDarkTheme
            }

            val colors = ThemeColors.getColors(isDark = isDarkTheme)

            LaunchedEffect(colors.bgPrimary) {
                window.setBackgroundDrawable(colors.bgPrimary.toArgb().toDrawable())
            }

            val lockViewModel: AppLockViewModel = hiltViewModel()
            val lockState by lockViewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_STOP -> lockViewModel.onAppStopped()
                        Lifecycle.Event.ON_START -> lockViewModel.onAppStarted()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            DaoLeMaTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.bgPrimary),
                    color = colors.bgPrimary
                ) {
                    val pinConfigured = !lockState.pinCode.isNullOrEmpty()
                    val locked = lockState.lockEnabled && pinConfigured && !lockState.unlocked
                    val stage = when {
                        !lockState.isInitialized -> 0
                        locked -> 1
                        else -> 2
                    }

                    Crossfade(
                        targetState = stage,
                        animationSpec = AppMotion.quickFade(220),
                        label = "lock_stage"
                    ) { currentStage ->
                        when (currentStage) {
                            0 -> Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(colors.bgPrimary)
                            )
                            1 -> AppLockScreen(
                                pinLength = lockState.pinCode?.length ?: 4,
                                biometricEnabled = lockState.biometricEnabled,
                                appTitle = stealthPreset.displayTitle,
                                onPinSubmit = lockViewModel::tryUnlock,
                                onBiometricUnlock = lockViewModel::unlock
                            )
                            else -> {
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
        }
    }
}
