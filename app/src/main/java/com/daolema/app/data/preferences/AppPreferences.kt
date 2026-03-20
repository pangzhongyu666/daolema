package com.daolema.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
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
        val PIN_CODE = stringPreferencesKey("pin_code")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val IS_STEALTH_MODE = booleanPreferencesKey("is_stealth_mode")
        val IS_DYNAMIC_COLOR = booleanPreferencesKey("is_dynamic_color")
        val IS_DARK_MODE = stringPreferencesKey("dark_mode")
        val IS_DAILY_SUMMARY_ENABLED = booleanPreferencesKey("is_daily_summary_enabled")
        val IS_GOAL_WARNING_ENABLED = booleanPreferencesKey("is_goal_warning_enabled")
        val IS_RISK_ALERT_ENABLED = booleanPreferencesKey("is_risk_alert_enabled")
        val IS_AUTO_BACKUP_ENABLED = booleanPreferencesKey("is_auto_backup_enabled")
        val IS_CLOUD_BACKUP_ENABLED = booleanPreferencesKey("is_cloud_backup_enabled")
        val LAST_CLOUD_BACKUP_TIME = longPreferencesKey("last_cloud_backup_time")
        val USER_NICKNAME = stringPreferencesKey("user_nickname")
        val USER_AVATAR_URI = stringPreferencesKey("user_avatar_uri")
        val CUSTOM_TAGS = stringPreferencesKey("custom_tags")
    }

    val isAppLockEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_APP_LOCK_ENABLED] ?: false }
    val autoLockTimeout: Flow<Int> = context.dataStore.data.map { it[AUTO_LOCK_TIMEOUT] ?: 30 }
    val pinCode: Flow<String?> = context.dataStore.data.map { it[PIN_CODE] }
    val biometricEnabled: Flow<Boolean> = context.dataStore.data.map { it[BIOMETRIC_ENABLED] ?: false }
    val isStealthMode: Flow<Boolean> = context.dataStore.data.map { it[IS_STEALTH_MODE] ?: false }
    val isDynamicColor: Flow<Boolean> = context.dataStore.data.map { it[IS_DYNAMIC_COLOR] ?: true }
    val darkMode: Flow<String> = context.dataStore.data.map { it[IS_DARK_MODE] ?: "system" }
    val isDailySummaryEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_DAILY_SUMMARY_ENABLED] ?: true }
    val isGoalWarningEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_GOAL_WARNING_ENABLED] ?: true }
    val isRiskAlertEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_RISK_ALERT_ENABLED] ?: true }
    val isAutoBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_AUTO_BACKUP_ENABLED] ?: false }
    val isCloudBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_CLOUD_BACKUP_ENABLED] ?: false }
    val lastCloudBackupTime: Flow<Long> = context.dataStore.data.map { it[LAST_CLOUD_BACKUP_TIME] ?: 0L }
    val userNickname: Flow<String> = context.dataStore.data.map { it[USER_NICKNAME] ?: "�û�" }
    val userAvatarUri: Flow<String?> = context.dataStore.data.map { it[USER_AVATAR_URI] }
    val customTags: Flow<List<String>> = context.dataStore.data.map {
        (it[CUSTOM_TAGS] ?: "˯ǰ,���,�峿,��ĩ,����ʱ,ѹ����,����,���ƺ�,��Ϸ��")
            .split(",")
            .filter { tag -> tag.isNotBlank() }
    }

    suspend fun <T> update(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }
}
