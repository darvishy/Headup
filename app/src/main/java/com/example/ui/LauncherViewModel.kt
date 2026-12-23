package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentPalette
import com.example.data.AppFilter
import com.example.data.AppPreferenceEntity
import com.example.data.AppSort
import com.example.data.DashboardWidgetEntity
import com.example.data.GpsTelemetry
import com.example.data.HeadlightMode
import com.example.data.InstalledApp
import com.example.data.LauncherDatabase
import com.example.data.LauncherRepository
import com.example.data.LauncherSettingsEntity
import com.example.data.LauncherTab
import com.example.data.OrientationMode
import com.example.data.SystemTelemetry
import com.example.data.ThemeMode
import com.example.data.VehicleLightingState
import com.example.data.WallpaperOption
import com.example.data.WeatherState
import com.example.data.WeatherStatus
import com.example.data.WidgetSize
import com.example.data.WidgetSpan
import com.example.data.WidgetType
import com.example.system.AppScanner
import com.example.system.CabinAnnouncementManager
import com.example.system.GpsSpeedTracker
import com.example.system.SystemMonitorHelper
import com.example.system.VehicleLightingMonitor
import com.example.system.WeatherRepository
import com.example.system.WidgetHostManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TripTimerState(
    val elapsedMs: Long = 0L,
    val isRunning: Boolean = false
)

sealed interface SnackbarEvent {
    data class Message(val text: String) : SnackbarEvent
    data class WidgetDeleted(val widget: DashboardWidgetEntity) : SnackbarEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val database = LauncherDatabase.getInstance(application)
    private val repository = LauncherRepository(database.launcherDao())
    val appScanner = AppScanner(application)
    val systemMonitor = SystemMonitorHelper(application)
    val gpsTracker = GpsSpeedTracker(application)
    val lightingMonitor = VehicleLightingMonitor(application)
    val weatherRepository = WeatherRepository()
    val cabinAnnouncer = CabinAnnouncementManager(application)
    private val speedAlertMonitor = com.example.system.SpeedAlertMonitor()
    private val speedAlertPrefs = application.getSharedPreferences("shetab_speed_alerts", android.content.Context.MODE_PRIVATE)
    val widgetHostManager = WidgetHostManager(application)

    private val _currentTab = MutableStateFlow(LauncherTab.DASHBOARD)
    val currentTab: StateFlow<LauncherTab> = _currentTab.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _showWidgetGallery = MutableStateFlow(false)
    val showWidgetGallery: StateFlow<Boolean> = _showWidgetGallery.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _appFilter = MutableStateFlow(AppFilter.ALL)
    val appFilter: StateFlow<AppFilter> = _appFilter.asStateFlow()

    private val _appSort = MutableStateFlow(AppSort.NAME)
    val appSort: StateFlow<AppSort> = _appSort.asStateFlow()

    private val _rawInstalledApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _telemetry = MutableStateFlow(systemMonitor.readTelemetry())
    val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

    private val _gpsTrigger = MutableStateFlow(0)
    val gpsTelemetry: StateFlow<GpsTelemetry> = _gpsTrigger
        .flatMapLatest { gpsTracker.observeSpeed() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GpsTelemetry()
        )

    val vehicleLighting: StateFlow<VehicleLightingState> = lightingMonitor.observeLighting()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = lightingMonitor.readCurrentState()
        )

    private val _weatherState = MutableStateFlow(WeatherState())
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    private val _persianVoiceStatus = MutableStateFlow(com.example.system.PersianVoiceStatus.CHECKING)
    val persianVoiceStatus: StateFlow<com.example.system.PersianVoiceStatus> = _persianVoiceStatus.asStateFlow()

    private val _speedAlertsEnabled = MutableStateFlow(
        speedAlertPrefs.getBoolean("speed_alerts_enabled", true)
    )
    val speedAlertsEnabled: StateFlow<Boolean> = _speedAlertsEnabled.asStateFlow()

    private val _selectedVehicle = MutableStateFlow(
        com.example.data.VehicleModel.fromName(
            speedAlertPrefs.getString("selected_vehicle_model", com.example.data.VehicleModel.PEUGEOT_405.name)
        )
    )
    val selectedVehicle: StateFlow<com.example.data.VehicleModel> = _selectedVehicle.asStateFlow()

    private val _selectedVehicleColor = MutableStateFlow(
        com.example.data.VehicleColor.fromName(
            speedAlertPrefs.getString("selected_vehicle_color", com.example.data.VehicleColor.SILVER.name)
        )
    )
    val selectedVehicleColor: StateFlow<com.example.data.VehicleColor> = _selectedVehicleColor.asStateFlow()

    private val _appIconShape = MutableStateFlow(
        com.example.data.AppIconShape.fromName(
            speedAlertPrefs.getString("app_icon_shape", com.example.data.AppIconShape.ROUNDED_SQUARE.name)
        )
    )
    val appIconShape: StateFlow<com.example.data.AppIconShape> = _appIconShape.asStateFlow()

    private val _appIconSizeDp = MutableStateFlow(
        speedAlertPrefs.getInt("app_icon_size_dp", 52).coerceIn(32, 88)
    )
    val appIconSizeDp: StateFlow<Int> = _appIconSizeDp.asStateFlow()

    private val _installedIconPacks = MutableStateFlow<List<com.example.system.InstalledIconPack>>(emptyList())
    val installedIconPacks: StateFlow<List<com.example.system.InstalledIconPack>> = _installedIconPacks.asStateFlow()

    private val _selectedIconPackPackage = MutableStateFlow(
        speedAlertPrefs.getString("selected_icon_pack_package", null)?.takeIf { it.isNotBlank() }
    )
    val selectedIconPackPackage: StateFlow<String?> = _selectedIconPackPackage.asStateFlow()

    private val _isSetupWizardCompleted = MutableStateFlow(
        speedAlertPrefs.getBoolean("setup_wizard_completed", false)
    )
    val isSetupWizardCompleted: StateFlow<Boolean> = _isSetupWizardCompleted.asStateFlow()

    private val hasPlayedWelcome = AtomicBoolean(false)
    private var lastWeatherCoords: Pair<Double, Double>? = null

    private val _tripTimers = MutableStateFlow<Map<Int, TripTimerState>>(emptyMap())
    val tripTimers: StateFlow<Map<Int, TripTimerState>> = _tripTimers.asStateFlow()

    private val _customWallpaperBitmap = MutableStateFlow<Bitmap?>(null)
    val customWallpaperBitmap: StateFlow<Bitmap?> = _customWallpaperBitmap.asStateFlow()

    private val _isBoosting = MutableStateFlow(false)
    val isBoosting: StateFlow<Boolean> = _isBoosting.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<SnackbarEvent>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<SnackbarEvent> = _snackbarEvents.asSharedFlow()

    val widgets: StateFlow<List<DashboardWidgetEntity>> = repository.widgets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val settings: StateFlow<LauncherSettingsEntity> = repository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LauncherSettingsEntity()
        )

    private val appPrefs: StateFlow<Map<String, AppPreferenceEntity>> = repository.appPreferences
        .combine(_rawInstalledApps) { prefs, _ -> prefs.associateBy { it.packageName } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    val allApps: StateFlow<List<InstalledApp>> = combine(_rawInstalledApps, appPrefs) { raw, prefs ->
        raw.map { app ->
            val pref = prefs[app.packageName]
            app.copy(
                isPinned = pref?.isPinned ?: false,
                isFavorite = pref?.isFavorite ?: false,
                launchCount = pref?.launchCount ?: 0,
                lastLaunchedAt = pref?.lastLaunchedAt ?: 0L
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredApps: StateFlow<List<InstalledApp>> = combine(
        allApps,
        _searchQuery,
        _appFilter,
        _appSort
    ) { apps, query, filter, sort ->
        val cleanQuery = query.trim().lowercase()
        val filtered = apps.filter { app ->
            val matchesQuery = cleanQuery.isEmpty() ||
                app.label.lowercase().contains(cleanQuery) ||
                app.packageName.lowercase().contains(cleanQuery)
            val matchesFilter = when (filter) {
                AppFilter.ALL -> true
                AppFilter.FAVORITES -> app.isFavorite || app.isPinned
                AppFilter.RECENT -> app.lastLaunchedAt > 0L
            }
            matchesQuery && matchesFilter
        }
        when {
            filter == AppFilter.RECENT -> filtered.sortedByDescending { it.lastLaunchedAt }
            sort == AppSort.MOST_USED -> filtered.sortedWith(
                compareByDescending<InstalledApp> { it.launchCount }.thenBy { it.label.lowercase() }
            )
            else -> filtered.sortedBy { it.label.lowercase() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val pinnedApps: StateFlow<List<InstalledApp>> = combine(allApps, repository.appPreferences) { apps, prefs ->
        val orderMap = prefs.associate { it.packageName to it.pinOrder }
        val pinned = apps.filter { it.isPinned }.sortedBy { orderMap[it.packageName] ?: 999 }
        if (pinned.isNotEmpty()) {
            pinned
        } else {
            apps.take(5)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultsSeeded()
        }
        refreshIconPacks()
        refreshInstalledApps()
        startClockLoop()
        startTelemetryLoop()
        startWeatherLoop()
        observeCustomWallpaper()
        refreshPersianVoiceStatus()
        startSpeedAlertLoop()
        if (_isSetupWizardCompleted.value) {
            triggerFirstStartWelcomeAnnouncement()
        }
    }

    private fun startSpeedAlertLoop() {
        viewModelScope.launch {
            gpsTelemetry.collect { gps ->
                val triggered = speedAlertMonitor.onTelemetry(
                    telemetry = gps,
                    enabled = _speedAlertsEnabled.value
                ) ?: return@collect
                _snackbarEvents.tryEmit(
                    SnackbarEvent.Message("سرعت ${triggered.thresholdKmh} کیلومتر: ${triggered.message}")
                )
                cabinAnnouncer.speakSpeedAlert(message = triggered.message)
            }
        }
    }

    private fun startWeatherLoop() {
        viewModelScope.launch {
            while (true) {
                refreshWeatherInternal(showLoading = _weatherState.value.status != WeatherStatus.READY)
                delay(20 * 60 * 1000L)
            }
        }
        viewModelScope.launch {
            gpsTelemetry.collect { gps ->
                val lat = gps.latitude
                val lon = gps.longitude
                if (lat != null && lon != null) {
                    val prev = lastWeatherCoords
                    val movedFar = prev == null ||
                        kotlin.math.abs(prev.first - lat) > 0.08 ||
                        kotlin.math.abs(prev.second - lon) > 0.08
                    if (movedFar) {
                        lastWeatherCoords = lat to lon
                        refreshWeatherInternal(showLoading = false)
                    }
                }
            }
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            refreshWeatherInternal(showLoading = true)
        }
    }

    private suspend fun refreshWeatherInternal(showLoading: Boolean) {
        if (showLoading) {
            _weatherState.value = _weatherState.value.copy(status = WeatherStatus.LOADING)
        }
        val gps = gpsTelemetry.value
        val result = weatherRepository.fetchCurrentWeather(
            latitude = gps.latitude,
            longitude = gps.longitude
        )
        // Preserve previous valid reading if transient refresh fails
        if (result.status == WeatherStatus.READY || _weatherState.value.status != WeatherStatus.READY) {
            _weatherState.value = result
        }
    }

    private fun triggerFirstStartWelcomeAnnouncement() {
        if (!hasPlayedWelcome.compareAndSet(false, true)) return
        viewModelScope.launch {
            val cfg = runCatching { repository.settings.first() }.getOrDefault(LauncherSettingsEntity())
            if (!cfg.welcomeVoiceEnabled) return@launch
            // Briefly wait so live weather can be included right in the cabin greeting
            val deadline = System.currentTimeMillis() + 3000L
            while (_weatherState.value.status == WeatherStatus.LOADING && System.currentTimeMillis() < deadline) {
                delay(180L)
            }
            cabinAnnouncer.announceWelcome(
                weather = _weatherState.value,
                onNotice = { msg -> _snackbarEvents.tryEmit(SnackbarEvent.Message(msg)) }
            )
        }
    }

    fun replayWelcomeAnnouncement() {
        viewModelScope.launch {
            cabinAnnouncer.announceWelcome(
                weather = _weatherState.value,
                onNotice = { msg -> _snackbarEvents.tryEmit(SnackbarEvent.Message(msg)) }
            )
        }
    }

    fun setWelcomeVoiceEnabled(enabled: Boolean) = updateSettings { it.copy(welcomeVoiceEnabled = enabled) }

    fun setSpeedAlertsEnabled(enabled: Boolean) {
        _speedAlertsEnabled.value = enabled
        speedAlertPrefs.edit().putBoolean("speed_alerts_enabled", enabled).apply()
        if (!enabled) speedAlertMonitor.reset()
    }

    fun setSelectedVehicle(model: com.example.data.VehicleModel) {
        _selectedVehicle.value = model
        speedAlertPrefs.edit().putString("selected_vehicle_model", model.name).apply()
        _snackbarEvents.tryEmit(
            SnackbarEvent.Message("خودروی داشبورد به ${model.displayNameFa} تغییر کرد")
        )
    }

    fun setSelectedVehicleColor(color: com.example.data.VehicleColor) {
        _selectedVehicleColor.value = color
        speedAlertPrefs.edit().putString("selected_vehicle_color", color.name).apply()
        _snackbarEvents.tryEmit(
            SnackbarEvent.Message("رنگ خودرو به «${color.labelFa}» تغییر کرد")
        )
    }

    fun testSpeedAlert(thresholdKmh: Int) {
        val rule = com.example.system.SpeedAlertMonitor.ruleFor(thresholdKmh) ?: return
        viewModelScope.launch {
            _snackbarEvents.tryEmit(
                SnackbarEvent.Message("تست هشدار ${rule.thresholdKmh}: ${rule.message}")
            )
            cabinAnnouncer.speakSpeedAlert(
                message = rule.message,
                onNotice = { msg -> _snackbarEvents.tryEmit(SnackbarEvent.Message(msg)) }
            )
        }
    }

    fun refreshPersianVoiceStatus() {
        viewModelScope.launch {
            _persianVoiceStatus.value = cabinAnnouncer.checkPersianVoiceStatus()
        }
    }

    fun installPersianVoicePack() {
        val opened = cabinAnnouncer.openInstallPersianVoiceData()
        if (!opened) {
            _snackbarEvents.tryEmit(
                SnackbarEvent.Message("امکان باز کردن صفحه دانلود بسته گفتار فارسی نبود")
            )
        }
    }

    fun openTtsSettings() {
        val opened = cabinAnnouncer.openTtsSettings()
        if (!opened) {
            _snackbarEvents.tryEmit(
                SnackbarEvent.Message("امکان باز کردن تنظیمات گفتار اندروید نبود")
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        cabinAnnouncer.shutdown()
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (true) {
                val snap = withContext(Dispatchers.IO) { systemMonitor.readTelemetry() }
                _telemetry.value = snap
                delay(3000L)
            }
        }
    }

    private fun observeCustomWallpaper() {
        viewModelScope.launch {
            var lastUri: String? = null
            settings.collect { cfg ->
                if (cfg.customWallpaperUri != lastUri) {
                    lastUri = cfg.customWallpaperUri
                    _customWallpaperBitmap.value = cfg.customWallpaperUri?.let { decodeScaledUri(it) }
                }
            }
        }
    }

    private suspend fun decodeScaledUri(uriString: String): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val uri = Uri.parse(uriString)
            val cr = getApplication<Application>().contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxDim = 1280
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull()
    }

    fun refreshIconPacks() {
        viewModelScope.launch {
            val packs = withContext(Dispatchers.IO) {
                appScanner.iconPackManager.discoverIconPacks()
            }
            _installedIconPacks.value = packs
            val active = _selectedIconPackPackage.value
            if (!active.isNullOrBlank() && packs.none { it.packageName == active }) {
                speedAlertPrefs.edit().remove("selected_icon_pack_package").apply()
                _selectedIconPackPackage.value = null
                appScanner.clearIconCache()
                refreshInstalledApps()
            }
        }
    }

    fun selectIconPack(packageName: String?) {
        val cleanPkg = packageName?.takeIf { it.isNotBlank() }
        if (cleanPkg != null && _installedIconPacks.value.none { it.packageName == cleanPkg }) {
            _snackbarEvents.tryEmit(SnackbarEvent.Message("این آیکن پک روی دستگاه پیدا نشد"))
            return
        }
        val previous = _selectedIconPackPackage.value
        if (previous == cleanPkg) return
        speedAlertPrefs.edit().apply {
            if (cleanPkg == null) remove("selected_icon_pack_package")
            else putString("selected_icon_pack_package", cleanPkg)
        }.apply()
        _selectedIconPackPackage.value = cleanPkg
        appScanner.clearIconCache()
        refreshInstalledApps()
        val label = cleanPkg?.let { pkg ->
            _installedIconPacks.value.firstOrNull { it.packageName == pkg }?.label
        }
        val msg = if (label != null) "آیکن پک «$label» فعال شد" else "آیکن‌های پیش‌فرض سیستم فعال شد"
        _snackbarEvents.tryEmit(SnackbarEvent.Message(msg))
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val list = appScanner.loadInstalledApps(_selectedIconPackPackage.value)
            _rawInstalledApps.value = list
            _isLoadingApps.value = false
        }
    }

    fun refreshGps() {
        _gpsTrigger.update { it + 1 }
    }

    fun selectTab(tab: LauncherTab) {
        _currentTab.value = tab
        if (tab != LauncherTab.DASHBOARD) {
            _isEditMode.value = false
        }
    }

    fun toggleEditMode() {
        _isEditMode.update { !it }
    }

    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
    }

    fun setWidgetGalleryVisible(visible: Boolean) {
        _showWidgetGallery.value = visible
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectAppFilter(filter: AppFilter) {
        _appFilter.value = filter
    }

    fun toggleAppSort() {
        _appSort.update { if (it == AppSort.NAME) AppSort.MOST_USED else AppSort.NAME }
    }

    fun launchApp(app: InstalledApp) {
        val ok = appScanner.launchApp(app)
        if (ok) {
            viewModelScope.launch { repository.recordAppLaunch(app.packageName) }
        } else {
            _snackbarEvents.tryEmit(SnackbarEvent.Message("امکان اجرای ${app.label} وجود ندارد"))
        }
    }

    fun togglePinApp(app: InstalledApp) {
        viewModelScope.launch {
            repository.togglePinApp(app.packageName)
            val msg = if (!app.isPinned) "${app.label} به داک سریع پین شد" else "${app.label} از داک برداشته شد"
            _snackbarEvents.tryEmit(SnackbarEvent.Message(msg))
        }
    }

    fun toggleFavoriteApp(app: InstalledApp) {
        viewModelScope.launch {
            repository.toggleFavoriteApp(app.packageName)
            val msg = if (!app.isFavorite) "${app.label} نشان‌دار شد" else "نشان ${app.label} برداشته شد"
            _snackbarEvents.tryEmit(SnackbarEvent.Message(msg))
        }
    }

    fun addBuiltinWidget(type: WidgetType) {
        viewModelScope.launch {
            val current = widgets.value
            if (!type.isRepeatable && current.any { it.typeEnum() == type }) {
                _snackbarEvents.tryEmit(SnackbarEvent.Message("این ویجت قبلاً به داشبورد اضافه شده است"))
                return@launch
            }
            repository.addWidget(type = type, currentCount = current.size)
            _showWidgetGallery.value = false
            _currentTab.value = LauncherTab.DASHBOARD
            _snackbarEvents.tryEmit(SnackbarEvent.Message("ویجت «${type.titleFa}» اضافه شد"))
        }
    }

    fun addAndroidSystemWidget(appWidgetId: Int, label: String) {
        viewModelScope.launch {
            repository.addWidget(
                type = WidgetType.ANDROID_SYSTEM,
                currentCount = widgets.value.size,
                appWidgetId = appWidgetId,
                customLabel = label
            )
            _showWidgetGallery.value = false
            _currentTab.value = LauncherTab.DASHBOARD
            _snackbarEvents.tryEmit(SnackbarEvent.Message("ویجت سیستم «$label» اضافه شد"))
        }
    }

    fun deleteWidget(widget: DashboardWidgetEntity) {
        viewModelScope.launch {
            repository.deleteWidget(widget)
            _snackbarEvents.tryEmit(SnackbarEvent.WidgetDeleted(widget))
        }
    }

    fun permanentlyReleaseSystemWidget(appWidgetId: Int) {
        if (appWidgetId >= 0) {
            widgetHostManager.deleteWidgetId(appWidgetId)
        }
    }

    fun restoreWidget(widget: DashboardWidgetEntity) {
        viewModelScope.launch {
            repository.restoreWidget(widget)
        }
    }

    fun moveWidget(index: Int, delta: Int) {
        val current = widgets.value
        val target = index + delta
        if (target !in current.indices) return
        viewModelScope.launch {
            repository.swapWidgets(current, index, target)
        }
    }

    fun toggleWidgetSpan(widget: DashboardWidgetEntity) {
        val newSpan = if (widget.spanEnum() == WidgetSpan.FULL) WidgetSpan.HALF else WidgetSpan.FULL
        viewModelScope.launch {
            repository.updateWidget(widget.copy(span = newSpan.name))
        }
    }

    fun cycleWidgetSize(widget: DashboardWidgetEntity) {
        val newSize = when (widget.sizeEnum()) {
            WidgetSize.COMPACT -> WidgetSize.MEDIUM
            WidgetSize.MEDIUM -> WidgetSize.LARGE
            WidgetSize.LARGE -> WidgetSize.COMPACT
        }
        viewModelScope.launch {
            repository.updateWidget(widget.copy(size = newSize.name))
        }
    }

    fun updateWidgetNote(widget: DashboardWidgetEntity, text: String) {
        viewModelScope.launch {
            repository.updateWidget(widget.copy(noteContent = text))
        }
    }

    fun resetDashboard() {
        viewModelScope.launch {
            widgets.value.filter { it.appWidgetId >= 0 }.forEach {
                widgetHostManager.deleteWidgetId(it.appWidgetId)
            }
            repository.resetDashboardWidgets()
            _isEditMode.value = false
            _snackbarEvents.tryEmit(SnackbarEvent.Message("چیدمان داشبورد به حالت پیش‌فرض بازگشت"))
        }
    }

    // System & Media Actions
    fun setVolumePercent(percent: Int) {
        systemMonitor.setMusicVolumePercent(percent)
        _telemetry.update { it.copy(volumePercent = percent, isMuted = percent == 0) }
    }

    fun toggleMute() {
        systemMonitor.toggleMute()
        viewModelScope.launch {
            delay(80)
            _telemetry.value = systemMonitor.readTelemetry()
        }
    }

    fun mediaPrevious() = systemMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun mediaPlayPause() = systemMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun mediaNext() = systemMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)

    fun boostSystem() {
        if (_isBoosting.value) return
        viewModelScope.launch {
            _isBoosting.value = true
            val before = _telemetry.value.ramUsedMb
            withContext(Dispatchers.IO) {
                systemMonitor.requestMemoryTrim()
                delay(450L)
            }
            val after = withContext(Dispatchers.IO) { systemMonitor.readTelemetry() }
            _telemetry.value = after
            _isBoosting.value = false
            val freed = (before - after.ramUsedMb).coerceAtLeast(0L)
            val msg = if (freed > 0L) {
                "بهینه‌سازی انجام شد ($freed مگابایت حافظه آزاد شد)"
            } else {
                "سیستم در وضعیت بهینه و پرسرعت است"
            }
            _snackbarEvents.tryEmit(SnackbarEvent.Message(msg))
        }
    }

    // Trip timer per widget
    fun toggleTripTimer(widgetId: Int) {
        _tripTimers.update { current ->
            val state = current[widgetId] ?: TripTimerState()
            current + (widgetId to state.copy(isRunning = !state.isRunning))
        }
        ensureTripTimerLoop()
    }

    fun resetTripTimer(widgetId: Int) {
        _tripTimers.update { current ->
            current + (widgetId to TripTimerState(elapsedMs = 0L, isRunning = false))
        }
    }

    private fun ensureTripTimerLoop() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (_tripTimers.value.values.any { it.isRunning }) {
                delay(250L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceAtLeast(0L)
                lastTick = now
                _tripTimers.update { map ->
                    map.mapValues { (_, st) ->
                        if (st.isRunning) st.copy(elapsedMs = st.elapsedMs + delta) else st
                    }
                }
            }
        }
    }

    // Settings
    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode.name) }
    fun setAccentPalette(accent: AccentPalette) = updateSettings { it.copy(accentPalette = accent.name) }
    fun setWallpaper(option: WallpaperOption) = updateSettings { it.copy(wallpaperOption = option.name) }
    fun setCustomWallpaperUri(uri: String) = updateSettings {
        it.copy(wallpaperOption = WallpaperOption.CUSTOM.name, customWallpaperUri = uri)
    }
    fun setPerformanceMode(enabled: Boolean) = updateSettings { it.copy(performanceMode = enabled) }
    fun setUse24HourClock(enabled: Boolean) = updateSettings { it.copy(use24HourClock = enabled) }
    fun setShowSeconds(enabled: Boolean) = updateSettings { it.copy(showSeconds = enabled) }
    fun setDrawerColumns(columns: Int) = updateSettings { it.copy(drawerColumns = columns.coerceIn(3, 7)) }
    fun setGlassOpacity(percent: Int) = updateSettings { it.copy(glassOpacityPercent = percent.coerceIn(45, 96)) }
    fun setOrientationMode(mode: OrientationMode) = updateSettings { it.copy(orientationMode = mode.name) }
    fun cycleOrientationMode() {
        val next = when (settings.value.orientationEnum()) {
            OrientationMode.LANDSCAPE -> OrientationMode.PORTRAIT
            OrientationMode.PORTRAIT -> OrientationMode.AUTO
            OrientationMode.AUTO -> OrientationMode.LANDSCAPE
        }
        setOrientationMode(next)
        _snackbarEvents.tryEmit(SnackbarEvent.Message("جهت صفحه: ${next.labelFa}"))
    }
    fun setHeadlightMode(mode: HeadlightMode) = updateSettings { it.copy(headlightMode = mode.name) }
    fun cycleHeadlightMode() {
        val next = when (settings.value.headlightModeEnum()) {
            HeadlightMode.AUTO -> HeadlightMode.ON
            HeadlightMode.ON -> HeadlightMode.OFF
            HeadlightMode.OFF -> HeadlightMode.AUTO
        }
        setHeadlightMode(next)
        val detail = when (next) {
            HeadlightMode.AUTO -> "خودکار (متصل به چراغ کوچک خودرو)"
            HeadlightMode.ON -> "روشن"
            HeadlightMode.OFF -> "خاموش"
        }
        _snackbarEvents.tryEmit(SnackbarEvent.Message("چراغ ویجت خودرو: $detail"))
    }

    fun setAppIconShape(shape: com.example.data.AppIconShape) {
        speedAlertPrefs.edit().putString("app_icon_shape", shape.name).apply()
        _appIconShape.value = shape
        _snackbarEvents.tryEmit(SnackbarEvent.Message("شکل آیکون برنامه‌ها: ${shape.labelFa}"))
    }

    fun setAppIconSizeDp(sizeDp: Int) {
        val clamped = sizeDp.coerceIn(32, 88)
        speedAlertPrefs.edit().putInt("app_icon_size_dp", clamped).apply()
        _appIconSizeDp.value = clamped
    }

    fun completeSetupWizard() {
        speedAlertPrefs.edit().putBoolean("setup_wizard_completed", true).apply()
        _isSetupWizardCompleted.value = true
        triggerFirstStartWelcomeAnnouncement()
    }

    fun reopenSetupWizard() {
        _isSetupWizardCompleted.value = false
    }

    private fun updateSettings(transform: (LauncherSettingsEntity) -> LauncherSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(transform(settings.value))
        }
    }
}
