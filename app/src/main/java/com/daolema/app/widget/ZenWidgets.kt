package com.daolema.app.widget

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.daolema.app.MainActivity
import kotlinx.coroutines.flow.first
import java.io.File

internal object AppSettingsGlanceStateDefinition : GlanceStateDefinition<Preferences> {
    override suspend fun getDataStore(context: Context, fileKey: String) =
        PreferencesGlanceStateDefinition.getDataStore(context, fileKey)

    override fun getLocation(context: Context, fileKey: String): File =
        context.preferencesDataStoreFile("app_settings")
}

private data class WidgetPalette(
    val bg: Color,
    val surface: Color,
    val accent: Color,
    val accentSoft: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val dotSteady: Color,
    val dotMarked: Color
)

private fun resolvePalette(context: Context, darkPref: String): WidgetPalette {
    val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val isDark = when (darkPref) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    return if (isDark) {
        WidgetPalette(
            bg = Color(0xFF151918),
            surface = Color(0xFF1F2623),
            accent = Color(0xFF52B788),
            accentSoft = Color(0xFF254B3C),
            textPrimary = Color(0xFFF1EFEA),
            textMuted = Color(0xFF8A948E),
            dotSteady = Color(0xFF52B788),
            dotMarked = Color(0xFFE09F3E)
        )
    } else {
        WidgetPalette(
            bg = Color(0xFFF7F4EE),
            surface = Color(0xFFFFFDF9),
            accent = Color(0xFF1E6B52),
            accentSoft = Color(0xFFDCEEE5),
            textPrimary = Color(0xFF1B211E),
            textMuted = Color(0xFF636E68),
            dotSteady = Color(0xFF1E6B52),
            dotMarked = Color(0xFFB56E1D)
        )
    }
}

/**
 * 2×2 禅意小组件「静心圆环」—— 宣纸/松烟自适应，完全去敏感词。
 */
class ZenRingWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val rawPrefs = runCatching {
            AppSettingsGlanceStateDefinition.getDataStore(context, "app_settings").data.first()
        }.getOrNull()
        val snapshot = rawPrefs?.let { ZenWidgetSync.readSnapshot(it) }
            ?: ZenWidgetSnapshot("清心", 0, false, List(7) { true }, "system")
        val palette = resolvePalette(context, snapshot.isDarkPreference)

        provideContent {
            ZenRingContent(snapshot = snapshot, palette = palette)
        }
    }

    @Composable
    private fun ZenRingContent(snapshot: ZenWidgetSnapshot, palette: WidgetPalette) {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(22.dp)
                .background(palette.bg)
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(6.dp)
                            .cornerRadius(3.dp)
                            .background(if (snapshot.isActive) palette.accent else palette.textMuted)
                    ) {}
                    Spacer(GlanceModifier.width(5.dp))
                    Text(
                        text = snapshot.title,
                        style = TextStyle(
                            color = ColorProvider(palette.textMuted),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Spacer(GlanceModifier.height(8.dp))

                Box(
                    modifier = GlanceModifier
                        .size(72.dp)
                        .cornerRadius(36.dp)
                        .background(palette.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(58.dp)
                            .cornerRadius(29.dp)
                            .background(palette.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = snapshot.streakDays.toString(),
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(GlanceModifier.height(6.dp))

                Text(
                    text = if (snapshot.isActive) "平稳天数" else "待开启",
                    style = TextStyle(
                        color = ColorProvider(palette.accent),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

class ZenRingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ZenRingWidget()
}

/**
 * 4×2 禅意小组件「节律微光」—— 展示当前静心天数与近 7 日节律色块，无任何敏感字眼。
 */
class ZenRhythmWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val rawPrefs = runCatching {
            AppSettingsGlanceStateDefinition.getDataStore(context, "app_settings").data.first()
        }.getOrNull()
        val snapshot = rawPrefs?.let { ZenWidgetSync.readSnapshot(it) }
            ?: ZenWidgetSnapshot("清心", 0, false, List(7) { true }, "system")
        val palette = resolvePalette(context, snapshot.isDarkPreference)

        provideContent {
            ZenRhythmContent(snapshot = snapshot, palette = palette)
        }
    }

    @Composable
    private fun ZenRhythmContent(snapshot: ZenWidgetSnapshot, palette: WidgetPalette) {
        val steadyCount = snapshot.recent7DaysSteady.count { it }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .cornerRadius(22.dp)
                .background(palette.bg)
                .clickable(actionStartActivity<MainActivity>())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = GlanceModifier
                                .size(6.dp)
                                .cornerRadius(3.dp)
                                .background(palette.accent)
                        ) {}
                        Spacer(GlanceModifier.width(6.dp))
                        Text(
                            text = snapshot.title,
                            style = TextStyle(
                                color = ColorProvider(palette.textMuted),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = snapshot.streakDays.toString(),
                            style = TextStyle(
                                color = ColorProvider(palette.textPrimary),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.width(4.dp))
                        Text(
                            text = "天",
                            style = TextStyle(
                                color = ColorProvider(palette.textMuted),
                                fontSize = 12.sp
                            )
                        )
                    }
                }

                Box(
                    modifier = GlanceModifier
                        .cornerRadius(14.dp)
                        .background(palette.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "近 7 日平稳 $steadyCount 天",
                        style = TextStyle(
                            color = ColorProvider(palette.accent),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(GlanceModifier.height(12.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                snapshot.recent7DaysSteady.forEachIndexed { idx, isSteady ->
                    val dotColor = if (isSteady) palette.dotSteady else palette.dotMarked
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .padding(horizontal = 3.dp)
                            .height(8.dp)
                            .cornerRadius(4.dp)
                            .background(if (idx == 6) dotColor else dotColor.copy(alpha = if (isSteady) 0.72f else 0.85f))
                    ) {}
                }
            }
        }
    }
}

class ZenRhythmWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ZenRhythmWidget()
}
