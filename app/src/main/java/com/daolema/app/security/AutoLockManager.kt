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
        if (autoLockTimeoutSeconds <= 0L) return true
        return System.currentTimeMillis() - lastActiveTime > autoLockTimeoutSeconds * 1000L
    }
}
