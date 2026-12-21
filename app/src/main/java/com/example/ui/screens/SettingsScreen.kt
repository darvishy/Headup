package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import com.example.data.AccentPalette
import com.example.data.HeadlightMode
import com.example.data.LauncherSettingsEntity
import com.example.data.OrientationMode
import com.example.data.ThemeMode
import com.example.data.VehicleLightingState
import com.example.data.VehicleModel
import com.example.data.WallpaperOption
import com.example.system.CabinAnnouncementManager
import com.example.system.PersianVoiceStatus
import com.example.ui.theme.AmberPrimaryDark
import com.example.ui.theme.CyanPrimaryDark
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.VioletPrimaryDark
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: LauncherSettingsEntity,
    vehicleLighting: VehicleLightingState,
    selectedVehicle: VehicleModel,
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
    onOpenGoogleTtsStore: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onCopyTtsLink: () -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowSeconds: (Boolean) -> Unit,
    onChangeDrawerColumns: (Int) -> Unit,
    onChangeGlassOpacity: (Int) -> Unit,
    onResetDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showResetDialog by remember { mutableStateOf(false) }
    val glassAlpha = (settings.glassOpacityPercent / 100f).coerceIn(0.68f, 0.96f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 8.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Default Home Screen Card
        item {
            SettingsCard(glassAlpha = glassAlpha) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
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
                        modifier = Modifier.testTag("set_default_home_button")
                    ) {
                        Text("تنظیم")
                    }
                }
            }
        }

        // Screen Orientation
        item {
            SettingsCard(glassAlpha = glassAlpha) {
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

        // Vehicle Model Selector (15 real-world cars)
        item {
            SettingsCard(glassAlpha = glassAlpha) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionTitle(Icons.Rounded.DirectionsCar, "مدل خودروی داشبورد")
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "${selectedVehicle.shortNameFa} (${VehicleModel.entries.size} مدل)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "خودروی دلخواه خود را برای نمایش روی ویجت سرعت صفحه اصلی انتخاب کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(VehicleModel.entries, key = { it.name }) { car ->
                        val isSelected = car == selectedVehicle
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                Color(0xFF0A101A)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                }
                            ),
                            modifier = Modifier
                                .width(156.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectVehicle(car) }
                                .testTag("vehicle_option_${car.name.lowercase()}")
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp)
                                        .background(Color(0xFF060A12))
                                ) {
                                    Image(
                                        painter = painterResource(id = car.lightsOnDrawableRes),
                                        contentDescription = car.displayNameFa,
                                        contentScale = ContentScale.Crop,
                                        alignment = Alignment.BottomCenter,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                scaleX = if (car.mirrorHorizontally) -1.0f else 1.0f
                                            }
                                    )
                                    if (isSelected) {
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
                                                contentDescription = "انتخاب شده",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = car.shortNameFa,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = car.manufacturerFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Vehicle Small Lights / ILL Sync
        item {
            SettingsCard(glassAlpha = glassAlpha) {
                SectionTitle(Icons.Rounded.Lightbulb, "چراغ خودرو و همگام‌سازی ILL")
                Spacer(Modifier.height(6.dp))
                val statusText = if (vehicleLighting.isSmallLightsOn) "روشن" else "خاموش"
                Text(
                    text = "در حالت «خودکار»، چراغ‌های خودرو همراه با سیم چراغ کوچک مانیتور (ILL) یا حالت شب سیستم روشن و خاموش می‌شوند. وضعیت فعلی تشخیص داده‌شده: $statusText (${vehicleLighting.source.labelFa})",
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

        // Airplane Cabin Welcome Announcement & Persian TTS Download
        item {
            SettingsCard(glassAlpha = glassAlpha) {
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
                Spacer(Modifier.height(6.dp))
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
                            modifier = Modifier.testTag("test_speed_alert_$speed")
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
                        modifier = Modifier.testTag("replay_welcome_voice_button")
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
                        modifier = Modifier.testTag("install_persian_tts_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("دانلود بسته گفتار فارسی")
                    }
                    OutlinedButton(
                        onClick = onOpenGoogleTtsStore,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("open_google_tts_store_button")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("گوگل پلی (گفتار گوگل)")
                    }
                    OutlinedButton(
                        onClick = onOpenTtsSettings,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("open_tts_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تنظیمات گفتار اندروید")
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
                        .clickable(onClick = onOpenGoogleTtsStore)
                        .testTag("tts_download_link_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "لینک دانلود موتور گفتار گوگل (برای نصب صدای فارسی):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = CabinAnnouncementManager.GOOGLE_TTS_PLAY_WEB_URL,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onCopyTtsLink,
                            modifier = Modifier.testTag("copy_tts_link_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "کپی لینک دانلود بسته گفتار فارسی",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "راهنما: پس از نصب «Speech Recognition & Synthesis» گوگل، وارد «تنظیمات گفتار اندروید» شوید و از بخش Install voice data زبان فارسی (Persian) را دانلود کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick Widget Management (moved from top bar)
        item {
            SettingsCard(glassAlpha = glassAlpha) {
                SectionTitle(Icons.Rounded.Widgets, "مدیریت ویجت‌های داشبورد")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenWidgetGallery,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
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
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ویرایش چیدمان")
                    }
                }
            }
        }

        // Performance Mode
        item {
            SettingsCard(glassAlpha = glassAlpha) {
                SectionTitle(Icons.Rounded.Bolt, "سرعت و عملکرد")
                Spacer(Modifier.height(8.dp))
                ToggleSettingRow(
                    title = "حالت سرعت بالا (مناسب مانیتورهای کم‌رم)",
                    subtitle = "حذف انیمیشن‌های سنگین و پس‌زمینه برای پاسخ‌دهی فوری",
                    checked = settings.performanceMode,
                    onCheckedChange = onTogglePerformanceMode,
                    testTag = "performance_mode_switch"
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "شفافیت کارت‌های ویجت: ${settings.glassOpacityPercent}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Slider(
                    value = settings.glassOpacityPercent.toFloat(),
                    onValueChange = { onChangeGlassOpacity(it.roundToInt()) },
                    valueRange = 45f..96f
                )
            }
        }

        // Theme & Accent
        item {
            SettingsCard(glassAlpha = glassAlpha) {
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

        // Wallpaper Gallery + Photo Picker
        item {
            SettingsCard(glassAlpha = glassAlpha) {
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
                                    .width(116.dp)
                                    .height(72.dp)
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

        // Clock & Grid Layout
        item {
            SettingsCard(glassAlpha = glassAlpha) {
                SectionTitle(Icons.Rounded.Schedule, "ساعت و چیدمان")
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
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "تعداد ستون لیست برنامه‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 4, 5).forEach { count ->
                        FilterChip(
                            selected = settings.drawerColumns == count,
                            onClick = { onChangeDrawerColumns(count) },
                            label = { Text("$count ستون") }
                        )
                    }
                }
            }
        }

        // Reset Dashboard
        item {
            SettingsCard(glassAlpha = glassAlpha) {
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
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("بازنشانی")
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
private fun SettingsCard(
    glassAlpha: Float,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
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
