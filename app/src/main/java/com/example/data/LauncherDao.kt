package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LauncherDao {

    @Query("SELECT * FROM dashboard_widgets ORDER BY position ASC, id ASC")
    fun observeWidgets(): Flow<List<DashboardWidgetEntity>>

    @Query("SELECT COUNT(*) FROM dashboard_widgets")
    suspend fun getWidgetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidget(widget: DashboardWidgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidgets(widgets: List<DashboardWidgetEntity>)

    @Update
    suspend fun updateWidget(widget: DashboardWidgetEntity)

    @Update
    suspend fun updateWidgets(widgets: List<DashboardWidgetEntity>)

    @Delete
    suspend fun deleteWidget(widget: DashboardWidgetEntity)

    @Query("DELETE FROM dashboard_widgets")
    suspend fun clearWidgets()

    @Query("SELECT * FROM app_preferences")
    fun observeAppPreferences(): Flow<List<AppPreferenceEntity>>

    @Query("SELECT * FROM app_preferences WHERE packageName = :pkg LIMIT 1")
    suspend fun getAppPreference(pkg: String): AppPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppPreference(pref: AppPreferenceEntity)

    @Query("SELECT * FROM launcher_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<LauncherSettingsEntity?>

    @Query("SELECT * FROM launcher_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): LauncherSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: LauncherSettingsEntity)
}
