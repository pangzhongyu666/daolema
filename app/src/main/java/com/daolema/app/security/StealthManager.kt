package com.daolema.app.security

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.daolema.app.MainActivity

enum class StealthPreset(
    val key: String,
    val displayTitle: String,
    val description: String,
    val aliasClassName: String
) {
    NONE(
        key = "none",
        displayTitle = "导了吗",
        description = "默认图标与名称",
        aliasClassName = "com.daolema.app.LauncherDefault"
    ),
    NOTES(
        key = "notes",
        displayTitle = "清风笔记",
        description = "笔记图标与名称",
        aliasClassName = "com.daolema.app.LauncherNotes"
    ),
    CALENDAR(
        key = "calendar",
        displayTitle = "极简日历",
        description = "日历图标与名称",
        aliasClassName = "com.daolema.app.LauncherCalendar"
    ),
    CALCULATOR(
        key = "calculator",
        displayTitle = "计算器",
        description = "计算器图标与名称",
        aliasClassName = "com.daolema.app.LauncherCalculator"
    );

    val isDisguised: Boolean
        get() = this != NONE

    companion object {
        fun fromKey(key: String?): StealthPreset =
            entries.find { it.key == key } ?: NONE
    }
}

object StealthManager {

    /**
     * 切换桌面启动器 activity-alias：先启用目标别名，再禁用其余别名，
     * 避免出现瞬时无 launcher 入口。
     */
    fun applyLauncherPreset(context: Context, target: StealthPreset) {
        val pm = context.packageManager
        val pkg = context.packageName

        pm.setComponentEnabledSetting(
            ComponentName(pkg, target.aliasClassName),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        )

        StealthPreset.entries
            .filter { it != target }
            .forEach { other ->
                pm.setComponentEnabledSetting(
                    ComponentName(pkg, other.aliasClassName),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }
    }

    /**
     * 兼容历史旧版本直接启动 MainActivity 的情况，供 Widget/Shortcut 使用。
     */
    fun mainActivityComponent(context: Context): ComponentName =
        ComponentName(context, MainActivity::class.java)
}
