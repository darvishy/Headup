package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dashboard_widgets")
data class DashboardWidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val widgetType: String,
    val position: Int,
    val span: String = WidgetSpan.HALF.name,
    val size: String = WidgetSize.MEDIUM.name,
    val appWidgetId: Int = -1,
    val customLabel: String = "",
    val noteContent: String = ""
) {
    fun typeEnum(): WidgetType = runCatching { WidgetType.valueOf(widgetType) }.getOrDefault(WidgetType.QUICK_NOTE)
    fun spanEnum(): WidgetSpan = runCatching { WidgetSpan.valueOf(span) }.getOrDefault(WidgetSpan.HALF)
    fun sizeEnum(): WidgetSize = runCatching { WidgetSize.valueOf(size) }.getOrDefault(WidgetSize.MEDIUM)
}

@Entity(tableName = "app_preferences")
data class AppPreferenceEntity(
    @PrimaryKey val packageName: String,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val pinOrder: Int = 999,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
)

@Entity(tableName = "launcher_settings")
data class LauncherSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = ThemeMode.DARK.name,
    val accentPalette: String = AccentPalette.CYAN.name,
    val wallpaperOption: String = WallpaperOption.HORIZON.name,
    val customWallpaperUri: String? = null,
    val performanceMode: Boolean = false,
    val use24HourClock: Boolean = true,
    val showSeconds: Boolean = false,
    val drawerColumns: Int = 4,
    val glassOpacityPercent: Int = 78,
    val orientationMode: String = OrientationMode.LANDSCAPE.name,
    val headlightMode: String = HeadlightMode.AUTO.name,
    val welcomeVoiceEnabled: Boolean = true
) {
    fun themeModeEnum(): ThemeMode = runCatching { ThemeMode.valueOf(themeMode) }.getOrDefault(ThemeMode.DARK)
    fun accentEnum(): AccentPalette = runCatching { AccentPalette.valueOf(accentPalette) }.getOrDefault(AccentPalette.CYAN)
    fun wallpaperEnum(): WallpaperOption = runCatching { WallpaperOption.valueOf(wallpaperOption) }.getOrDefault(WallpaperOption.HORIZON)
    fun orientationEnum(): OrientationMode = runCatching { OrientationMode.valueOf(orientationMode) }.getOrDefault(OrientationMode.LANDSCAPE)
    fun headlightModeEnum(): HeadlightMode = runCatching { HeadlightMode.valueOf(headlightMode) }.getOrDefault(HeadlightMode.AUTO)
}
