package com.daolema.app.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.daolema.app.data.preferences.AppPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppLockViewModel @Inject constructor(
    prefs: AppPreferences
) : ViewModel() {

    data class UiState(
        val isInitialized: Boolean = false,
        val lockEnabled: Boolean = false,
        val pinCode: String? = null,
        val biometricEnabled: Boolean = false,
        val autoLockTimeoutSeconds: Int = 30,
        val unlocked: Boolean = false
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var stoppedAt = 0L

    init {
        viewModelScope.launch {
            var firstEmission = true
            combine(
                prefs.isAppLockEnabled,
                prefs.pinCode,
                prefs.biometricEnabled,
                prefs.autoLockTimeout
            ) { enabled, pin, bio, timeout ->
                LockConfig(enabled, pin, bio, timeout)
            }.collect { cfg ->
                val wasEnabled = _uiState.value.lockEnabled
                _uiState.update {
                    it.copy(
                        isInitialized = true,
                        lockEnabled = cfg.enabled,
                        pinCode = cfg.pin,
                        biometricEnabled = cfg.biometricEnabled,
                        autoLockTimeoutSeconds = cfg.timeoutSeconds,
                        unlocked = when {
                            !cfg.enabled || cfg.pin.isNullOrEmpty() -> true
                            firstEmission -> false
                            cfg.enabled && !wasEnabled -> true
                            else -> it.unlocked
                        }
                    )
                }
                firstEmission = false
            }
        }
    }

    /** Returns true when the PIN matched (and the app was unlocked). */
    fun tryUnlock(pin: String): Boolean {
        val ok = pin.isNotEmpty() && pin == _uiState.value.pinCode
        if (ok) {
            _uiState.update { it.copy(unlocked = true) }
        }
        return ok
    }

    fun unlock() = _uiState.update { it.copy(unlocked = true) }

    fun onAppStopped() {
        stoppedAt = System.currentTimeMillis()
    }

    /** 切回前台超过设定超时时间后重新锁定（0 秒表示立即锁定）。 */
    fun onAppStarted() {
        val state = _uiState.value
        if (stoppedAt > 0 && state.lockEnabled && !state.pinCode.isNullOrEmpty()) {
            val elapsedMs = System.currentTimeMillis() - stoppedAt
            val thresholdMs = state.autoLockTimeoutSeconds.coerceAtLeast(0) * 1000L
            if (elapsedMs >= thresholdMs) {
                _uiState.update { it.copy(unlocked = false) }
            }
        }
        stoppedAt = 0L
    }

    private data class LockConfig(
        val enabled: Boolean,
        val pin: String?,
        val biometricEnabled: Boolean,
        val timeoutSeconds: Int
    )
}
