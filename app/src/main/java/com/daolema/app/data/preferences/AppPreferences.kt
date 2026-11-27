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
import com.daolema.app.domain.engine.SavedDailyLottery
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

        // F4: 首页视觉模式 ("ring" / "bamboo")
        val HOME_VISUAL_MODE = stringPreferencesKey("home_visual_mode")

        // F7: 隐身伪装与防截屏
        val STEALTH_PRESET = stringPreferencesKey("stealth_preset")
        val IS_SCREEN_SECURE_ENABLED = booleanPreferencesKey("is_screen_secure_enabled")

        // F9: 禅意桌面小组件配置与轻量去敏感快照
        val WIDGET_TITLE = stringPreferencesKey("widget_title")
        val WIDGET_LAST_RECORD_TS = longPreferencesKey("widget_last_record_ts")
        val WIDGET_HAS_RECORDS = booleanPreferencesKey("widget_has_records")
        val WIDGET_RECENT_7D_MASK = intPreferencesKey("widget_recent_7d_mask")
        val WIDGET_SNAPSHOT_DAY = stringPreferencesKey("widget_snapshot_day")

        // 今日一签（每日限抽一次）
        val LOTTERY_LAST_DATE = stringPreferencesKey("lottery_last_date")
        val LOTTERY_LAST_ALLOWED = booleanPreferencesKey("lottery_last_allowed")
        val LOTTERY_LAST_CHANCE = intPreferencesKey("lottery_last_chance")
        val LOTTERY_LAST_QUOTE = stringPreferencesKey("lottery_last_quote")

        val DEFAULT_TAGS = listOf(
            "洗澡", "睡前", "深夜", "清晨", "午休", "周末",
            "无聊时", "压力大", "独处", "刷手机", "刚醒", "运动后", "喝醉后", "游戏后"
        )
    }

    val isAppLockEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_APP_LOCK_ENABLED] ?: false }
    val autoLockTimeout: Flow<Int> = context.dataStore.data.map { it[AUTO_LOCK_TIMEOUT] ?: 30 }
    val pinCode: Flow<String?> = context.dataStore.data.map { it[PIN_CODE] }
    val biometricEnabled: Flow<Boolean> = context.dataStore.data.map { it[BIOMETRIC_ENABLED] ?: false }
    val isStealthMode: Flow<Boolean> = context.dataStore.data.map {
        val preset = it[STEALTH_PRESET]
        if (preset != null) preset != "none" else (it[IS_STEALTH_MODE] ?: false)
    }
    val stealthPreset: Flow<String> = context.dataStore.data.map { it[STEALTH_PRESET] ?: "none" }
    val isScreenSecureEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_SCREEN_SECURE_ENABLED] ?: false }
    val homeVisualMode: Flow<String> = context.dataStore.data.map { it[HOME_VISUAL_MODE] ?: "ring" }
    val widgetTitle: Flow<String> = context.dataStore.data.map { it[WIDGET_TITLE]?.takeIf { t -> t.isNotBlank() } ?: "清心" }
    val savedDailyLottery: Flow<SavedDailyLottery?> = context.dataStore.data.map { prefs ->
        val dateKey = prefs[LOTTERY_LAST_DATE] ?: return@map null
        val allowed = prefs[LOTTERY_LAST_ALLOWED] ?: return@map null
        val chance = prefs[LOTTERY_LAST_CHANCE] ?: return@map null
        val quote = prefs[LOTTERY_LAST_QUOTE] ?: ""
        SavedDailyLottery(dateKey = dateKey, isAllowed = allowed, chancePercent = chance, quote = quote)
    }
    val isDynamicColor: Flow<Boolean> = context.dataStore.data.map { it[IS_DYNAMIC_COLOR] ?: true }
    val darkMode: Flow<String> = context.dataStore.data.map { it[IS_DARK_MODE] ?: "system" }
    val isDailySummaryEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_DAILY_SUMMARY_ENABLED] ?: true }
    val isGoalWarningEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_GOAL_WARNING_ENABLED] ?: true }
    val isRiskAlertEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_RISK_ALERT_ENABLED] ?: true }
    val isAutoBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_AUTO_BACKUP_ENABLED] ?: false }
    val isCloudBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[IS_CLOUD_BACKUP_ENABLED] ?: false }
    val lastCloudBackupTime: Flow<Long> = context.dataStore.data.map { it[LAST_CLOUD_BACKUP_TIME] ?: 0L }
    val userNickname: Flow<String> = context.dataStore.data.map { it[USER_NICKNAME] ?: "用户" }
    val userAvatarUri: Flow<String?> = context.dataStore.data.map { it[USER_AVATAR_URI] }
    val customTags: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[CUSTOM_TAGS]
        if (raw == null) {
            DEFAULT_TAGS
        } else {
            raw.split(",").map { tag -> tag.trim() }.filter { tag -> tag.isNotBlank() }.distinct()
        }
    }

    suspend fun addCustomTag(tag: String) {
        val trimmed = tag.trim().replace(",", " ")
        if (trimmed.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[CUSTOM_TAGS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: DEFAULT_TAGS
            if (trimmed !in current) {
                prefs[CUSTOM_TAGS] = (current + trimmed).joinToString(",")
            }
        }
    }

    suspend fun removeCustomTag(tag: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[CUSTOM_TAGS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: DEFAULT_TAGS
            prefs[CUSTOM_TAGS] = current.filterNot { it == tag }.joinToString(",")
        }
    }

    suspend fun resetDefaultTags() {
        context.dataStore.edit { prefs ->
            prefs[CUSTOM_TAGS] = DEFAULT_TAGS.joinToString(",")
        }
    }

    suspend fun updateWidgetSnapshot(
        lastRecordTimestamp: Long,
        hasRecords: Boolean,
        recent7DaysMask: Int,
        snapshotDay: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[WIDGET_LAST_RECORD_TS] = lastRecordTimestamp
            prefs[WIDGET_HAS_RECORDS] = hasRecords
            prefs[WIDGET_RECENT_7D_MASK] = recent7DaysMask
            prefs[WIDGET_SNAPSHOT_DAY] = snapshotDay
        }
    }

    suspend fun saveDailyLottery(result: SavedDailyLottery) {
        context.dataStore.edit { prefs ->
            prefs[LOTTERY_LAST_DATE] = result.dateKey
            prefs[LOTTERY_LAST_ALLOWED] = result.isAllowed
            prefs[LOTTERY_LAST_CHANCE] = result.chancePercent
            prefs[LOTTERY_LAST_QUOTE] = result.quote
        }
    }

    suspend fun clearDailyLottery() {
        context.dataStore.edit { prefs ->
            prefs.remove(LOTTERY_LAST_DATE)
            prefs.remove(LOTTERY_LAST_ALLOWED)
            prefs.remove(LOTTERY_LAST_CHANCE)
            prefs.remove(LOTTERY_LAST_QUOTE)
        }
    }

    suspend fun <T> update(key: Preferences.Key<T>, value: T) {
        context.dataStore.edit { it[key] = value }
    }
}
