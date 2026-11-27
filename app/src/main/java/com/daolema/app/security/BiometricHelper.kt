package com.daolema.app.security

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.lang.ref.WeakReference

object BiometricHelper {

    /**
     * 使用 BIOMETRIC_WEAK 以兼容主流屏下/侧边指纹（Class 2）。
     */
    fun canAuthenticate(activity: FragmentActivity): Boolean {
        return biometricAvailability(activity) == BiometricManager.BIOMETRIC_SUCCESS
    }

    /**
     * 仅检查生物识别（指纹/人脸）是否可用。
     * 返回值对应 BiometricManager 的结果码，便于 UI 给出具体提示。
     */
    fun biometricAvailability(activity: FragmentActivity): Int {
        val manager = BiometricManager.from(activity)
        return manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
    }

    @Volatile
    private var promptInFlight = false
    private var activeActivityRef: WeakReference<FragmentActivity>? = null

    fun authenticate(
        activity: FragmentActivity,
        title: String = "验证身份",
        subtitle: String = "解锁导了吗",
        negativeButtonText: String = "使用 PIN 码",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // 如果之前持有的是已销毁的旧 Activity，重置状态以免卡死。
        val previousActivity = activeActivityRef?.get()
        if (previousActivity == null || previousActivity.isFinishing || previousActivity.isDestroyed) {
            promptInFlight = false
        }
        if (promptInFlight) return

        val availability = biometricAvailability(activity)
        if (availability != BiometricManager.BIOMETRIC_SUCCESS) {
            onError("生物识别暂不可用，请使用 PIN 码解锁")
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    promptInFlight = false
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    promptInFlight = false
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_CANCELED
                    ) {
                        onError(errString.toString())
                    }
                }

                override fun onAuthenticationFailed() {
                    onError("未能识别，请重试或输入 PIN 码")
                }
            }
        )

        // 注意：设置 negativeButtonText 时不可同时启用 DEVICE_CREDENTIAL，否则 Android 11+ 会抛出 IllegalArgumentException。
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText(negativeButtonText)
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .build()

        activeActivityRef = WeakReference(activity)
        promptInFlight = true
        try {
            biometricPrompt.authenticate(promptInfo)
        } catch (e: Exception) {
            promptInFlight = false
            onError("无法调起生物识别，请使用 PIN 码")
        }
    }
}
