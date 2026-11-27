package com.daolema.app.security

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoLockManager @Inject constructor() {
    private var lastActiveTime = System.currentTimeMillis()
    var autoLockTimeoutSeconds: Long = 30L

    fun onUserActive() {
        lastActiveTime = System.currentTimeMillis()
    }

    fun isLockRequired(): Boolean {
        // A non-positive timeout means the auto-lock feature is disabled.
        if (autoLockTimeoutSeconds <= 0L) return false
        return System.currentTimeMillis() - lastActiveTime > autoLockTimeoutSeconds * 1000L
    }
}
