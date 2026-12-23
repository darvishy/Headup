package com.example

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LauncherTab
import com.example.data.OrientationMode
import com.example.ui.LauncherViewModel
import com.example.ui.SnackbarEvent
import com.example.ui.components.FloatingBottomDock
import com.example.ui.components.LandscapeSideRail
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.WidgetGallerySheet
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupWizardScreen
import com.example.ui.theme.ShetabLauncherTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onStart() {
        super.onStart()
        viewModel.widgetHostManager.startListening()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        viewModel.refreshPersianVoiceStatus()
        viewModel.refreshIconPacks()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.widgetHostManager.stopListening()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBars()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val orientationMode = settings.orientationEnum()

            LaunchedEffect(orientationMode) {
                requestedOrientation = when (orientationMode) {
                    OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                    OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ShetabLauncherTheme(
                    themeMode = settings.themeModeEnum(),
                    accentPalette = settings.accentEnum()
                ) {
                    ShetabLauncherRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ShetabLauncherRoot(viewModel: LauncherViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val widgets by viewModel.widgets.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isEditMode by viewModel.isEditMode.collectAsStateWithLifecycle()
    val showWidgetGallery by viewModel.showWidgetGallery.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val gpsTelemetry by viewModel.gpsTelemetry.collectAsStateWithLifecycle()
    val vehicleLighting by viewModel.vehicleLighting.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val filteredApps by viewModel.filteredApps.collectAsStateWithLifecycle()
    val pinnedApps by viewModel.pinnedApps.collectAsStateWithLifecycle()
    val isLoadingApps by viewModel.isLoadingApps.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val appFilter by viewModel.appFilter.collectAsStateWithLifecycle()
    val appSort by viewModel.appSort.collectAsStateWithLifecycle()
    val tripTimers by viewModel.tripTimers.collectAsStateWithLifecycle()
    val customWallpaper by viewModel.customWallpaperBitmap.collectAsStateWithLifecycle()
    val isBoosting by viewModel.isBoosting.collectAsStateWithLifecycle()
    val isSetupWizardCompleted by viewModel.isSetupWizardCompleted.collectAsStateWithLifecycle()
    val selectedVehicle by viewModel.selectedVehicle.collectAsStateWithLifecycle()
    val selectedVehicleColor by viewModel.selectedVehicleColor.collectAsStateWithLifecycle()
    val persianVoiceStatus by viewModel.persianVoiceStatus.collectAsStateWithLifecycle()
    val speedAlertsEnabled by viewModel.speedAlertsEnabled.collectAsStateWithLifecycle()
    val appIconShape by viewModel.appIconShape.collectAsStateWithLifecycle()
    val appIconSizeDp by viewModel.appIconSizeDp.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Pending Android system AppWidget binding state
    var pendingWidgetId by remember { mutableStateOf(-1) }
    var pendingWidgetInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }

    val configureWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val info = pendingWidgetInfo
        pendingWidgetId = -1
        pendingWidgetInfo = null
        if (result.resultCode == Activity.RESULT_OK && id >= 0 && info != null) {
            val label = info.loadLabel(context.packageManager)
            viewModel.addAndroidSystemWidget(id, label)
        } else if (id >= 0) {
            viewModel.widgetHostManager.deleteWidgetId(id)
        }
    }

    val bindWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val info = pendingWidgetInfo
        if (result.resultCode == Activity.RESULT_OK && id >= 0 && info != null) {
            if (info.configure != null) {
                val cfgIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                    component = info.configure
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                }
                val launched = runCatching { configureWidgetLauncher.launch(cfgIntent); true }.getOrDefault(false)
                if (!launched) {
                    val label = info.loadLabel(context.packageManager)
                    viewModel.addAndroidSystemWidget(id, label)
                    pendingWidgetId = -1
                    pendingWidgetInfo = null
                }
            } else {
                val label = info.loadLabel(context.packageManager)
                viewModel.addAndroidSystemWidget(id, label)
                pendingWidgetId = -1
                pendingWidgetInfo = null
            }
        } else {
            if (id >= 0) viewModel.widgetHostManager.deleteWidgetId(id)
            pendingWidgetId = -1
            pendingWidgetInfo = null
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshGps()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomWallpaperUri(uri.toString())
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { event ->
            when (event) {
                is SnackbarEvent.Message -> {
                    snackbarHostState.showSnackbar(
                        message = event.text,
                        duration = SnackbarDuration.Short
                    )
                }
                is SnackbarEvent.WidgetDeleted -> {
                    val res = snackbarHostState.showSnackbar(
                        message = "ویجت حذف شد",
                        actionLabel = "بازگردانی",
                        duration = SnackbarDuration.Short
                    )
                    if (res == SnackbarResult.ActionPerformed) {
                        viewModel.restoreWidget(event.widget)
                    } else if (event.widget.appWidgetId >= 0) {
                        viewModel.permanentlyReleaseSystemWidget(event.widget.appWidgetId)
                    }
                }
            }
        }
    }

    val glassAlpha = settings.glassOpacityPercent / 100f

    CompositionLocalProvider(
        com.example.data.LocalAppIconShape provides appIconShape,
        com.example.data.LocalAppIconSizeDp provides appIconSizeDp.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(
            wallpaperOption = settings.wallpaperEnum(),
            customBitmap = customWallpaper,
            performanceMode = settings.performanceMode
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWideMonitor = maxWidth >= 560.dp || maxWidth > maxHeight

            if (isWideMonitor) {
                // Wide landscape Android monitor / head-unit canonical layout with side dock rail
                Row(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LandscapeSideRail(
                        currentTab = currentTab,
                        pinnedApps = pinnedApps,
                        isEditMode = isEditMode,
                        glassAlpha = glassAlpha,
                        iconShape = appIconShape,
                        iconSizeDp = appIconSizeDp,
                        onSelectTab = viewModel::selectTab,
                        onLaunchApp = viewModel::launchApp,
                        onOpenWidgetGallery = { viewModel.setWidgetGalleryVisible(true) },
                        onToggleEditMode = viewModel::toggleEditMode,
                        onCycleOrientation = viewModel::cycleOrientationMode
                    )

                    LauncherTabHost(
                        currentTab = currentTab,
                        bottomContentPadding = 10.dp,
                        appIconShape = appIconShape,
                        appIconSizeDp = appIconSizeDp,
                        viewModel = viewModel,
                        settings = settings,
                        widgets = widgets,
                        nowMillis = nowMillis,
                        telemetry = telemetry,
                        gpsTelemetry = gpsTelemetry,
                        vehicleLighting = vehicleLighting,
                        weatherState = weatherState,
                        pinnedApps = pinnedApps,
                        filteredApps = filteredApps,
                        isLoadingApps = isLoadingApps,
                        searchQuery = searchQuery,
                        appFilter = appFilter,
                        appSort = appSort,
                        tripTimers = tripTimers,
                        isBoosting = isBoosting,
                        isEditMode = isEditMode,
                        glassAlpha = glassAlpha,
                        onRequestLocationPermission = {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        onPickCustomWallpaper = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            } else {
                // Portrait / handheld layout with floating bottom dock (no top bar)
                Box(modifier = Modifier.fillMaxSize()) {
                    LauncherTabHost(
                        currentTab = currentTab,
                        bottomContentPadding = 104.dp,
                        appIconShape = appIconShape,
                        appIconSizeDp = appIconSizeDp,
                        viewModel = viewModel,
                        settings = settings,
                        widgets = widgets,
                        nowMillis = nowMillis,
                        telemetry = telemetry,
                        gpsTelemetry = gpsTelemetry,
                        vehicleLighting = vehicleLighting,
                        weatherState = weatherState,
                        pinnedApps = pinnedApps,
                        filteredApps = filteredApps,
                        isLoadingApps = isLoadingApps,
                        searchQuery = searchQuery,
                        appFilter = appFilter,
                        appSort = appSort,
                        tripTimers = tripTimers,
                        isBoosting = isBoosting,
                        isEditMode = isEditMode,
                        glassAlpha = glassAlpha,
                        onRequestLocationPermission = {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        onPickCustomWallpaper = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxSize().padding(top = 6.dp)
                    )

                    FloatingBottomDock(
                        currentTab = currentTab,
                        pinnedApps = pinnedApps,
                        glassAlpha = glassAlpha,
                        iconShape = appIconShape,
                        iconSizeDp = appIconSizeDp,
                        onSelectTab = viewModel::selectTab,
                        onLaunchApp = viewModel::launchApp,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isWideMonitor) 16.dp else 94.dp, start = 16.dp, end = 16.dp)
            )
        }

        AnimatedVisibility(
            visible = !isSetupWizardCompleted,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(280))
        ) {
            SetupWizardScreen(
                settings = settings,
                gpsTelemetry = gpsTelemetry,
                selectedVehicle = selectedVehicle,
                selectedVehicleColor = selectedVehicleColor,
                persianVoiceStatus = persianVoiceStatus,
                speedAlertsEnabled = speedAlertsEnabled,
                onSelectOrientationMode = viewModel::setOrientationMode,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectAccent = viewModel::setAccentPalette,
                onSetDefaultHome = { viewModel.appScanner.openDefaultHomeSettings() },
                onSelectVehicle = viewModel::setSelectedVehicle,
                onSelectVehicleColor = viewModel::setSelectedVehicleColor,
                onSelectHeadlightMode = viewModel::setHeadlightMode,
                onRequestLocationPermission = {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                onToggleWelcomeVoice = viewModel::setWelcomeVoiceEnabled,
                onToggleSpeedAlerts = viewModel::setSpeedAlertsEnabled,
                onInstallPersianVoice = viewModel::installPersianVoicePack,
                onComplete = viewModel::completeSetupWizard
            )
        }
    }
    }

    if (showWidgetGallery) {
        WidgetGallerySheet(
            existingWidgets = widgets,
            widgetHostManager = viewModel.widgetHostManager,
            onDismiss = { viewModel.setWidgetGalleryVisible(false) },
            onSelectBuiltinWidget = { type -> viewModel.addBuiltinWidget(type) },
            onSelectSystemWidget = { providerInfo ->
                val newId = viewModel.widgetHostManager.allocateWidgetId()
                val bound = viewModel.widgetHostManager.tryBindWidget(newId, providerInfo)
                if (bound) {
                    if (providerInfo.configure != null) {
                        pendingWidgetId = newId
                        pendingWidgetInfo = providerInfo
                        val cfgIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                            component = providerInfo.configure
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, newId)
                        }
                        val ok = runCatching { configureWidgetLauncher.launch(cfgIntent); true }.getOrDefault(false)
                        if (!ok) {
                            val label = providerInfo.loadLabel(context.packageManager)
                            viewModel.addAndroidSystemWidget(newId, label)
                            pendingWidgetId = -1
                            pendingWidgetInfo = null
                        }
                    } else {
                        val label = providerInfo.loadLabel(context.packageManager)
                        viewModel.addAndroidSystemWidget(newId, label)
                    }
                } else {
                    pendingWidgetId = newId
                    pendingWidgetInfo = providerInfo
                    val bindIntent = viewModel.widgetHostManager.createBindIntent(newId, providerInfo)
                    runCatching { bindWidgetLauncher.launch(bindIntent) }
                        .onFailure {
                            viewModel.widgetHostManager.deleteWidgetId(newId)
                            pendingWidgetId = -1
                            pendingWidgetInfo = null
                        }
                }
            }
        )
    }
}

@Composable
private fun LauncherTabHost(
    currentTab: LauncherTab,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    appIconShape: com.example.data.AppIconShape,
    appIconSizeDp: Int,
    viewModel: LauncherViewModel,
    settings: com.example.data.LauncherSettingsEntity,
    widgets: List<com.example.data.DashboardWidgetEntity>,
    nowMillis: Long,
    telemetry: com.example.data.SystemTelemetry,
    gpsTelemetry: com.example.data.GpsTelemetry,
    vehicleLighting: com.example.data.VehicleLightingState,
    weatherState: com.example.data.WeatherState,
    pinnedApps: List<com.example.data.InstalledApp>,
    filteredApps: List<com.example.data.InstalledApp>,
    isLoadingApps: Boolean,
    searchQuery: String,
    appFilter: com.example.data.AppFilter,
    appSort: com.example.data.AppSort,
    tripTimers: Map<Int, com.example.ui.TripTimerState>,
    isBoosting: Boolean,
    isEditMode: Boolean,
    glassAlpha: Float,
    onRequestLocationPermission: () -> Unit,
    onPickCustomWallpaper: () -> Unit,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = currentTab,
        animationSpec = tween(durationMillis = if (settings.performanceMode) 0 else 180),
        modifier = modifier.fillMaxWidth(),
        label = "launcher_tab"
    ) { tab ->
        when (tab) {
            LauncherTab.DASHBOARD -> {
                val selectedVehicle by viewModel.selectedVehicle.collectAsStateWithLifecycle()
                val selectedVehicleColor by viewModel.selectedVehicleColor.collectAsStateWithLifecycle()
                DashboardScreen(
                    widgets = widgets,
                    settings = settings,
                    nowMillis = nowMillis,
                    telemetry = telemetry,
                    gpsTelemetry = gpsTelemetry,
                    vehicleLighting = vehicleLighting,
                    selectedVehicle = selectedVehicle,
                    selectedVehicleColor = selectedVehicleColor,
                    iconShape = appIconShape,
                    iconSizeDp = appIconSizeDp,
                    weatherState = weatherState,
                pinnedApps = pinnedApps,
                tripTimers = tripTimers,
                isBoosting = isBoosting,
                isEditMode = isEditMode,
                bottomContentPadding = bottomContentPadding,
                systemMonitor = viewModel.systemMonitor,
                widgetHostManager = viewModel.widgetHostManager,
                onEnterEditMode = { viewModel.setEditMode(true) },
                onExitEditMode = { viewModel.setEditMode(false) },
                onOpenWidgetGallery = { viewModel.setWidgetGalleryVisible(true) },
                onOpenAllApps = { viewModel.selectTab(LauncherTab.APPS) },
                onOpenSettings = { viewModel.selectTab(LauncherTab.SETTINGS) },
                onRefreshApps = viewModel::refreshInstalledApps,
                onRefreshWeather = viewModel::refreshWeather,
                onLaunchApp = viewModel::launchApp,
                onCycleHeadlightMode = viewModel::cycleHeadlightMode,
                onRequestLocationPermission = onRequestLocationPermission,
                onOpenLocationSettings = { viewModel.gpsTracker.openLocationSettings() },
                onMediaPrev = viewModel::mediaPrevious,
                onMediaPlayPause = viewModel::mediaPlayPause,
                onMediaNext = viewModel::mediaNext,
                onVolumeChange = viewModel::setVolumePercent,
                onToggleMute = viewModel::toggleMute,
                onBoostSystem = viewModel::boostSystem,
                onToggleTripTimer = viewModel::toggleTripTimer,
                onResetTripTimer = viewModel::resetTripTimer,
                onSaveNote = viewModel::updateWidgetNote,
                onMoveWidget = viewModel::moveWidget,
                onToggleSpan = viewModel::toggleWidgetSpan,
                onCycleSize = viewModel::cycleWidgetSize,
                onDeleteWidget = viewModel::deleteWidget
            )
            }
            LauncherTab.APPS -> AppDrawerScreen(
                apps = filteredApps,
                isLoading = isLoadingApps,
                searchQuery = searchQuery,
                activeFilter = appFilter,
                activeSort = appSort,
                columns = settings.drawerColumns,
                iconShape = appIconShape,
                iconSizeDp = appIconSizeDp,
                glassAlpha = glassAlpha,
                bottomContentPadding = bottomContentPadding,
                onBack = { viewModel.selectTab(LauncherTab.DASHBOARD) },
                onSearchChange = viewModel::updateSearchQuery,
                onSelectFilter = viewModel::selectAppFilter,
                onToggleSort = viewModel::toggleAppSort,
                onRefreshApps = viewModel::refreshInstalledApps,
                onLaunchApp = viewModel::launchApp,
                onTogglePin = viewModel::togglePinApp,
                onToggleFavorite = viewModel::toggleFavoriteApp,
                onOpenAppInfo = { viewModel.appScanner.openAppInfo(it) }
            )
            LauncherTab.SETTINGS -> {
                val persianVoiceStatus by viewModel.persianVoiceStatus.collectAsStateWithLifecycle()
                val speedAlertsEnabled by viewModel.speedAlertsEnabled.collectAsStateWithLifecycle()
                val selectedVehicle by viewModel.selectedVehicle.collectAsStateWithLifecycle()
                val selectedVehicleColor by viewModel.selectedVehicleColor.collectAsStateWithLifecycle()
                val installedIconPacks by viewModel.installedIconPacks.collectAsStateWithLifecycle()
                val selectedIconPackPackage by viewModel.selectedIconPackPackage.collectAsStateWithLifecycle()
                SettingsScreen(
                    settings = settings,
                    vehicleLighting = vehicleLighting,
                    selectedVehicle = selectedVehicle,
                    selectedVehicleColor = selectedVehicleColor,
                    selectedIconShape = appIconShape,
                    selectedIconSizeDp = appIconSizeDp,
                    installedIconPacks = installedIconPacks,
                    selectedIconPackPackage = selectedIconPackPackage,
                    persianVoiceStatus = persianVoiceStatus,
                    speedAlertsEnabled = speedAlertsEnabled,
                    bottomContentPadding = bottomContentPadding,
                    onBack = { viewModel.selectTab(LauncherTab.DASHBOARD) },
                    onSetDefaultHome = { viewModel.appScanner.openDefaultHomeSettings() },
                    onOpenWidgetGallery = { viewModel.setWidgetGalleryVisible(true) },
                    onEnterEditMode = {
                        viewModel.selectTab(LauncherTab.DASHBOARD)
                        viewModel.setEditMode(true)
                    },
                    onSelectOrientationMode = viewModel::setOrientationMode,
                    onSelectHeadlightMode = viewModel::setHeadlightMode,
                    onSelectVehicle = viewModel::setSelectedVehicle,
                    onSelectVehicleColor = viewModel::setSelectedVehicleColor,
                    onSelectIconShape = viewModel::setAppIconShape,
                    onChangeIconSizeDp = viewModel::setAppIconSizeDp,
                    onSelectIconPack = viewModel::selectIconPack,
                    onRefreshIconPacks = viewModel::refreshIconPacks,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onSelectAccent = viewModel::setAccentPalette,
                    onSelectWallpaper = viewModel::setWallpaper,
                    onPickCustomWallpaper = onPickCustomWallpaper,
                    onTogglePerformanceMode = viewModel::setPerformanceMode,
                    onToggleWelcomeVoice = viewModel::setWelcomeVoiceEnabled,
                    onReplayWelcomeVoice = viewModel::replayWelcomeAnnouncement,
                    onToggleSpeedAlerts = viewModel::setSpeedAlertsEnabled,
                    onTestSpeedAlert = viewModel::testSpeedAlert,
                    onRefreshPersianVoiceStatus = viewModel::refreshPersianVoiceStatus,
                    onInstallPersianVoice = viewModel::installPersianVoicePack,
                    onOpenTtsSettings = viewModel::openTtsSettings,
                    onToggle24HourClock = viewModel::setUse24HourClock,
                    onToggleShowSeconds = viewModel::setShowSeconds,
                    onChangeDrawerColumns = viewModel::setDrawerColumns,
                    onChangeGlassOpacity = viewModel::setGlassOpacity,
                    onResetDashboard = viewModel::resetDashboard,
                    onReopenSetupWizard = viewModel::reopenSetupWizard
                )
            }
        }
    }
}
