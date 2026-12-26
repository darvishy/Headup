package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.AccentPalette
import com.example.data.AppIconShape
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
import com.example.system.SystemMonitorHelper
import com.example.system.WidgetHostManager
import com.example.ui.components.LandscapeSideRail
import com.example.ui.components.WallpaperBackground
import com.example.ui.screens.DashboardScreen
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
 * Renders additional 1920x1080 (16:9) scenes for the comprehensive YouTube teaser
 * and high-CTR YouTube thumbnail directly from real production Compose UI & drawables.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w960dp-h540dp-xhdpi")
class CaptureYouTubeMediaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val outputDir = File("build/media_capture").apply { mkdirs() }

    private fun loadOrNull(fileName: String): Bitmap? {
        val f = File(outputDir, fileName)
        return if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
    }

    private fun defaultWidgets() = listOf(
        DashboardWidgetEntity(
            id = 1, widgetType = WidgetType.SPEEDOMETER.name, position = 0,
            span = WidgetSpan.FULL.name, size = WidgetSize.LARGE.name, customLabel = "سرعت‌سنج پژو ۴۰۵"
        ),
        DashboardWidgetEntity(
            id = 2, widgetType = WidgetType.GOOGLE_MAPS_NAV.name, position = 1,
            span = WidgetSpan.HALF.name, size = WidgetSize.LARGE.name, customLabel = "مسیریابی گوگل مپ"
        ),
        DashboardWidgetEntity(
            id = 3, widgetType = WidgetType.MEDIA_CONTROL.name, position = 2,
            span = WidgetSpan.HALF.name, size = WidgetSize.LARGE.name
        ),
        DashboardWidgetEntity(
            id = 4, widgetType = WidgetType.CLOCK_JALALI.name, position = 3,
            span = WidgetSpan.FULL.name, size = WidgetSize.MEDIUM.name, customLabel = "ساعت و وضعیت سیستم"
        )
    )

    private fun sampleNowMillis(): Long = Calendar.getInstance().apply {
        set(Calendar.YEAR, 2026)
        set(Calendar.MONTH, Calendar.DECEMBER)
        set(Calendar.DAY_OF_MONTH, 26)
        set(Calendar.HOUR_OF_DAY, 14)
        set(Calendar.MINUTE, 30)
        set(Calendar.SECOND, 0)
    }.timeInMillis

    private fun sampleTelemetry(volumePercent: Int = 62) = SystemTelemetry(
        ramUsedPercent = 49, ramUsedMb = 4012L, ramTotalMb = 8192L,
        storageUsedPercent = 36, storageFreeGb = 44.2f,
        batteryPercent = 88, isCharging = false,
        networkLabel = "دیتا", isConnected = true,
        volumePercent = volumePercent, isMuted = false
    )

    private fun sampleWeather() = WeatherState(
        status = WeatherStatus.READY, temperatureC = 22f, humidityPercent = 34,
        windKmh = 10f, condition = WeatherCondition.CLEAR, isDay = true,
        cityName = "تهران", updatedAtMillis = sampleNowMillis()
    )

    private fun renderAndSave(
        fileName: String,
        themeMode: ThemeMode = ThemeMode.DARK,
        accentPalette: AccentPalette = AccentPalette.CYAN,
        content: @Composable () -> Unit
    ) {
        var rootView: View? = null
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            rootView = LocalView.current
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalAppIconShape provides AppIconShape.ROUNDED_SQUARE,
                LocalAppIconSizeDp provides 54.dp
            ) {
                ShetabLauncherTheme(themeMode = themeMode, accentPalette = accentPalette) {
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
        view.draw(Canvas(bitmap))
        FileOutputStream(File(outputDir, fileName)).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        println("CAPTURED_YT: $fileName (${w}x${h})")
    }

    @Composable
    private fun LauncherShell(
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
                    currentTab = LauncherTab.DASHBOARD,
                    pinnedApps = pinnedApps,
                    isEditMode = false,
                    glassAlpha = settings.glassOpacityPercent / 100f,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    onSelectTab = {}, onLaunchApp = {},
                    onOpenWidgetGallery = {}, onToggleEditMode = {}, onCycleOrientation = {}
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
    fun captureYtThemeAmberDashboard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pinned = TestIconFactory.buildSampleHeadUnitApps().filter { it.isPinned }
        val settings = LauncherSettingsEntity(
            accentPalette = AccentPalette.AMBER.name,
            wallpaperOption = WallpaperOption.CARBON.name,
            drawerColumns = 6,
            glassOpacityPercent = 78
        )
        val sysMonitor = SystemMonitorHelper(context)
        val widgetHost = WidgetHostManager(context)
        renderAndSave("yt_raw_amber.png", ThemeMode.DARK, AccentPalette.AMBER) {
            LauncherShell(settings, pinned) {
                DashboardScreen(
                    widgets = defaultWidgets(),
                    settings = settings,
                    nowMillis = sampleNowMillis(),
                    telemetry = sampleTelemetry(74),
                    gpsTelemetry = GpsTelemetry(
                        status = GpsStatus.ACTIVE, speedKmh = 98f, maxSpeedKmh = 132f,
                        headingDegrees = 310f, altitudeMeters = 1320.0, accuracyMeters = 3f
                    ),
                    vehicleLighting = VehicleLightingState(true, LightingSource.SYSTEM_NIGHT),
                    selectedVehicle = VehicleModel.SHAHIN,
                    selectedVehicleColor = VehicleColor.SILVER,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    weatherState = sampleWeather(),
                    pinnedApps = pinned,
                    tripTimers = emptyMap(),
                    isBoosting = false, isEditMode = false, bottomContentPadding = 8.dp,
                    systemMonitor = sysMonitor, widgetHostManager = widgetHost,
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
    fun captureYtThemeLightDashboard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pinned = TestIconFactory.buildSampleHeadUnitApps().filter { it.isPinned }
        val settings = LauncherSettingsEntity(
            themeMode = ThemeMode.DARK.name,
            accentPalette = AccentPalette.EMERALD.name,
            wallpaperOption = WallpaperOption.AURORA.name,
            drawerColumns = 6,
            glassOpacityPercent = 78
        )
        val sysMonitor = SystemMonitorHelper(context)
        val widgetHost = WidgetHostManager(context)
        renderAndSave("yt_raw_light.png", ThemeMode.DARK, AccentPalette.EMERALD) {
            LauncherShell(settings, pinned) {
                DashboardScreen(
                    widgets = defaultWidgets(),
                    settings = settings,
                    nowMillis = sampleNowMillis(),
                    telemetry = sampleTelemetry(66),
                    gpsTelemetry = GpsTelemetry(
                        status = GpsStatus.ACTIVE, speedKmh = 78f, maxSpeedKmh = 118f,
                        headingDegrees = 45f, altitudeMeters = 1220.0, accuracyMeters = 4f
                    ),
                    vehicleLighting = VehicleLightingState(true, LightingSource.SYSTEM_NIGHT),
                    selectedVehicle = VehicleModel.XANTIA,
                    selectedVehicleColor = VehicleColor.SILVER,
                    iconShape = AppIconShape.ROUNDED_SQUARE,
                    iconSizeDp = 54,
                    weatherState = sampleWeather(),
                    pinnedApps = pinned,
                    tripTimers = emptyMap(),
                    isBoosting = false, isEditMode = false, bottomContentPadding = 8.dp,
                    systemMonitor = sysMonitor, widgetHostManager = widgetHost,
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
    fun captureYtAll15CarsShowcase() {
        val cars = VehicleModel.entries
        renderAndSave("yt_card_all15_cars.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                WallpaperBackground(WallpaperOption.HORIZON, null, false)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF040C17).copy(alpha = 0.86f),
                                    Color(0xFF061322).copy(alpha = 0.78f),
                                    Color(0xFF020810).copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF1FE2FF).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(0xFF1FE2FF).copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "۱۵ خودروی محبوب بازار ایران • ۳ رنگ بدنه زنده",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF1FE2FF),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    // 3 rows × 5 columns displaying every real vehicle drawable in the app
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        cars.chunked(5).forEach { rowCars ->
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCars.forEach { car ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFF0B1C2D).copy(alpha = 0.88f),
                                        border = BorderStroke(1.dp, Color(0xFF1FE2FF).copy(alpha = 0.34f)),
                                        modifier = Modifier.weight(1f).fillMaxSize()
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            Image(
                                                painter = painterResource(id = car.lightsOnDrawableRes),
                                                contentDescription = car.displayNameFa,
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
                                            Text(
                                                text = car.shortNameFa,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .padding(bottom = 6.dp, start = 6.dp, end = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "همراه با لوگوی رسمی خودروسازان: پژو • ایران‌خودرو • سایپا • رنو • سیتروئن",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFC5D8EA),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    @Test
    fun captureYtThemeCards() {
        val amberBmp = loadOrNull("yt_raw_amber.png") ?: return
        renderOverlayCard(
            "yt_card_amber.png",
            amberBmp,
            "۴ رنگ تاکیدی و تم‌های متنوع کابین",
            "فیروزه‌ای • کهربایی (شاهین) • زمردی • بنفش با پس‌زمینه دلخواه و کربن مات",
            Color(0xFFFFB020)
        )
    }

    @Test
    fun captureYtLightThemeCard() {
        val lightBmp = loadOrNull("yt_raw_light.png") ?: return
        renderOverlayCard(
            "yt_card_light.png",
            lightBmp,
            "تم زمردی شفق و حالت OLED شبانه",
            "هماهنگ با ۱۵ خودرو، پس‌زمینه‌های اختصاصی و بدون خیرگی در رانندگی شب",
            Color(0xFF22C55E)
        )
    }

    @Test
    fun captureYtVoiceAlertsCard() {
        val denaBmp = loadOrNull("teaser_dash_dena.png") ?: return
        renderAndSave("yt_card_voice_alerts.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    bitmap = denaBmp.asImageBitmap(),
                    contentDescription = "هشدار صوتی سرعت بالا",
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
                                    Color(0xFF020810).copy(alpha = 0.25f),
                                    Color(0xFF020810).copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp, start = 40.dp, end = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "پیام خوشامدگویی و هشدار سرعت صوتی فارسی",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFFFC13D),
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AlertPill("۱۱۰+ : بپا جریمه نشی", Color(0xFF38BDF8))
                        AlertPill("۱۴۰+ : الله یارت", Color(0xFFFFB020))
                        AlertPill("۱۶۰+ : حیف جوونیته", Color(0xFFFF5A5F))
                    }
                }
            }
        }
    }

    @Test
    fun captureYtThumbnail() {
        val dashBmp = loadOrNull("02_dashboard.png") ?: return
        val carsBmp = loadOrNull("teaser_dash_dena.png")
        renderAndSave("shetab_launcher_youtube_thumb.png") {
            Box(modifier = Modifier.fillMaxSize()) {
                WallpaperBackground(WallpaperOption.HORIZON, null, false)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF030B16).copy(alpha = 0.94f),
                                    Color(0xFF051324).copy(alpha = 0.65f),
                                    Color(0xFF020912).copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 34.dp, vertical = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(0.42f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1FE2FF),
                        ) {
                            Text(
                                text = "معرفی کامل ۱۴۰۵",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                ),
                                color = Color(0xFF02101B),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = "شتاب لانچر",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 40.sp,
                                lineHeight = 46.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "بهترین لانچر فارسی\nمانیتور خودرو",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp
                            ),
                            color = Color(0xFF1FE2FF)
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AlertPill("۱۵ خودروی ایرانی", Color(0xFF1FE2FF))
                            AlertPill("کاملاً فارسی", Color(0xFF22C55E))
                        }
                    }

                    Box(modifier = Modifier.weight(0.58f)) {
                        if (carsBmp != null) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF081421),
                                border = BorderStroke(1.2.dp, Color(0xFFFFB020).copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .align(Alignment.TopEnd)
                                    .padding(bottom = 52.dp)
                                    .shadow(16.dp, RoundedCornerShape(18.dp))
                            ) {
                                Image(
                                    bitmap = carsBmp.asImageBitmap(),
                                    contentDescription = "دنا پلاس",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF071320),
                            border = BorderStroke(2.2.dp, Color(0xFF1FE2FF)),
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .align(Alignment.BottomStart)
                                .padding(top = 42.dp)
                                .shadow(26.dp, RoundedCornerShape(20.dp))
                        ) {
                            Image(
                                bitmap = dashBmp.asImageBitmap(),
                                contentDescription = "داشبورد شتاب لانچر",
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
    fun captureYtOutro() {
        renderAndSave("yt_card_outro.png") {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                WallpaperBackground(WallpaperOption.HORIZON, null, false)
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF030A13).copy(alpha = 0.78f)))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1FE2FF))
                    )
                    Text(
                        text = "شتاب لانچر",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 54.sp
                        ),
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "تجربه مدرن، سریع و تمام‌فارسی برای مانیتور اندرویدی خودرو",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1FE2FF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AlertPill("لایک و سابسکرایب فراموش نشه", Color(0xFF1FE2FF))
                        AlertPill("com.shetablauncher.hufez", Color(0xFF94A3B8))
                    }
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0E2235).copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, Color(0xFF1FE2FF).copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "توسعه‌دهنده: حافظ درویشی  •  hafezd7@gmail.com",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFDCECF9),
                            modifier = Modifier.padding(horizontal = 26.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun AlertPill(text: String, accent: Color) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF0A1D2F).copy(alpha = 0.90f),
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.72f))
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
            )
        }
    }

    private fun renderOverlayCard(
        fileName: String,
        bgBmp: Bitmap,
        title: String,
        subtitle: String,
        accent: Color
    ) {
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
                                    Color(0xFF020810).copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0A1D2F).copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 20.dp, start = 48.dp, end = 48.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = accent,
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
}
