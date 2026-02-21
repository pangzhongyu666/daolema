package com.daolema.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val prefs: AppPreferences
) : ViewModel() {
    
    private val _darkMode = MutableStateFlow("dark")
    val darkMode: StateFlow<String> = _darkMode.asStateFlow()
    
    init {
        viewModelScope.launch {
            prefs.darkMode.collect { mode ->
                _darkMode.value = mode
            }
        }
    }
    
    fun isDarkTheme(systemInDarkTheme: Boolean): Boolean {
        return when (_darkMode.value) {
            "light" -> false
            "dark" -> true
            else -> systemInDarkTheme
        }
    }
}

@Composable
fun rememberThemeState(): ThemeState {
    val viewModel: ThemeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val systemInDarkTheme = isSystemInDarkTheme()
    val darkMode by viewModel.darkMode.collectAsState()
    
    val isDarkTheme = when (darkMode) {
        "light" -> false
        "dark" -> true
        else -> systemInDarkTheme
    }
    
    return remember(isDarkTheme, darkMode) {
        ThemeState(isDarkTheme = isDarkTheme, darkMode = darkMode)
    }
}

data class ThemeState(
    val isDarkTheme: Boolean,
    val darkMode: String
)
