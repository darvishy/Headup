package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentPalette
import com.example.data.AppIconShape
import com.example.data.HeadlightMode
import com.example.data.LauncherSettingsEntity
import com.example.data.OrientationMode
import com.example.data.ThemeMode
import com.example.data.VehicleColor
import com.example.data.VehicleLightingState
import com.example.data.VehicleModel
import com.example.data.WallpaperOption
import com.example.system.InstalledIconPack
import com.example.system.PersianVoiceStatus
import com.example.ui.theme.AmberPrimaryDark
import com.example.ui.theme.CyanPrimaryDark
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.VioletPrimaryDark
import kotlin.math.roundToInt

private enum class SettingsCategory(
    val labelFa: String,
    val icon: ImageVector
) {
    MAIN("اصلی", Icons.Rounded.Tune),
    SYSTEM("خودرو و سیستم", Icons.Rounded.Settings),
    APPEARANCE("ظاهر و تم", Icons.Rounded.Palette),
    VOICE("صدا و GPS", Icons.Rounded.VolumeUp),
    ABOUT("درباره", Icons.Rounded.Info)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: LauncherSettingsEntity,
    vehicleLighting: VehicleLightingState,
    selectedVehicle: VehicleModel,
    selectedVehicleColor: VehicleColor,
    selectedIconShape: AppIconShape = AppIconShape.ROUNDED_SQUARE,
    selectedIconSizeDp: Int = 52,
    installedIconPacks: List<InstalledIconPack> = emptyList(),
    selectedIconPackPackage: String? = null,
    persianVoiceStatus: PersianVoiceStatus,
    speedAlertsEnabled: Boolean,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onEnterEditMode: () -> Unit,
    onSelectOrientationMode: (OrientationMode) -> Unit,
    onSelectHeadlightMode: (HeadlightMode) -> Unit,
    onSelectVehicle: (VehicleModel) -> Unit,
    onSelectVehicleColor: (VehicleColor) -> Unit,
    onSelectIconShape: (AppIconShape) -> Unit = {},
    onChangeIconSizeDp: (Int) -> Unit = {},
    onSelectIconPack: (String?) -> Unit = {},
    onRefreshIconPacks: () -> Unit = {},
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAccent: (AccentPalette) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onTogglePerformanceMode: (Boolean) -> Unit,
    onToggleWelcomeVoice: (Boolean) -> Unit,
    onReplayWelcomeVoice: () -> Unit,
    onToggleSpeedAlerts: (Boolean) -> Unit,
    onTestSpeedAlert: (Int) -> Unit,
    onRefreshPersianVoiceStatus: () -> Unit,
    onInstallPersianVoice: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowSeconds: (Boolean) -> Unit,
    onChangeDrawerColumns: (Int) -> Unit,
    onChangeGlassOpacity: (Int) -> Unit,
    onResetDashboard: () -> Unit,
    onReopenSetupWizard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedCategory by remember { mutableStateOf(SettingsCategory.MAIN) }
    var showResetDialog by remember { mutableStateOf(false) }
    val glassAlpha = (settings.glassOpacityPercent / 100f).coerceIn(0.68f, 0.94f)
    val context = LocalContext.current

    Column(modifier = modifier.fillMaxSize()) {
        // Sleek compact Settings header strip + category filter pills
        SettingsCategoryHeader(
            selectedCategory = selectedCategory,
            onSelectCategory = { selectedCategory = it }
        )

        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "settings_category_content",
            modifier = Modifier.weight(1f)
        ) { category ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = bottomContentPadding
                ),
                verticalArrangement = Arrangement.spacedBy(if (category == SettingsCategory.MAIN) 10.dp else 12.dp)
            ) {
                when (category) {
                    SettingsCategory.MAIN -> {
                        // Card 1: Vehicle preview carousel + metallic paint swatches
                        item(key = "main_vehicle_preview") {
                            VehiclePreviewShowcaseCard(
                                selectedVehicle = selectedVehicle,
                                selectedVehicleColor = selectedVehicleColor,
                                glassAlpha = glassAlpha,
                                onSelectVehicle = onSelectVehicle,
                                onSelectVehicleColor = onSelectVehicleColor
                            )
                        }
                        // Card 2: All 8 icon shapes in a single symmetrical horizontal row
                        item(key = "main_icon_shapes") {
                            IconShapeShowcaseCard(
                                selectedIconShape = selectedIconShape,
                                glassAlpha = glassAlpha,
                                onSelectIconShape = onSelectIconShape
                            )
                        }
                        // Card 3: Horizontal split icon size slider + small→large live preview
                        item(key = "main_icon_size") {
                            IconSizeShowcaseCard(
                                selectedIconSizeDp = selectedIconSizeDp,
                                selectedIconShape = selectedIconShape,
                                glassAlpha = glassAlpha,
                                onChangeIconSizeDp = onChangeIconSizeDp
                            )
                        }
                        // Card 4: Wide horizontal rectangular icon pack cards
                        item(key = "main_icon_packs") {
                            IconPacksShowcaseCard(
                                installedIconPacks = installedIconPacks,
                                selectedIconPackPackage = selectedIconPackPackage,
                                selectedIconShape = selectedIconShape,
                                glassAlpha = glassAlpha,
                                onSelectIconPack = onSelectIconPack,
                                onRefreshIconPacks = onRefreshIconPacks
                            )
                        }
                    }

                    SettingsCategory.SYSTEM -> {
                        // Default Home Screen Card
                        item(key = "sys_default_home") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                RoundedCornerShape(14.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Home,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "لانچر پیش‌فرض مانیتور",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "شتاب را به عنوان صفحه اصلی دستگاه تنظیم کنید",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = onSetDefaultHome,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("set_default_home_button")
                                    ) {
                                        Text("تنظیم")
                                    }
                                }
                            }
                        }

                        // Orientation
                        item(key = "sys_orientation") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.ScreenRotation, "جهت نمایش صفحه")
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "برای استفاده روی مانیتور خودرو حالت «افقی» را انتخاب کنید",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OrientationMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = settings.orientationEnum() == mode,
                                            onClick = { onSelectOrientationMode(mode) },
                                            label = { Text(mode.labelFa, style = MaterialTheme.typography.labelLarge) },
                                            modifier = Modifier.testTag("orientation_${mode.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }

                        // Headlights / ILL Sync
                        item(key = "sys_headlights") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Lightbulb, "چراغ خودرو و همگام‌سازی ILL")
                                Spacer(Modifier.height(6.dp))
                                val statusText = if (vehicleLighting.isSmallLightsOn) "روشن" else "خاموش"
                                Text(
                                    text = "در حالت «خودکار»، چراغ‌های خودرو همراه با سیم چراغ کوچک مانیتور (ILL) یا حالت شب سیستم روشن و خاموش می‌شوند. وضعیت فعلی: $statusText (${vehicleLighting.source.labelFa})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HeadlightMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = settings.headlightModeEnum() == mode,
                                            onClick = { onSelectHeadlightMode(mode) },
                                            label = { Text(mode.labelFa, style = MaterialTheme.typography.labelLarge) },
                                            modifier = Modifier.testTag("headlight_setting_${mode.name.lowercase()}")
                                        )
                                    }
                                }
                            }
                        }

                        // Drawer Columns 3..7
                        item(key = "sys_drawer_columns") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Apps, "تعداد ستون لیست برنامه‌ها: ${settings.drawerColumns} ستون")
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(3, 4, 5, 6, 7).forEach { count ->
                                        FilterChip(
                                            selected = settings.drawerColumns == count,
                                            onClick = { onChangeDrawerColumns(count) },
                                            label = { Text("$count ستون") },
                                            modifier = Modifier.testTag("drawer_columns_$count")
                                        )
                                    }
                                }
                            }
                        }

                        // Clock & Performance
                        item(key = "sys_clock_perf") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Schedule, "ساعت و عملکرد سیستم")
                                Spacer(Modifier.height(8.dp))
                                ToggleSettingRow(
                                    title = "نمایش ساعت ۲۴ ساعته",
                                    subtitle = "در صورت خاموش بودن، به صورت ۱۲ ساعته نمایش داده می‌شود",
                                    checked = settings.use24HourClock,
                                    onCheckedChange = onToggle24HourClock
                                )
                                Spacer(Modifier.height(8.dp))
                                ToggleSettingRow(
                                    title = "نمایش ثانیه در ویجت ساعت",
                                    subtitle = "نمایش شمارنده زنده ثانیه کنار ساعت",
                                    checked = settings.showSeconds,
                                    onCheckedChange = onToggleShowSeconds
                                )
                                Spacer(Modifier.height(8.dp))
                                ToggleSettingRow(
                                    title = "حالت سرعت بالا (مناسب مانیتورهای کم‌رم)",
                                    subtitle = "حذف انیمیشن‌های سنگین و پس‌زمینه برای پاسخ‌دهی فوری",
                                    checked = settings.performanceMode,
                                    onCheckedChange = onTogglePerformanceMode,
                                    testTag = "performance_mode_switch"
                                )
                            }
                        }

                        // Widget Management
                        item(key = "sys_widgets") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Widgets, "مدیریت ویجت‌های داشبورد")
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onOpenWidgetGallery,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("افزودن ویجت")
                                    }
                                    Button(
                                        onClick = onEnterEditMode,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("ویرایش چیدمان")
                                    }
                                }
                            }
                        }

                        // Reset Dashboard
                        item(key = "sys_reset") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "بازنشانی چیدمان داشبورد",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "ویجت‌ها به حالت استاندارد و پیش‌فرض برگردانده می‌شوند",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { showResetDialog = true },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("بازنشانی")
                                    }
                                }
                            }
                        }
                    }

                    SettingsCategory.APPEARANCE -> {
                        // Theme & Accent
                        item(key = "app_theme_accent") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Palette, "پوسته و رنگ")
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThemeMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = settings.themeModeEnum() == mode,
                                            onClick = { onSelectThemeMode(mode) },
                                            label = { Text(mode.labelFa, style = MaterialTheme.typography.labelLarge) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "رنگ تاکیدی",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AccentPalette.entries.forEach { accent ->
                                        val color = when (accent) {
                                            AccentPalette.CYAN -> CyanPrimaryDark
                                            AccentPalette.AMBER -> AmberPrimaryDark
                                            AccentPalette.EMERALD -> EmeraldPrimaryDark
                                            AccentPalette.VIOLET -> VioletPrimaryDark
                                        }
                                        val selected = settings.accentEnum() == accent
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onSelectAccent(accent) }
                                                .padding(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(color)
                                                    .border(
                                                        width = if (selected) 3.dp else 0.dp,
                                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = accent.labelFa,
                                                        tint = Color(0xFF061018),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = accent.labelFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Wallpaper Gallery + Custom Photo Picker
                        item(key = "app_wallpaper") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SectionTitle(Icons.Rounded.Image, "پس‌زمینه داشبورد")
                                    TextButton(
                                        onClick = onPickCustomWallpaper,
                                        modifier = Modifier.testTag("pick_wallpaper_button")
                                    ) {
                                        Text("انتخاب از گالری")
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(WallpaperOption.entries.filter { it != WallpaperOption.CUSTOM }) { option ->
                                        val selected = settings.wallpaperEnum() == option
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onSelectWallpaper(option) }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(126.dp)
                                                    .height(74.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .border(
                                                        width = if (selected) 2.5.dp else 1.dp,
                                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                            ) {
                                                if (option.drawableRes != null) {
                                                    Image(
                                                        painter = painterResource(id = option.drawableRes),
                                                        contentDescription = option.labelFa,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(Color(0xFF060A12))
                                                    )
                                                }
                                                if (selected) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(6.dp)
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.primary),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onPrimary,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = option.labelFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Glass Opacity
                        item(key = "app_glass") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Bolt, "شفافیت پنل‌های شیشه‌ای")
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "شفافیت کارت‌های ویجت: ${settings.glassOpacityPercent}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Slider(
                                    value = settings.glassOpacityPercent.toFloat(),
                                    onValueChange = { onChangeGlassOpacity(it.roundToInt()) },
                                    valueRange = 45f..96f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    )
                                )
                            }
                        }
                    }

                    SettingsCategory.VOICE -> {
                        item(key = "voice_tts") {
                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    SectionTitle(Icons.Rounded.RecordVoiceOver, "خوشامدگویی صوتی خودرو")
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        val badgeColor = when (persianVoiceStatus) {
                                            PersianVoiceStatus.READY -> EmeraldPrimaryDark
                                            PersianVoiceStatus.MISSING_DATA -> AmberPrimaryDark
                                            PersianVoiceStatus.ENGINE_UNAVAILABLE -> MaterialTheme.colorScheme.error
                                            PersianVoiceStatus.CHECKING -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = badgeColor.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = persianVoiceStatus.labelFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = badgeColor,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = onRefreshPersianVoiceStatus,
                                            modifier = Modifier.testTag("refresh_tts_status_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "بررسی مجدد وضعیت بسته گفتار فارسی",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                ToggleSettingRow(
                                    title = "پخش پیام مهماندار در شروع لانچر",
                                    subtitle = "زنگ سه‌نُت فرودگاهی و اعلام تاریخ، ساعت، وضعیت هوا و دما با پایان «سفر خوش»",
                                    checked = settings.welcomeVoiceEnabled,
                                    onCheckedChange = onToggleWelcomeVoice,
                                    testTag = "welcome_voice_switch"
                                )
                                Spacer(Modifier.height(8.dp))
                                ToggleSettingRow(
                                    title = "هشدار صوتی سرعت بالا",
                                    subtitle = "۱۱۰: بپا جریمه نشی  •  ۱۴۰: الله یارت  •  ۱۶۰: حیف جوونیته",
                                    checked = speedAlertsEnabled,
                                    onCheckedChange = onToggleSpeedAlerts,
                                    testTag = "speed_alerts_switch"
                                )
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        110 to "تست ۱۱۰+",
                                        140 to "تست ۱۴۰+",
                                        160 to "تست ۱۶۰+"
                                    ).forEach { (speed, label) ->
                                        OutlinedButton(
                                            onClick = { onTestSpeedAlert(speed) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("test_speed_alert_$speed")
                                        ) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(label)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onReplayWelcomeVoice,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("replay_welcome_voice_button")
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("پخش آزمایشی پیام")
                                    }
                                    Button(
                                        onClick = onInstallPersianVoice,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("install_persian_tts_button")
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("دانلود بسته گفتار فارسی")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenTtsSettings,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("open_tts_settings_button")
                                    ) {
                                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("تنظیمات گفتار اندروید")
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "راهنما: برای فعال‌سازی خواندن فارسی، وارد «تنظیمات گفتار اندروید» شوید و بسته صدای فارسی (Persian) را دانلود یا فعال کنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    SettingsCategory.ABOUT -> {
                        item(key = "about_developer") {
                            val developerName = stringResource(R.string.developer_name)
                            val developerEmail = stringResource(R.string.developer_email)
                            val emailCopiedMsg = stringResource(R.string.developer_email_copied)

                            CockpitGlassCard(glassAlpha = glassAlpha) {
                                SectionTitle(Icons.Rounded.Person, stringResource(R.string.settings_about_developer_title))
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                                RoundedCornerShape(14.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.developer_name_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = developerName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.testTag("developer_name_text")
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            runCatching {
                                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                    data = Uri.parse("mailto:$developerEmail")
                                                }
                                                context.startActivity(mailIntent)
                                            }
                                        }
                                        .testTag("developer_email_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Email,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.developer_email_label),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = developerEmail,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.testTag("developer_email_text")
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                clipboard?.setPrimaryClip(ClipData.newPlainText("developer_email", developerEmail))
                                                Toast.makeText(context, emailCopiedMsg, Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.testTag("copy_developer_email_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = stringResource(R.string.developer_email_copy_desc),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = AmberPrimaryDark.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, AmberPrimaryDark.copy(alpha = 0.50f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_copyright_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Gavel,
                                                contentDescription = null,
                                                tint = AmberPrimaryDark,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.copyright_notice_title),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = AmberPrimaryDark
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.copyright_notice_body),
                                            style = MaterialTheme.typography.bodySmall,
                                            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onReopenSetupWizard,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("reopen_setup_wizard_button")
                                ) {
                                    Text(stringResource(R.string.settings_reopen_wizard))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی داشبورد") },
            text = { Text("آیا مطمئن هستید که می‌خواهید همه تغییرات چیدمان ویجت‌ها به حالت پیش‌فرض برگردد؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetDashboard()
                        showResetDialog = false
                    }
                ) {
                    Text("بله، بازنشانی شود", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun SettingsCategoryHeader(
    selectedCategory: SettingsCategory,
    onSelectCategory: (SettingsCategory) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "تنظیمات",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsCategory.entries.forEach { category ->
                val isSelected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clickable { onSelectCategory(category) }
                        .testTag("settings_tab_${category.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) {
                            primary.copy(alpha = 0.20f)
                        } else {
                            Color(0xFF0A1B2E).copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.4.dp else 0.8.dp,
                            color = if (isSelected) {
                                primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.40f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = category.labelFa,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
