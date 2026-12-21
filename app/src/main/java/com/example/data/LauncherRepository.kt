package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LauncherRepository(private val dao: LauncherDao) {

    val widgets: Flow<List<DashboardWidgetEntity>> = dao.observeWidgets()

    val appPreferences: Flow<List<AppPreferenceEntity>> = dao.observeAppPreferences()

    val settings: Flow<LauncherSettingsEntity> = dao.observeSettings()
        .map { it ?: LauncherSettingsEntity() }

    suspend fun ensureDefaultsSeeded() {
        if (dao.getSettings() == null) {
            dao.saveSettings(LauncherSettingsEntity())
        }
        if (dao.getWidgetCount() == 0) {
            dao.insertWidgets(defaultWidgets())
        }
    }

    suspend fun resetDashboardWidgets() {
        dao.clearWidgets()
        dao.insertWidgets(defaultWidgets())
    }

    suspend fun addWidget(
        type: WidgetType,
        currentCount: Int,
        appWidgetId: Int = -1,
        customLabel: String = ""
    ) {
        dao.insertWidget(
            DashboardWidgetEntity(
                widgetType = type.name,
                position = currentCount,
                span = type.defaultSpan.name,
                size = type.defaultSize.name,
                appWidgetId = appWidgetId,
                customLabel = customLabel.ifBlank { type.titleFa },
                noteContent = if (type == WidgetType.QUICK_NOTE) "" else ""
            )
        )
    }

    suspend fun restoreWidget(widget: DashboardWidgetEntity) {
        dao.insertWidget(widget)
    }

    suspend fun deleteWidget(widget: DashboardWidgetEntity) {
        dao.deleteWidget(widget)
    }

    suspend fun updateWidget(widget: DashboardWidgetEntity) {
        dao.updateWidget(widget)
    }

    suspend fun swapWidgets(list: List<DashboardWidgetEntity>, fromIndex: Int, toIndex: Int) {
        if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return
        val mutable = list.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        val reindexed = mutable.mapIndexed { index, entity -> entity.copy(position = index) }
        dao.updateWidgets(reindexed)
    }

    suspend fun togglePinApp(packageName: String) {
        val current = dao.getAppPreference(packageName) ?: AppPreferenceEntity(packageName = packageName)
        dao.upsertAppPreference(
            current.copy(
                isPinned = !current.isPinned,
                pinOrder = if (!current.isPinned) (System.currentTimeMillis() / 1000L).toInt() else 999
            )
        )
    }

    suspend fun toggleFavoriteApp(packageName: String) {
        val current = dao.getAppPreference(packageName) ?: AppPreferenceEntity(packageName = packageName)
        dao.upsertAppPreference(current.copy(isFavorite = !current.isFavorite))
    }

    suspend fun recordAppLaunch(packageName: String) {
        val current = dao.getAppPreference(packageName) ?: AppPreferenceEntity(packageName = packageName)
        dao.upsertAppPreference(
            current.copy(
                launchCount = current.launchCount + 1,
                lastLaunchedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveSettings(settings: LauncherSettingsEntity) {
        dao.saveSettings(settings)
    }

    private fun defaultWidgets(): List<DashboardWidgetEntity> = listOf(
        DashboardWidgetEntity(
            widgetType = WidgetType.SPEEDOMETER.name,
            position = 0,
            span = WidgetSpan.FULL.name,
            size = WidgetSize.LARGE.name,
            customLabel = "سرعت‌سنج پژو ۴۰۵"
        ),
        DashboardWidgetEntity(
            widgetType = WidgetType.GOOGLE_MAPS_NAV.name,
            position = 1,
            span = WidgetSpan.HALF.name,
            size = WidgetSize.LARGE.name,
            customLabel = "مسیریابی گوگل مپ"
        ),
        DashboardWidgetEntity(
            widgetType = WidgetType.MEDIA_CONTROL.name,
            position = 2,
            span = WidgetSpan.HALF.name,
            size = WidgetSize.LARGE.name
        ),
        DashboardWidgetEntity(
            widgetType = WidgetType.CLOCK_JALALI.name,
            position = 3,
            span = WidgetSpan.FULL.name,
            size = WidgetSize.MEDIUM.name,
            customLabel = "ساعت و وضعیت سیستم"
        ),
        DashboardWidgetEntity(
            widgetType = WidgetType.FAVORITES_GRID.name,
            position = 4,
            span = WidgetSpan.FULL.name,
            size = WidgetSize.COMPACT.name
        )
    )
}
