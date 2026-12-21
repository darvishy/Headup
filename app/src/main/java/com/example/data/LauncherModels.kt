package com.example.data

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import com.example.R

enum class LauncherTab(val titleFa: String) {
    DASHBOARD("داشبورد"),
    APPS("برنامه‌ها"),
    SETTINGS("تنظیمات")
}

enum class WidgetType(
    val titleFa: String,
    val descriptionFa: String,
    val defaultSpan: WidgetSpan = WidgetSpan.HALF,
    val defaultSize: WidgetSize = WidgetSize.MEDIUM,
    val isRepeatable: Boolean = true
) {
    CLOCK_JALALI(
        titleFa = "ساعت و وضعیت سیستم",
        descriptionFa = "نمایش ساعت دیجیتال، تاریخ شمسی، رم، حافظه، باتری، شبکه و بهینه‌سازی سریع",
        defaultSpan = WidgetSpan.FULL,
        defaultSize = WidgetSize.COMPACT,
        isRepeatable = false
    ),
    SPEEDOMETER(
        titleFa = "سرعت‌سنج پژو ۴۰۵",
        descriptionFa = "نمایش خودرو پژو ۴۰۵ در حال حرکت همراه با سرعت‌سنج زنده GPS در بالای آن",
        defaultSpan = WidgetSpan.FULL,
        defaultSize = WidgetSize.LARGE,
        isRepeatable = false
    ),
    GOOGLE_MAPS_NAV(
        titleFa = "مسیریابی گوگل مپ",
        descriptionFa = "شروع سریع مسیریابی در گوگل مپ، جستجوی مقصد و نمایش جهت حرکت",
        defaultSpan = WidgetSpan.HALF,
        defaultSize = WidgetSize.LARGE,
        isRepeatable = false
    ),
    MEDIA_CONTROL(
        titleFa = "کنترل رسانه و صدا",
        descriptionFa = "پخش، توقف، تغییر آهنگ و تنظیم سریع بلندی صدا",
        defaultSpan = WidgetSpan.HALF,
        defaultSize = WidgetSize.LARGE,
        isRepeatable = false
    ),
    SYSTEM_STATS(
        titleFa = "وضعیت سیستم",
        descriptionFa = "پایش رم آزاد، حافظه داخلی، باتری و وضعیت شبکه با بهینه‌سازی سریع",
        defaultSpan = WidgetSpan.HALF,
        defaultSize = WidgetSize.MEDIUM,
        isRepeatable = false
    ),
    QUICK_TOGGLES(
        titleFa = "کنترل‌های سریع",
        descriptionFa = "دسترسی فوری به وای‌فای، بلوتوث، نور صفحه، صدا و تنظیمات سیستم",
        defaultSpan = WidgetSpan.HALF,
        defaultSize = WidgetSize.MEDIUM,
        isRepeatable = false
    ),
    FAVORITES_GRID(
        titleFa = "میانبر برنامه‌ها",
        descriptionFa = "اجرای تک‌لمسی برنامه‌های محبوب و پین‌شده روی صفحه اصلی",
        defaultSpan = WidgetSpan.FULL,
        defaultSize = WidgetSize.COMPACT,
        isRepeatable = false
    ),
    TRIP_TIMER(
        titleFa = "کرنومتر سفر",
        descriptionFa = "زمان‌سنج دقیق مسیر با قابلیت شروع، توقف و صفر کردن",
        defaultSpan = WidgetSpan.HALF,
        defaultSize = WidgetSize.COMPACT,
        isRepeatable = true
    ),
    QUICK_NOTE(
        titleFa = "یادداشت سریع",
        descriptionFa = "ذخیره محل پارک خودرو، شماره یا یادآوری مهم روی داشبورد",
        defaultSpan = WidgetSpan.HALF,
        defaultSize = WidgetSize.COMPACT,
        isRepeatable = true
    ),
    ANDROID_SYSTEM(
        titleFa = "ویجت سیستم اندروید",
        descriptionFa = "افزودن ویجت‌های نصب‌شده از سایر برنامه‌های مانیتور (نقشه، هواشناسی و...)",
        defaultSpan = WidgetSpan.FULL,
        defaultSize = WidgetSize.LARGE,
        isRepeatable = true
    )
}

enum class WidgetSpan(val labelFa: String, val columns: Int) {
    HALF("نصف عرض", 1),
    FULL("تمام عرض", 2)
}

enum class WidgetSize(val labelFa: String, val heightDp: Int) {
    COMPACT("فشرده", 148),
    MEDIUM("استاندارد", 204),
    LARGE("بزرگ", 258)
}

enum class ThemeMode(val labelFa: String) {
    DARK("تاریک OLED"),
    LIGHT("روز / روشن"),
    SYSTEM("مطابق سیستم")
}

enum class OrientationMode(val labelFa: String) {
    LANDSCAPE("افقی"),
    AUTO("خودکار"),
    PORTRAIT("عمودی")
}

enum class AccentPalette(val labelFa: String) {
    CYAN("فیروزه‌ای"),
    AMBER("کهربایی"),
    EMERALD("زمردی"),
    VIOLET("بنفش")
}

enum class WallpaperOption(
    val labelFa: String,
    @DrawableRes val drawableRes: Int?
) {
    HORIZON("افق شب", R.drawable.img_wallpaper_horizon_1797805808680),
    CARBON("کربن مات", R.drawable.img_wallpaper_carbon_1797805808681),
    AURORA("شفق آرام", R.drawable.img_wallpaper_aurora_1797805808299),
    OBSIDIAN("مشکی خالص", null),
    CUSTOM("تصویر دلخواه", null)
}

enum class AppFilter(val labelFa: String) {
    ALL("همه"),
    FAVORITES("نشان‌شده‌ها"),
    RECENT("اخیراً")
}

enum class AppSort(val labelFa: String) {
    NAME("بر اساس نام"),
    MOST_USED("پرکاربردترین")
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Bitmap? = null,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}

data class SystemTelemetry(
    val ramUsedPercent: Int = 0,
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 0L,
    val storageUsedPercent: Int = 0,
    val storageFreeGb: Float = 0f,
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val networkLabel: String = "آفلاین",
    val isConnected: Boolean = false,
    val volumePercent: Int = 50,
    val isMuted: Boolean = false
)

enum class GpsStatus {
    PERMISSION_REQUIRED,
    PROVIDER_DISABLED,
    SEARCHING,
    ACTIVE
}

data class GpsTelemetry(
    val status: GpsStatus = GpsStatus.PERMISSION_REQUIRED,
    val speedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val headingDegrees: Float = 0f,
    val altitudeMeters: Double = 0.0,
    val accuracyMeters: Float = 0f,
    val latitude: Double? = null,
    val longitude: Double? = null
)

enum class HeadlightMode(val labelFa: String) {
    AUTO("خودکار"),
    ON("روشن"),
    OFF("خاموش")
}

enum class LightingSource(val labelFa: String) {
    HEAD_UNIT_ILL("چراغ خودرو"),
    SYSTEM_NIGHT("حالت شب"),
    SYSTEM_DAY("حالت روز")
}

data class VehicleLightingState(
    val isSmallLightsOn: Boolean = false,
    val source: LightingSource = LightingSource.SYSTEM_DAY
)

enum class WeatherStatus {
    LOADING,
    READY,
    OFFLINE
}

enum class WeatherCondition(val labelFa: String, val spokenFa: String) {
    CLEAR("صاف", "صاف و آفتابی"),
    PARTLY_CLOUDY("نیمه‌ابری", "نیمه‌ابری"),
    CLOUDY("ابری", "ابری"),
    FOG("مه‌آلود", "مه‌آلود"),
    DRIZZLE("نم‌نم باران", "همراه با نم‌نم باران"),
    RAIN("بارانی", "بارانی"),
    SNOW("برفی", "برفی"),
    THUNDERSTORM("رعدوبرق", "همراه با رعد و برق");

    fun spokenFor(isDay: Boolean): String = when {
        this == CLEAR && !isDay -> "صاف و آرام"
        else -> spokenFa
    }
}

data class WeatherState(
    val status: WeatherStatus = WeatherStatus.LOADING,
    val temperatureC: Float? = null,
    val humidityPercent: Int? = null,
    val windKmh: Float? = null,
    val condition: WeatherCondition = WeatherCondition.CLEAR,
    val isDay: Boolean = true,
    val cityName: String? = null,
    val updatedAtMillis: Long = 0L
)
