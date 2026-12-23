package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DashboardWidgetEntity
import com.example.data.GpsTelemetry
import com.example.data.InstalledApp
import com.example.data.LauncherSettingsEntity
import com.example.data.SystemTelemetry
import com.example.data.VehicleLightingState
import com.example.data.WeatherState
import com.example.data.WidgetSpan
import com.example.data.WidgetType
import com.example.system.SystemMonitorHelper
import com.example.system.WidgetHostManager
import com.example.ui.TripTimerState
import com.example.ui.components.AndroidSystemWidgetContent
import com.example.ui.components.ClockJalaliWidgetContent
import com.example.ui.components.FavoritesGridWidgetContent
import com.example.ui.components.GoogleMapsNavWidgetContent
import com.example.ui.components.MediaControlWidgetContent
import com.example.ui.components.QuickNoteWidgetContent
import com.example.ui.components.QuickTogglesWidgetContent
import com.example.ui.components.SpeedometerWidgetContent
import com.example.ui.components.SystemStatsWidgetContent
import com.example.ui.components.TripTimerWidgetContent
import com.example.ui.components.WidgetCardShell

@Composable
fun DashboardScreen(
    widgets: List<DashboardWidgetEntity>,
    settings: LauncherSettingsEntity,
    nowMillis: Long,
    telemetry: SystemTelemetry,
    gpsTelemetry: GpsTelemetry,
    vehicleLighting: VehicleLightingState,
    selectedVehicle: com.example.data.VehicleModel,
    selectedVehicleColor: com.example.data.VehicleColor,
    iconShape: com.example.data.AppIconShape = com.example.data.AppIconShape.ROUNDED_SQUARE,
    iconSizeDp: Int = 52,
    weatherState: WeatherState,
    pinnedApps: List<InstalledApp>,
    tripTimers: Map<Int, TripTimerState>,
    isBoosting: Boolean,
    isEditMode: Boolean,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    systemMonitor: SystemMonitorHelper,
    widgetHostManager: WidgetHostManager,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefreshApps: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onCycleHeadlightMode: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onBoostSystem: () -> Unit,
    onToggleTripTimer: (Int) -> Unit,
    onResetTripTimer: (Int) -> Unit,
    onSaveNote: (DashboardWidgetEntity, String) -> Unit,
    onMoveWidget: (Int, Int) -> Unit,
    onToggleSpan: (DashboardWidgetEntity) -> Unit,
    onCycleSize: (DashboardWidgetEntity) -> Unit,
    onDeleteWidget: (DashboardWidgetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val glassAlpha = settings.glassOpacityPercent / 100f

    Column(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(visible = isEditMode) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "حالت ویرایش: جابه‌جایی، تغییر اندازه یا حذف ویجت‌ها",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onExitEditMode,
                        modifier = Modifier.testTag("done_edit_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(4.dp))
                        Text("اتمام")
                    }
                }
            }
        }

        if (widgets.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "داشبورد شما خالی است",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "ویجت‌های اختصاصی یا ویجت‌های سیستم اندروید را به صفحه اصلی اضافه کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onOpenWidgetGallery,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("empty_add_widget_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text("افزودن ویجت")
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isLandscapeWide = maxWidth >= 560.dp || maxWidth > maxHeight
                val totalColumns = if (isLandscapeWide) 12 else 2
                val availableHeight = (maxHeight - 28.dp).coerceAtLeast(300.dp)

                // Slim merged Clock & System Status bar — freed vertical space transferred directly to the 3 widgets above it
                val largeRowHeight = if (isLandscapeWide) {
                    (availableHeight * 0.67f).coerceIn(260.dp, 440.dp)
                } else {
                    (availableHeight * 0.42f).coerceIn(250.dp, 340.dp)
                }
                val mediumRowHeight = if (isLandscapeWide) {
                    (availableHeight * 0.15f).coerceIn(74.dp, 92.dp)
                } else {
                    (availableHeight * 0.15f).coerceIn(96.dp, 122.dp)
                }
                val compactRowHeight = if (isLandscapeWide) {
                    (availableHeight * 0.18f).coerceIn(84.dp, 112.dp)
                } else {
                    (availableHeight * 0.15f).coerceIn(106.dp, 130.dp)
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(totalColumns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 6.dp,
                        end = 6.dp,
                        top = 4.dp,
                        bottom = bottomContentPadding
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(
                        items = widgets,
                        key = { _, item -> item.id },
                        span = { _, item ->
                            val isFull = item.spanEnum() == WidgetSpan.FULL
                            val type = item.typeEnum()
                            val spanCount = when {
                                totalColumns == 12 && type == WidgetType.SPEEDOMETER -> if (isFull) 6 else 4
                                totalColumns == 12 && type == WidgetType.GOOGLE_MAPS_NAV -> if (isFull) 6 else 3
                                totalColumns == 12 && type == WidgetType.MEDIA_CONTROL -> if (isFull) 6 else 3
                                totalColumns == 12 && type == WidgetType.CLOCK_JALALI -> if (isFull) 12 else 6
                                totalColumns == 12 && isFull && type == WidgetType.FAVORITES_GRID -> 12
                                totalColumns == 12 && isFull -> 12
                                totalColumns == 12 -> 4
                                isFull -> 2
                                else -> 1
                            }
                            GridItemSpan(spanCount)
                        }
                    ) { index, widget ->
                        val isWideCard = widget.spanEnum() == WidgetSpan.FULL
                        val adaptiveHeight = when (widget.sizeEnum()) {
                            com.example.data.WidgetSize.LARGE -> largeRowHeight
                            com.example.data.WidgetSize.MEDIUM -> mediumRowHeight
                            com.example.data.WidgetSize.COMPACT -> compactRowHeight
                        }

                        WidgetCardShell(
                            widget = widget,
                            index = index,
                            totalCount = widgets.size,
                            isEditMode = isEditMode,
                            glassAlpha = glassAlpha,
                            heightOverride = adaptiveHeight,
                            onLongPress = onEnterEditMode,
                            onMoveUp = { onMoveWidget(index, -1) },
                            onMoveDown = { onMoveWidget(index, 1) },
                            onToggleSpan = { onToggleSpan(widget) },
                            onCycleSize = { onCycleSize(widget) },
                            onDelete = { onDeleteWidget(widget) }
                        ) {
                            when (widget.typeEnum()) {
                                WidgetType.CLOCK_JALALI -> ClockJalaliWidgetContent(
                                    nowMillis = nowMillis,
                                    use24Hour = settings.use24HourClock,
                                    showSeconds = settings.showSeconds,
                                    telemetry = telemetry,
                                    weather = weatherState,
                                    isBoosting = isBoosting,
                                    onBoost = onBoostSystem,
                                    onRefreshWeather = onRefreshWeather,
                                    isFullWidth = isWideCard
                                )
                                WidgetType.SPEEDOMETER -> SpeedometerWidgetContent(
                                    gps = gpsTelemetry,
                                    lightingState = vehicleLighting,
                                    headlightMode = settings.headlightModeEnum(),
                                    selectedVehicle = selectedVehicle,
                                    selectedVehicleColor = selectedVehicleColor,
                                    performanceMode = settings.performanceMode,
                                    onCycleHeadlightMode = onCycleHeadlightMode,
                                    onRequestLocationPermission = onRequestLocationPermission,
                                    onOpenLocationSettings = onOpenLocationSettings
                                )
                                WidgetType.GOOGLE_MAPS_NAV -> GoogleMapsNavWidgetContent(
                                    gps = gpsTelemetry,
                                    onOpenMaps = { systemMonitor.openGoogleMaps() },
                                    onNavigateQuery = { q -> systemMonitor.startGoogleNavigation(q) }
                                )
                                WidgetType.MEDIA_CONTROL -> MediaControlWidgetContent(
                                    telemetry = telemetry,
                                    onPrevious = onMediaPrev,
                                    onPlayPause = onMediaPlayPause,
                                    onNext = onMediaNext,
                                    onVolumeChange = onVolumeChange,
                                    onToggleMute = onToggleMute,
                                    onOpenMusicApp = { systemMonitor.openMusicApp() }
                                )
                                WidgetType.SYSTEM_STATS -> SystemStatsWidgetContent(
                                    telemetry = telemetry,
                                    isBoosting = isBoosting,
                                    onBoost = onBoostSystem
                                )
                                WidgetType.QUICK_TOGGLES -> QuickTogglesWidgetContent(
                                    onWifi = { systemMonitor.openWifiSettings() },
                                    onBluetooth = { systemMonitor.openBluetoothSettings() },
                                    onDisplay = { systemMonitor.openDisplaySettings() },
                                    onSound = { systemMonitor.openSoundSettings() },
                                    onSettings = onOpenSettings,
                                    onRefreshApps = onRefreshApps
                                )
                                WidgetType.FAVORITES_GRID -> FavoritesGridWidgetContent(
                                    apps = pinnedApps,
                                    iconShape = iconShape,
                                    iconSizeDp = iconSizeDp,
                                    onLaunchApp = onLaunchApp,
                                    onOpenAllApps = onOpenAllApps
                                )
                                WidgetType.TRIP_TIMER -> TripTimerWidgetContent(
                                    state = tripTimers[widget.id] ?: TripTimerState(),
                                    onToggle = { onToggleTripTimer(widget.id) },
                                    onReset = { onResetTripTimer(widget.id) }
                                )
                                WidgetType.QUICK_NOTE -> QuickNoteWidgetContent(
                                    noteText = widget.noteContent,
                                    onSaveNote = { onSaveNote(widget, it) }
                                )
                                WidgetType.ANDROID_SYSTEM -> AndroidSystemWidgetContent(
                                    appWidgetId = widget.appWidgetId,
                                    label = widget.customLabel,
                                    widgetHostManager = widgetHostManager
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
