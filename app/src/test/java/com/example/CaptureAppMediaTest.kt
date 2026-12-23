package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.AccentPalette
import com.example.data.AppFilter
import com.example.data.AppIconShape
import com.example.data.AppSort
import com.example.data.DashboardWidgetEntity
import com.example.data.GpsStatus
import com.example.data.GpsTelemetry
import com.example.data.InstalledApp
import com.example.data.LauncherSettingsEntity
import com.example.data.LauncherTab
import com.example.data.LightingSource
import com.example.data.LocalAppIconShape
import com.example.data.LocalAppIconSizeDp
import com.example.data.SystemTelemetry
import com.example.data.ThemeMode
import com.example.data.VehicleColor
import com.example.data.VehicleLightingState
import com.example.data.VehicleModel
import com.example.data.WallpaperOption
import com.example.data.WeatherCondition
import com.example.data.WeatherState
import com.example.data.WeatherStatus
import com.example.data.WidgetSize
import com.example.data.WidgetSpan
import com.example.data.WidgetType
import com.example.system.InstalledIconPack
import com.example.system.PersianVoiceStatus
import com.example.system.SystemMonitorHelper
import com.example.system.WidgetHostManager
import com.example.ui.components.LandscapeSideRail
import com.example.ui.components.WallpaperBackground
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ShetabLauncherTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

/**
 * Renders actual Jetpack Compose UI screens from the production app using Robolectric
 * native Skia/HarfBuzz graphics at 1920x1080 (w960dp-h540dp-xhdpi) so GitHub screenshots
 * and the teaser video come 100% from the real software environment.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w960dp-h540dp-xhdpi")
class CaptureAppMediaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val outputDir = File("build/media_capture").apply { mkdirs() }

    private fun defaultWidgets() = listOf(
        DashboardWidgetEntity(
            id = 1,
            widgetType = WidgetType.SPEEDOMETER.name,
            position = 0,
            span = WidgetSpan.FULL.name,
            size = WidgetSize.LARGE.name,
            customLabel = "سرعت‌سنج پژو ۴۰۵"
        ),
        DashboardWidgetEntity(
            id = 2,
            widgetType = WidgetType.GOOGLE_MAPS_NAV.name,
            position = 1,
            span = WidgetSpan.HALF.name,
            size = WidgetSize.LARGE.name,
            customLabel = "مسیریابی گوگل مپ"
        ),
        DashboardWidgetEntity(
            id = 3,
            widgetType = WidgetType.MEDIA_CONTROL.name,
            position = 2,
            span = WidgetSpan.HALF.name,
            size = WidgetSize.LARGE.name
        ),
        DashboardWidgetEntity(
            id = 4,
            widgetType = WidgetType.CLOCK_JALALI.name,
            position = 3,
            span = WidgetSpan.FULL.name,
            size = WidgetSize.MEDIUM.name,
            customLabel = "ساعت و وضعیت سیستم"
        )
    )

    private fun sampleNowMillis(): Long = Calendar.getInstance().apply {
        set(Calendar.YEAR, 2026)
        set(Calendar.MONTH, Calendar.DECEMBER)
        set(Calendar.DAY_OF_MONTH, 23)
        set(Calendar.HOUR_OF_DAY, 13)
        set(Calendar.MINUTE, 48)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    private fun sampleTelemetry(volumePercent: Int = 58) = SystemTelemetry(
        ramUsedPercent = 51,
        ramUsedMb = 4198L,
        ramTotalMb = 8192L,
        storageUsedPercent = 38,
        storageFreeGb = 42.6f,
        batteryPercent = 84,
        isCharging = false,
        networkLabel = "دیتا",
        isConnected = true,
        volumePercent = volumePercent,
        isMuted = false
    )

    private fun sampleWeather() = WeatherState(
        status = WeatherStatus.READY,
        temperatureC = 21f,
        humidityPercent = 36,
        windKmh = 12f,
        condition = WeatherCondition.PARTLY_CLOUDY,
        isDay = true,
        cityName = "تهران",
        updatedAtMillis = sampleNowMillis()
    )

    private fun renderAndSave(fileName: String, content: @Composable () -> Unit): Bitmap {
        var rootView: View? = null
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            rootView = LocalView.current
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalAppIconShape provides AppIconShape.ROUNDED_SQUARE,
                LocalAppIconSizeDp provides 54.dp
            ) {
                ShetabLauncherTheme(
                    themeMode = ThemeMode.DARK,
                    accentPalette = AccentPalette.CYAN
                ) {
                    content()
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(600L)
        composeRule.waitForIdle()

        val view = requireNotNull(rootView).rootView
        val w = view.width.takeIf { it > 0 } ?: 1920
        val h = view.height.takeIf { it > 0 } ?: 1080
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        val outFile = File(outputDir, fileName)
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        println("CAPTURED: ${outFile.absolutePath} (${w}x${h})")
        return bitmap
    }

    @Composable
    private fun LauncherShell(
        currentTab: LauncherTab,
        settings: LauncherSettingsEntity,
        pinnedApps: List<InstalledApp>,
        content: @Composable () -> Unit
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackground(
                wallpaperOption = settings.wallpaperEnum(),
                customBitmap = null,
                performanceMode = false
            )
            Row(modifier = Modifier.fillMaxSize()) {
                LandscapeSideRail(
                    currentTab = currentTab,
                    pinnedApps = pinnedApps,
                    isEditMode = false,
                    glassAlpha = settings.glassOpacityPercent / 100f,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    onSelectTab = {},
                    onLaunchApp = {},
                    onOpenWidgetGallery = {},
                    onToggleEditMode = {},
                    onCycleOrientation = {}
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    content()
                }
            }
        }
    }

    @Test
    fun captureDashboardPrimary() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val apps = TestIconFactory.buildSampleHeadUnitApps()
        val pinned = apps.filter { it.isPinned }
        val settings = LauncherSettingsEntity(drawerColumns = 6, glassOpacityPercent = 78)
        val sysMonitor = SystemMonitorHelper(context)
        val widgetHost = WidgetHostManager(context)
        val widgets = defaultWidgets()

        renderAndSave("02_dashboard.png") {
            LauncherShell(LauncherTab.DASHBOARD, settings, pinned) {
                DashboardScreen(
                    widgets = widgets,
                    settings = settings,
                    nowMillis = sampleNowMillis(),
                    telemetry = sampleTelemetry(58),
                    gpsTelemetry = GpsTelemetry(
                        status = GpsStatus.ACTIVE,
                        speedKmh = 86f,
                        maxSpeedKmh = 124f,
                        headingDegrees = 35f,
                        altitudeMeters = 1240.0,
                        accuracyMeters = 4f
                    ),
                    vehicleLighting = VehicleLightingState(
                        isSmallLightsOn = true,
                        source = LightingSource.HEAD_UNIT_ILL
                    ),
                    selectedVehicle = VehicleModel.PEUGEOT_405,
                    selectedVehicleColor = VehicleColor.SILVER,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    weatherState = sampleWeather(),
                    pinnedApps = pinned,
                    tripTimers = emptyMap(),
                    isBoosting = false,
                    isEditMode = false,
                    bottomContentPadding = 8.dp,
                    systemMonitor = sysMonitor,
                    widgetHostManager = widgetHost,
                    onEnterEditMode = {}, onExitEditMode = {}, onOpenWidgetGallery = {},
                    onOpenAllApps = {}, onOpenSettings = {}, onRefreshApps = {},
                    onRefreshWeather = {}, onLaunchApp = {}, onCycleHeadlightMode = {},
                    onRequestLocationPermission = {}, onOpenLocationSettings = {},
                    onMediaPrev = {}, onMediaPlayPause = {}, onMediaNext = {},
                    onVolumeChange = {}, onToggleMute = {}, onBoostSystem = {},
                    onToggleTripTimer = {}, onResetTripTimer = {}, onSaveNote = { _, _ -> },
                    onMoveWidget = { _, _ -> }, onToggleSpan = {}, onCycleSize = {},
                    onDeleteWidget = {}
                )
            }
        }
    }

    @Test
    fun captureDashboardDenaTeaser() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val apps = TestIconFactory.buildSampleHeadUnitApps()
        val pinned = apps.filter { it.isPinned }
        val settings = LauncherSettingsEntity(drawerColumns = 6, glassOpacityPercent = 78)
        val sysMonitor = SystemMonitorHelper(context)
        val widgetHost = WidgetHostManager(context)
        val widgets = defaultWidgets()

        renderAndSave("teaser_dash_dena.png") {
            LauncherShell(LauncherTab.DASHBOARD, settings, pinned) {
                DashboardScreen(
                    widgets = widgets,
                    settings = settings,
                    nowMillis = sampleNowMillis(),
                    telemetry = sampleTelemetry(72),
                    gpsTelemetry = GpsTelemetry(
                        status = GpsStatus.ACTIVE,
                        speedKmh = 112f,
                        maxSpeedKmh = 128f,
                        headingDegrees = 90f,
                        altitudeMeters = 1190.0,
                        accuracyMeters = 3f
                    ),
                    vehicleLighting = VehicleLightingState(
                        isSmallLightsOn = true,
                        source = LightingSource.SYSTEM_NIGHT
                    ),
                    selectedVehicle = VehicleModel.DENA,
                    selectedVehicleColor = VehicleColor.BLACK,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    weatherState = sampleWeather(),
                    pinnedApps = pinned,
                    tripTimers = emptyMap(),
                    isBoosting = false,
                    isEditMode = false,
                    bottomContentPadding = 8.dp,
                    systemMonitor = sysMonitor,
                    widgetHostManager = widgetHost,
                    onEnterEditMode = {}, onExitEditMode = {}, onOpenWidgetGallery = {},
                    onOpenAllApps = {}, onOpenSettings = {}, onRefreshApps = {},
                    onRefreshWeather = {}, onLaunchApp = {}, onCycleHeadlightMode = {},
                    onRequestLocationPermission = {}, onOpenLocationSettings = {},
                    onMediaPrev = {}, onMediaPlayPause = {}, onMediaNext = {},
                    onVolumeChange = {}, onToggleMute = {}, onBoostSystem = {},
                    onToggleTripTimer = {}, onResetTripTimer = {}, onSaveNote = { _, _ -> },
                    onMoveWidget = { _, _ -> }, onToggleSpan = {}, onCycleSize = {},
                    onDeleteWidget = {}
                )
            }
        }
    }

    @Test
    fun captureDashboard207WhiteTeaser() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val apps = TestIconFactory.buildSampleHeadUnitApps()
        val pinned = apps.filter { it.isPinned }
        val settings = LauncherSettingsEntity(drawerColumns = 6, glassOpacityPercent = 78)
        val sysMonitor = SystemMonitorHelper(context)
        val widgetHost = WidgetHostManager(context)
        val widgets = defaultWidgets()

        renderAndSave("teaser_dash_207.png") {
            LauncherShell(LauncherTab.DASHBOARD, settings, pinned) {
                DashboardScreen(
                    widgets = widgets,
                    settings = settings,
                    nowMillis = sampleNowMillis(),
                    telemetry = sampleTelemetry(64),
                    gpsTelemetry = GpsTelemetry(
                        status = GpsStatus.ACTIVE,
                        speedKmh = 54f,
                        maxSpeedKmh = 98f,
                        headingDegrees = 210f,
                        altitudeMeters = 1210.0,
                        accuracyMeters = 4f
                    ),
                    vehicleLighting = VehicleLightingState(
                        isSmallLightsOn = true,
                        source = LightingSource.HEAD_UNIT_ILL
                    ),
                    selectedVehicle = VehicleModel.PEUGEOT_207,
                    selectedVehicleColor = VehicleColor.WHITE,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    weatherState = sampleWeather(),
                    pinnedApps = pinned,
                    tripTimers = emptyMap(),
                    isBoosting = false,
                    isEditMode = false,
                    bottomContentPadding = 8.dp,
                    systemMonitor = sysMonitor,
                    widgetHostManager = widgetHost,
                    onEnterEditMode = {}, onExitEditMode = {}, onOpenWidgetGallery = {},
                    onOpenAllApps = {}, onOpenSettings = {}, onRefreshApps = {},
                    onRefreshWeather = {}, onLaunchApp = {}, onCycleHeadlightMode = {},
                    onRequestLocationPermission = {}, onOpenLocationSettings = {},
                    onMediaPrev = {}, onMediaPlayPause = {}, onMediaNext = {},
                    onVolumeChange = {}, onToggleMute = {}, onBoostSystem = {},
                    onToggleTripTimer = {}, onResetTripTimer = {}, onSaveNote = { _, _ -> },
                    onMoveWidget = { _, _ -> }, onToggleSpan = {}, onCycleSize = {},
                    onDeleteWidget = {}
                )
            }
        }
    }

    @Test
    fun captureAppDrawer() {
        val apps = TestIconFactory.buildSampleHeadUnitApps()
        val pinned = apps.filter { it.isPinned }
        val settings = LauncherSettingsEntity(drawerColumns = 6, glassOpacityPercent = 78)

        renderAndSave("03_app_drawer.png") {
            LauncherShell(LauncherTab.APPS, settings, pinned) {
                AppDrawerScreen(
                    apps = apps,
                    isLoading = false,
                    searchQuery = "",
                    activeFilter = AppFilter.ALL,
                    activeSort = AppSort.NAME,
                    columns = 6,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    glassAlpha = settings.glassOpacityPercent / 100f,
                    bottomContentPadding = 12.dp,
                    onBack = {}, onSearchChange = {}, onSelectFilter = {},
                    onToggleSort = {}, onRefreshApps = {}, onLaunchApp = {},
                    onTogglePin = {}, onToggleFavorite = {}, onOpenAppInfo = {}
                )
            }
        }
    }

    @Test
    fun captureSettings() {
        val apps = TestIconFactory.buildSampleHeadUnitApps()
        val pinned = apps.filter { it.isPinned }
        val settings = LauncherSettingsEntity(drawerColumns = 6, glassOpacityPercent = 78)
        val packs = listOf(
            InstalledIconPack(
                packageName = "com.shetab.pack.neon",
                label = "نئون کابین",
                previewIcon = apps[0].icon
            ),
            InstalledIconPack(
                packageName = "com.shetab.pack.slate",
                label = "اسلیت تیره",
                previewIcon = apps[1].icon
            ),
            InstalledIconPack(
                packageName = "com.shetab.pack.aero",
                label = "آئرو شفاف",
                previewIcon = apps[2].icon
            )
        )

        renderAndSave("04_settings_customization.png") {
            LauncherShell(LauncherTab.SETTINGS, settings, pinned) {
                SettingsScreen(
                    settings = settings,
                    vehicleLighting = VehicleLightingState(
                        isSmallLightsOn = true,
                        source = LightingSource.HEAD_UNIT_ILL
                    ),
                    selectedVehicle = VehicleModel.PEUGEOT_405,
                    selectedVehicleColor = VehicleColor.SILVER,
                    selectedIconShape = AppIconShape.ROUNDED_SQUARE,
                    selectedIconSizeDp = 54,
                    installedIconPacks = packs,
                    selectedIconPackPackage = null,
                    persianVoiceStatus = PersianVoiceStatus.READY,
                    speedAlertsEnabled = true,
                    bottomContentPadding = 12.dp,
                    onBack = {}, onSetDefaultHome = {}, onOpenWidgetGallery = {},
                    onEnterEditMode = {}, onSelectOrientationMode = {},
                    onSelectHeadlightMode = {}, onSelectVehicle = {},
                    onSelectVehicleColor = {}, onSelectIconShape = {},
                    onChangeIconSizeDp = {}, onSelectIconPack = {},
                    onRefreshIconPacks = {}, onSelectThemeMode = {},
                    onSelectAccent = {}, onSelectWallpaper = {},
                    onPickCustomWallpaper = {}, onTogglePerformanceMode = {},
                    onToggleWelcomeVoice = {}, onReplayWelcomeVoice = {},
                    onToggleSpeedAlerts = {}, onTestSpeedAlert = {},
                    onRefreshPersianVoiceStatus = {}, onInstallPersianVoice = {},
                    onOpenTtsSettings = {}, onToggle24HourClock = {},
                    onToggleShowSeconds = {}, onChangeDrawerColumns = {},
                    onChangeGlassOpacity = {}, onResetDashboard = {},
                    onReopenSetupWizard = {}
                )
            }
        }
    }

    private fun loadOrNull(fileName: String): Bitmap? {
        val f = File(outputDir, fileName)
        return if (f.exists()) android.graphics.BitmapFactory.decodeFile(f.absolutePath) else null
    }

    @Test
    fun captureZ1HeroBanner() {
        val dashBmp = loadOrNull("02_dashboard.png") ?: return

        renderAndSave("01_hero_banner.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                WallpaperBackground(
                    wallpaperOption = WallpaperOption.HORIZON,
                    customBitmap = null,
                    performanceMode = false
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF040B14).copy(alpha = 0.88f),
                                    Color(0xFF040B14).copy(alpha = 0.45f),
                                    Color(0xFF02070E).copy(alpha = 0.82f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 36.dp, vertical = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(0.42f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "لانچر اختصاصی مانیتور خودرو",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = "شتاب لانچر",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 44.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "داشبورد تمام‌فارسی با سرعت‌سنج زنده جی‌پی‌اس، ۱۵ خودروی محبوب ایران، پخش موسیقی و شخصی‌سازی کامل آیکون‌ها",
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                            color = Color(0xFFB8CCE0)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HeroBadge("۱۵ خودروی ایرانی")
                            HeroBadge("سرعت‌سنج GPS")
                            HeroBadge("کاملاً فارسی")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.58f)
                            .drawBehind {
                                drawRoundRect(
                                    color = Color(0xFF1FE2FF).copy(alpha = 0.18f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
                                )
                            }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF071320),
                            border = BorderStroke(1.5.dp, Color(0xFF1FE2FF).copy(alpha = 0.72f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(24.dp, RoundedCornerShape(20.dp))
                        ) {
                            Image(
                                bitmap = dashBmp.asImageBitmap(),
                                contentDescription = "پیش‌نمایش واقعی داشبورد شتاب لانچر",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun captureZ2TeaserOutro() {
        renderAndSave("teaser_outro.png") {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                WallpaperBackground(
                    wallpaperOption = WallpaperOption.HORIZON,
                    customBitmap = null,
                    performanceMode = false
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF030A13).copy(alpha = 0.72f))
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = "شتاب لانچر",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 52.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "تجربه مدرن، سریع و تمام‌فارسی برای مانیتور خودرو",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0E2235).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f))
                    ) {
                        Text(
                            text = "توسعه‌دهنده: حافظ درویشی  •  hafezd7@gmail.com",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFD6E6F5),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    @Test
    fun captureZ3CardDashboard() {
        val dashBmp = loadOrNull("02_dashboard.png") ?: return
        renderCaptionCard(
            "teaser_card_dash.png",
            dashBmp,
            "داشبورد هوشمند و سرعت‌سنج زنده GPS",
            "طراحی مدرن کابین با ناوبری گوگل مپ، موزیک پلیر اکولایزردار و نوار وضعیت سیستم"
        )
    }

    @Test
    fun captureZ4CardCars() {
        val denaBmp = loadOrNull("teaser_dash_dena.png") ?: return
        renderCaptionCard(
            "teaser_card_dena.png",
            denaBmp,
            "پشتیبانی از ۱۵ خودروی محبوب بازار ایران",
            "هماهنگی چراغ‌های خودرو با حالت شب و هشدار صوتی سرعت بالا"
        )
    }

    @Test
    fun captureZ5CardCars207() {
        val bmp = loadOrNull("teaser_dash_207.png") ?: return
        renderCaptionCard(
            "teaser_card_207.png",
            bmp,
            "۳ رنگ بدنه زنده: نقره‌ای، مشکی و سفید",
            "تغییر آنی خودرو و رنگ بدنه همراه با نشان اصلی خودروساز"
        )
    }

    @Test
    fun captureZ6CardDrawer() {
        val drawerBmp = loadOrNull("03_app_drawer.png") ?: return
        renderCaptionCard(
            "teaser_card_drawer.png",
            drawerBmp,
            "لیست برنامه‌های ۶ ستونه شیشه‌ای",
            "جستجوی سریع، فیلترهای هوشمند و نوار کناری خمیده تمام‌فارسی"
        )
    }

    @Test
    fun captureZ7CardSettings() {
        val settingsBmp = loadOrNull("04_settings_customization.png") ?: return
        renderCaptionCard(
            "teaser_card_settings.png",
            settingsBmp,
            "شخصی‌سازی کامل آیکون‌ها و ظاهر",
            "۸ شکل هندسی، اسلایدر زنده اندازه آیکون و پشتیبانی از آیکن پک‌های ثالث اندروید"
        )
    }

    private fun renderCaptionCard(fileName: String, bgBmp: Bitmap, title: String, subtitle: String) {
        renderAndSave(fileName) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = bgBmp.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xFF020810).copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0A1D2F).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(0xFF1FE2FF).copy(alpha = 0.58f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 22.dp, start = 48.dp, end = 48.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1FE2FF),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun HeroBadge(label: String) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF12283C).copy(alpha = 0.85f),
            border = BorderStroke(1.dp, Color(0xFF53A8C8).copy(alpha = 0.45f))
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFD8ECFF),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
