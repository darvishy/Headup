package com.example

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import com.example.data.AccentPalette
import com.example.data.AppIconShape
import com.example.data.LocalAppIconShape
import com.example.data.LocalAppIconSizeDp
import com.example.data.ThemeMode
import com.example.data.VehicleModel
import com.example.data.WallpaperOption
import com.example.ui.components.WallpaperBackground
import com.example.ui.theme.ShetabLauncherTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders vertical 1080x1920 (9:16) Instagram Reels / YouTube Shorts scenes and cover
 * directly via Jetpack Compose + HarfBuzz/Vazirmatn RTL text, embedding real captured
 * app screens with Reels safe-zone margins.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w540dp-h960dp-xhdpi")
class CaptureReelsMediaTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val outputDir = File("build/media_capture").apply { mkdirs() }

    private fun loadOrNull(fileName: String): Bitmap? {
        val f = File(outputDir, fileName)
        return if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
    }

    private fun renderAndSave(fileName: String, content: @Composable () -> Unit) {
        var rootView: View? = null
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            rootView = LocalView.current
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalAppIconShape provides AppIconShape.ROUNDED_SQUARE,
                LocalAppIconSizeDp provides 54.dp
            ) {
                ShetabLauncherTheme(ThemeMode.DARK, AccentPalette.CYAN) {
                    content()
                }
            }
        }
        composeRule.mainClock.advanceTimeBy(400L)
        composeRule.waitForIdle()

        val view = requireNotNull(rootView).rootView
        val w = view.width.takeIf { it > 0 } ?: 1080
        val h = view.height.takeIf { it > 0 } ?: 1920
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        FileOutputStream(File(outputDir, fileName)).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        println("CAPTURED_REELS: $fileName (${w}x${h})")
    }

    @Composable
    private fun ReelScaffold(
        badgeText: String,
        title: String,
        subtitle: String,
        accent: Color = Color(0xFF1FE2FF),
        stepLabel: String? = null,
        content: @Composable () -> Unit
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            WallpaperBackground(WallpaperOption.HORIZON, null, false)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF030B16).copy(alpha = 0.90f),
                                Color(0xFF061526).copy(alpha = 0.56f),
                                Color(0xFF020810).copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            // Respect Instagram Reels safe zones (top ~80dp, bottom ~110dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 72.dp, bottom = 104.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.72f))
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 31.sp,
                            lineHeight = 40.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            lineHeight = 23.sp
                        ),
                        color = Color(0xFFC5D8EC),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                }

                // Main Showcase Slot
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    content()
                }

                // Footer Safe Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = "شتاب لانچر • مانیتور اندرویدی خودرو",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFD6E6F6)
                        )
                    }
                    if (stepLabel != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0E2236).copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.42f))
                        ) {
                            Text(
                                text = stepLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun FramedScreen(
        bitmap: Bitmap,
        accent: Color = Color(0xFF1FE2FF),
        modifier: Modifier = Modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF06111E),
            border = BorderStroke(1.6.dp, accent.copy(alpha = 0.78f)),
            modifier = modifier.shadow(22.dp, RoundedCornerShape(18.dp))
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "پیش‌نمایش واقعی شتاب لانچر",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    @Composable
    private fun FeatureChip(text: String, accent: Color = Color(0xFF1FE2FF)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0A1D2F).copy(alpha = 0.88f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.48f))
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }

    @Test
    fun captureReel01HookAndCover() {
        val dash = loadOrNull("02_dashboard.png") ?: return
        val drawer = loadOrNull("03_app_drawer.png")
        renderAndSave("reels_01_hook.png") {
            ReelScaffold(
                badgeText = "معرفی رسمی ۱۴۰۵",
                title = "مانیتور ماشینت رو\nمتحول کن!",
                subtitle = "شتاب لانچر — نسل جدید لانچر تمام‌فارسی با سرعت‌سنج زنده و ۱۵ خودروی ایرانی",
                stepLabel = "۱ / ۷"
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FramedScreen(dash)
                    if (drawer != null) {
                        FramedScreen(drawer, accent = Color(0xFF38BDF8), modifier = Modifier.fillMaxWidth(0.90f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeatureChip("۱۵ خودروی ایرانی")
                        FeatureChip("سرعت‌سنج GPS")
                        FeatureChip("کاملاً فارسی")
                    }
                }
            }
        }
    }

    @Test
    fun captureReel02Dashboard() {
        val dash = loadOrNull("02_dashboard.png") ?: return
        renderAndSave("reels_02_dashboard.png") {
            ReelScaffold(
                badgeText = "داشبورد هوشمند",
                title = "سرعت‌سنج زنده GPS\nدر کنار خودروی تو",
                subtitle = "مسیریابی گوگل مپ، موزیک پلیر با اکولایزر زنده و نوار وضعیت سیستم در یک قاب",
                stepLabel = "۲ / ۷"
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FramedScreen(dash)
                    // Feature highlight cards
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ReelInfoRow("سرعت‌سنج ۰ تا ۲۲۰", "سنسور واقعی GPS با نمایش ارتفاع و جهت")
                        ReelInfoRow("موزیک پلیر اکولایزردار", "کنترل صدا، بی‌صدا کردن و کلیدهای پخش")
                        ReelInfoRow("نوار وضعیت کابین", "ساعت، دما، رم، باتری، شبکه و بلوتوث")
                    }
                }
            }
        }
    }

    @Test
    fun captureReel03All15Cars() {
        val cars = VehicleModel.entries
        renderAndSave("reels_03_all15_cars.png") {
            ReelScaffold(
                badgeText = "پک خودروهای ایرانی",
                title = "۱۵ خودروی محبوب ایران\nبا نشان اصلی سازنده",
                subtitle = "پژو، ایران‌خودرو، سایپا، رنو و سیتروئن — همه داخل خود برنامه",
                stepLabel = "۳ / ۷"
            ) {
                // 5 rows × 3 columns of all real vehicle drawables
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    cars.chunked(3).forEach { rowCars ->
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowCars.forEach { car ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF0A1B2C).copy(alpha = 0.90f),
                                    border = BorderStroke(1.dp, Color(0xFF1FE2FF).copy(alpha = 0.36f)),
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
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 5.dp, start = 4.dp, end = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun captureReel04ColorsAndAlerts() {
        val dena = loadOrNull("teaser_dash_dena.png") ?: return
        val p207 = loadOrNull("teaser_dash_207.png")
        renderAndSave("reels_04_colors_alerts.png") {
            ReelScaffold(
                badgeText = "رنگ زنده + هشدار سرعت",
                title = "۳ رنگ بدنه و\nهشدار صوتی فارسی!",
                subtitle = "تغییر آنی رنگ نقره‌ای، مشکی و سفید همراه با همگام‌سازی چراغ شب",
                accent = Color(0xFFFFB020),
                stepLabel = "۴ / ۷"
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FramedScreen(dena, accent = Color(0xFFFFB020))
                    if (p207 != null) {
                        FramedScreen(p207, accent = Color(0xFF1FE2FF), modifier = Modifier.fillMaxWidth(0.92f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeatureChip("۱۱۰+: بپا جریمه نشی", Color(0xFF38BDF8))
                        FeatureChip("۱۴۰+: الله یارت", Color(0xFFFFB020))
                    }
                    FeatureChip("۱۶۰+: حیف جوونیته", Color(0xFFFF5A5F))
                }
            }
        }
    }

    @Test
    fun captureReel05DrawerAndSettings() {
        val drawer = loadOrNull("03_app_drawer.png") ?: return
        val settings = loadOrNull("04_settings_customization.png")
        renderAndSave("reels_05_drawer_settings.png") {
            ReelScaffold(
                badgeText = "شخصی‌سازی حرفه‌ای",
                title = "کشوی ۶ ستونه شیشه‌ای\nو ۸ شکل آیکون",
                subtitle = "جستجوی سریع، اسلایدر زنده اندازه آیکون و پشتیبانی از آیکن پک‌های ثالث اندروید",
                stepLabel = "۵ / ۷"
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FramedScreen(drawer)
                    if (settings != null) {
                        FramedScreen(settings, accent = Color(0xFF22D3EE))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FeatureChip("۳ تا ۷ ستون")
                        FeatureChip("۸ شکل هندسی")
                        FeatureChip("آیکن پک ثالث")
                    }
                }
            }
        }
    }

    @Test
    fun captureReel06Themes() {
        val amber = loadOrNull("yt_raw_amber.png") ?: return
        val light = loadOrNull("yt_raw_light.png")
        renderAndSave("reels_06_themes.png") {
            ReelScaffold(
                badgeText = "۴ رنگ تاکیدی + پس‌زمینه اختصاصی",
                title = "هماهنگ با سلیقه\nو نور کابین خودرو",
                subtitle = "فیروزه‌ای • کهربایی (شاهین) • زمردی (زانتیا) • بنفش با پس‌زمینه‌های OLED",
                accent = Color(0xFF22C55E),
                stepLabel = "۶ / ۷"
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FramedScreen(amber, accent = Color(0xFFFFB020))
                    if (light != null) {
                        FramedScreen(light, accent = Color(0xFF1FE2FF))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ColorDot(Color(0xFF1FE2FF), "فیروزه‌ای")
                        ColorDot(Color(0xFFFFB020), "کهربایی")
                        ColorDot(Color(0xFF22C55E), "زمردی")
                        ColorDot(Color(0xFFA855F7), "بنفش")
                    }
                }
            }
        }
    }

    @Test
    fun captureReel07Outro() {
        renderAndSave("reels_07_outro.png") {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                WallpaperBackground(WallpaperOption.HORIZON, null, false)
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF030A14).copy(alpha = 0.80f)))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 100.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1FE2FF))
                    )
                    Text(
                        text = "شتاب لانچر",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 48.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "تجربه مدرن، سریع و تمام‌فارسی\nبرای مانیتور اندرویدی خودرو",
                        style = MaterialTheme.typography.titleLarge.copy(lineHeight = 32.sp),
                        color = Color(0xFF1FE2FF),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF0C2034).copy(alpha = 0.90f),
                        border = BorderStroke(1.2.dp, Color(0xFF1FE2FF).copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Text(
                                text = "توسعه‌دهنده: حافظ درویشی",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "hafezd7@gmail.com",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF1FE2FF)
                            )
                            Text(
                                text = "com.shetablauncher.hufez",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF94ADC4)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FeatureChip("ذخیره کن")
                        FeatureChip("بفرست برای دوستات", Color(0xFF22C55E))
                    }
                }
            }
        }
    }

    @Composable
    private fun ReelInfoRow(title: String, detail: String) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0A1C2E).copy(alpha = 0.88f),
            border = BorderStroke(1.dp, Color(0xFF1FE2FF).copy(alpha = 0.34f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF1FE2FF))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB8CCE0)
                    )
                }
            }
        }
    }

    @Composable
    private fun ColorDot(color: Color, label: String) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}
