package com.daolema.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val IS_APP_LOCK_ENABLED = booleanPreferencesKey("is_app_lock_enabled")
        val AUTO_LOCK_TIMEOUT = intPreferencesKey("auto_lock_timeout")
        val IS_STEALTH_MODE = booleanPreferencesKey("is_stealth_mode")
        val IS_DYNAMIC_COLOR = booleanPreferencesKey("is_dynamic_color")
        val IS_DARK_MODE = stringPreferencesKey("dark_mode") // "system" | "dark" | "light"
        val IS_DAILY_SUMMARY_ENABLED = booleanPreferencesKey("is_daily_summary_enabled")
        val IS_GOAL_WARNING_ENABLED = booleanPreferencesKey("is_goal_warning_enabled")
        val IS_RISK_ALERT_ENABLED = booleanPreferencesKey("is_risk_alert_enabled")
        val IS_AUTO_BACKUP_ENABLED = booleanPreferencesKey("is_auto_backup_enabled")
        val CUSTOM_TAGS = stringPreferencesKey("custom_tags") // comma-separated
    }

    val isAppLockEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_APP_LOCK_ENABLED] ?: false }
    val autoLockTimeout: Flow<Int> = context.dataStore.data.map { it[AUTO_LOCK_TIMEOUT] ?: 30 }
    val isStealthMode: Flow<Boolean> = context.dataStore.data.map { it[IS_STEALTH_MODE] ?: false }
    val isDynamicColor: Flow<Boolean> = context.dataStore.data.map { it[IS_DYNAMIC_COLOR] ?: true }
    val darkMode: Flow<String> = context.dataStore.data.map { it[IS_DARK_MODE] ?: "system" }
    val isDailySummaryEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_DAILY_SUMMARY_ENABLED] ?: true }
    val isGoalWarningEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_GOAL_WARNING_ENABLED] ?: true }
    val isRiskAlertEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_RISK_ALERT_ENABLED] ?: true }
    val isAutoBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_AUTO_BACKUP_ENABLED] ?: false }
    val customTags: Flow<List<String>> = context.dataStore.data.map {
        (it[CUSTOM_TAGS] ?: "睡前,午后,清晨,周末,工作日,压力大,无聊,饮酒后,游戏后").split(",").filter { tag -> tag.isNotBlank() }
    }

    suspend fun <T> update(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }
}
