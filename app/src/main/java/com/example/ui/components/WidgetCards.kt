package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WidthFull
import androidx.compose.material.icons.rounded.WidthNormal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DashboardWidgetEntity
import com.example.data.GpsStatus
import com.example.data.GpsTelemetry
import com.example.data.HeadlightMode
import com.example.data.SystemTelemetry
import com.example.data.VehicleColor
import com.example.data.VehicleLightingState
import com.example.data.VehicleModel
import com.example.data.WeatherState
import com.example.data.WidgetSpan
import com.example.system.JalaliDateConverter
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StatusConnected
import com.example.ui.theme.StatusWarning
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WidgetCardShell(
    widget: DashboardWidgetEntity,
    index: Int,
    totalCount: Int,
    isEditMode: Boolean,
    glassAlpha: Float,
    onLongPress: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleSpan: () -> Unit,
    onCycleSize: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    heightOverride: Dp? = null,
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val borderBrush = if (isEditMode) {
        Brush.linearGradient(
            colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.44f else 0.22f),
                MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.34f else 0.45f),
                MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.12f)
            )
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(heightOverride ?: widget.sizeEnum().heightDp.dp)
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPress
            )
            .testTag("widget_card_${widget.widgetType}_${widget.id}"),
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.62f, 0.94f)),
        tonalElevation = if (isEditMode) 6.dp else 2.dp,
        shadowElevation = if (isDark) 10.dp else 2.dp,
        border = BorderStroke(if (isEditMode) 1.6.dp else 1.1.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.34f else 0.16f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            content()

            if (isEditMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.84f))
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = widget.customLabel.ifBlank { widget.typeEnum().titleFa },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.testTag("widget_delete_${widget.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "حذف ویجت",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditActionPill(
                                icon = Icons.Rounded.ArrowUpward,
                                label = "بالا",
                                enabled = index > 0,
                                onClick = onMoveUp
                            )
                            EditActionPill(
                                icon = Icons.Rounded.ArrowDownward,
                                label = "پایین",
                                enabled = index < totalCount - 1,
                                onClick = onMoveDown
                            )
                            EditActionPill(
                                icon = if (widget.spanEnum() == WidgetSpan.FULL) Icons.Rounded.WidthNormal else Icons.Rounded.WidthFull,
                                label = if (widget.spanEnum() == WidgetSpan.FULL) "نصف" else "کامل",
                                enabled = true,
                                onClick = onToggleSpan
                            )
                            EditActionPill(
                                icon = Icons.Rounded.AspectRatio,
                                label = widget.sizeEnum().labelFa,
                                enabled = true,
                                onClick = onCycleSize
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ClockJalaliWidgetContent(
    nowMillis: Long,
    use24Hour: Boolean,
    showSeconds: Boolean,
    telemetry: SystemTelemetry,
    weather: WeatherState,
    isBoosting: Boolean,
    onBoost: () -> Unit,
    onRefreshWeather: () -> Unit,
    isFullWidth: Boolean
) {
    val context = LocalContext.current
    val isBluetoothEnabled = remember(nowMillis / 10000L, context) {
        runCatching {
            val btManager = context.getSystemService(android.bluetooth.BluetoothManager::class.java)
            btManager?.adapter?.isEnabled == true
        }.getOrDefault(false)
    }
    val calendar = remember(nowMillis / 1000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
    val hour = if (use24Hour) hour24 else {
        val raw = calendar.get(Calendar.HOUR)
        if (raw == 0) 12 else raw
    }
    val minute = calendar.get(Calendar.MINUTE)
    val second = calendar.get(Calendar.SECOND)
    val timeText = if (showSeconds) "%02d:%02d:%02d".format(hour, minute, second) else "%02d:%02d".format(hour, minute)

    val ramUsedGb = telemetry.ramUsedMb / 1024f
    val ramTotalGb = (telemetry.ramTotalMb / 1024f).coerceAtLeast(1f)
    val ramUsedText = "%.1fGB".format(ramUsedGb)
    val ramTotalText = if (ramTotalGb % 1f < 0.08f) "${ramTotalGb.roundToInt()}GB" else "%.1fGB".format(ramTotalGb)

    val tempText = if (weather.status == com.example.data.WeatherStatus.READY && weather.temperatureC != null) {
        "${weather.temperatureC.roundToInt()}°C"
    } else {
        "--°C"
    }

    val netShortLabel = when {
        !telemetry.isConnected -> "OFF"
        telemetry.networkLabel.contains("وای‌فای") -> "WiFi"
        telemetry.networkLabel.contains("دیتا") -> "4G"
        telemetry.networkLabel.contains("شبکه") -> "LAN"
        else -> "ON"
    }

    val primary = MaterialTheme.colorScheme.primary
    val jalali = remember(calendar.get(Calendar.DAY_OF_YEAR), calendar.get(Calendar.YEAR)) {
        JalaliDateConverter.fromCalendar(calendar)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0E2033).copy(alpha = 0.50f),
                        Color(0xFF06111D).copy(alpha = 0.62f)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isFullWidth) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isNarrow = maxWidth < 520.dp

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left zone: Clock + compact weather glyph + live °C (tap refreshes weather)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .combinedClickable(onClick = onRefreshWeather)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = if (isNarrow) 16.sp else 19.sp,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.4.sp
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                            MiniStatusWeatherIcon(
                                weather = weather,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tempText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = if (isNarrow) 13.sp else 14.5.sp,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = Color.White.copy(alpha = 0.80f),
                                maxLines = 1
                            )
                        }

                        // Center zone: Clean real RAM usage (tap triggers memory boost/trim)
                        if (!isNarrow) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        enabled = !isBoosting,
                                        onClick = onBoost
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("boost_system_button")
                            ) {
                                if (isBoosting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(13.dp),
                                        strokeWidth = 1.6.dp,
                                        color = primary
                                    )
                                }
                                Text(
                                    text = "RAM ",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = Color.White.copy(alpha = 0.56f),
                                    maxLines = 1
                                )
                                Text(
                                    text = ramUsedText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White.copy(alpha = 0.92f),
                                    maxLines = 1
                                )
                                Text(
                                    text = " / $ramTotalText",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        fontFamily = JetBrainsMonoFamily
                                    ),
                                    color = Color.White.copy(alpha = 0.52f),
                                    maxLines = 1
                                )
                            }
                        }

                        // Right zone: Battery % + horizontal green cell + signal bars + network + Bluetooth
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${telemetry.batteryPercent}%",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    fontFamily = JetBrainsMonoFamily
                                ),
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                            HorizontalBatteryGauge(
                                percent = telemetry.batteryPercent,
                                isCharging = telemetry.isCharging
                            )
                            Spacer(Modifier.width(1.dp))
                            MiniSignalBars(isConnected = telemetry.isConnected)
                            Text(
                                text = netShortLabel,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (telemetry.isConnected) Color.White.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.38f),
                                maxLines = 1
                            )
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Rounded.Bluetooth,
                                contentDescription = if (isBluetoothEnabled) "بلوتوث روشن" else "بلوتوث خاموش",
                                tint = if (isBluetoothEnabled) primary.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.48f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // Compact non-full-width fallback preserving clean clock + temp + RAM
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color.White
                        )
                        MiniStatusWeatherIcon(
                            weather = weather,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tempText,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = jalali.formattedShort,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.60f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        HorizontalBatteryGauge(
                            percent = telemetry.batteryPercent,
                            isCharging = telemetry.isCharging
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatusWeatherIcon(
    weather: WeatherState,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val condition = weather.condition
        val showSunOrMoon = condition != com.example.data.WeatherCondition.CLOUDY &&
            condition != com.example.data.WeatherCondition.FOG &&
            condition != com.example.data.WeatherCondition.RAIN &&
            condition != com.example.data.WeatherCondition.SNOW
        val showCloud = condition != com.example.data.WeatherCondition.CLEAR

        if (showSunOrMoon) {
            if (weather.isDay) {
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = w * 0.25f,
                    center = Offset(if (showCloud) w * 0.64f else w * 0.50f, if (showCloud) h * 0.34f else h * 0.50f)
                )
            } else {
                val mx = if (showCloud) w * 0.66f else w * 0.50f
                val my = if (showCloud) h * 0.33f else h * 0.50f
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = w * 0.22f,
                    center = Offset(mx, my)
                )
                drawCircle(
                    color = Color(0xFF0A1826),
                    radius = w * 0.17f,
                    center = Offset(mx - w * 0.08f, my - h * 0.06f)
                )
            }
        }

        if (showCloud) {
            val cloudColor = Color(0xFFF1F5F9)
            drawCircle(color = cloudColor, radius = w * 0.20f, center = Offset(w * 0.32f, h * 0.64f))
            drawCircle(color = cloudColor, radius = w * 0.25f, center = Offset(w * 0.50f, h * 0.56f))
            drawCircle(color = cloudColor, radius = w * 0.19f, center = Offset(w * 0.68f, h * 0.65f))
            drawRoundRect(
                color = cloudColor,
                topLeft = Offset(w * 0.20f, h * 0.60f),
                size = Size(w * 0.58f, h * 0.24f),
                cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
            )
        }

        if (condition == com.example.data.WeatherCondition.RAIN || condition == com.example.data.WeatherCondition.DRIZZLE) {
            drawLine(
                color = Color(0xFF4FC3F7),
                start = Offset(w * 0.36f, h * 0.86f),
                end = Offset(w * 0.31f, h * 0.98f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF4FC3F7),
                start = Offset(w * 0.58f, h * 0.86f),
                end = Offset(w * 0.53f, h * 0.98f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun HorizontalBatteryGauge(
    percent: Int,
    isCharging: Boolean
) {
    val clamped = percent.coerceIn(0, 100)
    val fillColor = when {
        isCharging -> Color(0xFF39E58C)
        clamped <= 15 -> Color(0xFFFF5252)
        clamped <= 30 -> Color(0xFFFFB74D)
        else -> Color(0xFF34D36A)
    }
    Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
        val bodyW = size.width - 3.dp.toPx()
        val bodyH = size.height
        val strokeW = 1.2.dp.toPx()
        drawRoundRect(
            color = Color.White.copy(alpha = 0.62f),
            topLeft = Offset(0f, 0f),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = Stroke(width = strokeW)
        )
        // Terminal nub on right end
        drawRoundRect(
            color = Color.White.copy(alpha = 0.58f),
            topLeft = Offset(bodyW + 1.dp.toPx(), bodyH * 0.28f),
            size = Size(2.dp.toPx(), bodyH * 0.44f),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
        )
        // Inner charge fill
        val pad = 2.dp.toPx()
        val maxFillW = (bodyW - pad * 2f).coerceAtLeast(1f)
        val fillW = (maxFillW * (clamped / 100f)).coerceAtLeast(if (clamped > 0) 2.dp.toPx() else 0f)
        if (fillW > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(pad, pad),
                size = Size(fillW, bodyH - pad * 2f),
                cornerRadius = CornerRadius(1.3.dp.toPx(), 1.3.dp.toPx())
            )
        }
    }
}

@Composable
private fun MiniSignalBars(isConnected: Boolean) {
    Canvas(modifier = Modifier.size(width = 16.dp, height = 13.dp)) {
        val bars = 4
        val gap = 1.6.dp.toPx()
        val barW = (size.width - gap * (bars - 1)) / bars
        for (i in 0 until bars) {
            val hFrac = 0.28f + i * 0.24f
            val h = size.height * hFrac
            val x = i * (barW + gap)
            val y = size.height - h
            val color = when {
                !isConnected -> Color.White.copy(alpha = 0.22f)
                i < 3 -> Color.White.copy(alpha = 0.85f)
                else -> Color.White.copy(alpha = 0.35f)
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
            )
        }
    }
}

@Composable
private fun InlineStatPill(
    label: String,
    value: String,
    accent: Color
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun SpeedometerWidgetContent(
    gps: GpsTelemetry,
    lightingState: VehicleLightingState,
    headlightMode: HeadlightMode,
    selectedVehicle: VehicleModel,
    selectedVehicleColor: VehicleColor,
    performanceMode: Boolean,
    onCycleHeadlightMode: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenLocationSettings: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val zoneYellow = Color(0xFFFFD600)
    val zoneOrange = Color(0xFFFF6D00)
    val zoneRed = Color(0xFFFF1744)
    val maxGaugeSpeed = 220f

    val activeSpeed = if (gps.status == GpsStatus.ACTIVE) gps.speedKmh.coerceAtLeast(0f) else 0f
    val smoothSpeed by animateFloatAsState(
        targetValue = activeSpeed,
        animationSpec = if (performanceMode) spring(stiffness = 10000f) else tween(durationMillis = 360),
        label = "smooth_speed"
    )
    val speedNorm = (smoothSpeed / 160f).coerceIn(0f, 1.35f)
    val isMoving = smoothSpeed >= 1.5f

    val targetGaugeColor = when {
        activeSpeed >= 140f -> zoneRed
        activeSpeed >= 120f -> zoneOrange
        activeSpeed >= 110f -> zoneYellow
        else -> primaryColor
    }
    val gaugeAccent by animateColorAsState(
        targetValue = targetGaugeColor,
        animationSpec = if (performanceMode) spring(stiffness = 10000f) else tween(durationMillis = 220),
        label = "gauge_zone_color"
    )

    val speedFraction = (smoothSpeed / maxGaugeSpeed).coerceIn(0f, 1f)
    val animatedFraction = if (gps.status == GpsStatus.ACTIVE) speedFraction else 0f

    // Continuous frame-accurate phase integration so road, airflow & chassis respond smoothly without resets
    var roadOffset by remember { mutableFloatStateOf(0f) }
    var windOffset by remember { mutableFloatStateOf(0f) }
    var timeSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(performanceMode) {
        if (performanceMode) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    timeSec += dt
                    val normalized = (smoothSpeed / 100f).coerceIn(0f, 2.2f)
                    if (normalized > 0.01f) {
                        roadOffset = (roadOffset + dt * (0.28f + normalized * 1.45f)) % 1000f
                        windOffset = (windOffset + dt * (0.45f + normalized * 1.85f)) % 1000f
                    }
                }
                lastNanos = nanos
            }
        }
    }

    // Dynamic chassis physics strictly tied to real vehicle speed
    val carBobDp = if (!performanceMode && isMoving) {
        val freq = 6f + speedNorm * 14f
        val amp = (0.45f + speedNorm * 1.65f).coerceAtMost(2.4f)
        sin(timeSec * freq) * amp
    } else if (!performanceMode && gps.status == GpsStatus.ACTIVE) {
        // Ultra-subtle stationary idle engine thrum
        sin(timeSec * 14f) * 0.22f
    } else {
        0f
    }

    val carPitchDeg = if (!performanceMode && isMoving) {
        (-speedNorm * 0.55f).coerceAtLeast(-0.75f)
    } else {
        0f
    }

    val carShiftX = if (!performanceMode && isMoving) {
        (speedNorm * 4f).coerceAtMost(6f)
    } else {
        0f
    }

    val lightsOn = when (headlightMode) {
        HeadlightMode.AUTO -> lightingState.isSmallLightsOn
        HeadlightMode.ON -> true
        HeadlightMode.OFF -> false
    }
    val lightsAlpha by animateFloatAsState(
        targetValue = if (lightsOn) 1f else 0f,
        animationSpec = if (performanceMode) spring(stiffness = 10000f) else tween(durationMillis = 360),
        label = "headlights_alpha"
    )
    val headlightGlow = ((0.10f + (smoothSpeed / 180f) * 0.24f) * lightsAlpha).coerceIn(0f, 0.36f)
    val carName = selectedVehicle.displayNameFa
    val speedStatusLabel = when {
        gps.status != GpsStatus.ACTIVE -> "$carName • آماده حرکت"
        activeSpeed < 2f -> "$carName • متوقف"
        activeSpeed < 60f -> "$carName • حرکت شهری"
        activeSpeed < 110f -> "$carName • بزرگراه"
        activeSpeed < 120f -> "$carName • هشدار سرعت"
        activeSpeed < 140f -> "$carName • سرعت زیاد"
        else -> "$carName • حداکثر هشدار"
    }
    val carScaleX = if (selectedVehicle.mirrorHorizontally) -1.03f else 1.03f
    val lightsOffRes = selectedVehicle.lightsOffDrawableRes
    val paintedLightsOn = rememberPaintedVehicleBitmap(
        resId = selectedVehicle.lightsOnDrawableRes,
        color = selectedVehicleColor,
        thumbnail = false
    )
    val paintedLightsOff = lightsOffRes?.let { res ->
        rememberPaintedVehicleBitmap(
            resId = res,
            color = selectedVehicleColor,
            thumbnail = false
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060A12))
    ) {
        if (lightsOffRes != null) {
            // Dual pixel-matched layers (lights OFF base + lights ON overlay)
            val offModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = carBobDp.dp.toPx()
                    translationX = carShiftX.dp.toPx()
                    rotationZ = carPitchDeg
                    scaleX = carScaleX
                    scaleY = 1.03f
                }
            val offCd = if (lightsOn) {
                "خودرو $carName رنگ ${selectedVehicleColor.labelFa} با چراغ‌های روشن"
            } else {
                "خودرو $carName رنگ ${selectedVehicleColor.labelFa} با چراغ‌های خاموش"
            }
            if (paintedLightsOff != null) {
                Image(
                    bitmap = paintedLightsOff,
                    contentDescription = offCd,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = offModifier
                )
            } else {
                Image(
                    painter = painterResource(id = lightsOffRes),
                    contentDescription = offCd,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = offModifier
                )
            }
            if (lightsAlpha > 0.005f) {
                val onModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = lightsAlpha
                        translationY = carBobDp.dp.toPx()
                        translationX = carShiftX.dp.toPx()
                        rotationZ = carPitchDeg
                        scaleX = carScaleX
                        scaleY = 1.03f
                    }
                if (paintedLightsOn != null) {
                    Image(
                        bitmap = paintedLightsOn,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.BottomCenter,
                        modifier = onModifier
                    )
                } else {
                    Image(
                        painter = painterResource(id = selectedVehicle.lightsOnDrawableRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.BottomCenter,
                        modifier = onModifier
                    )
                }
            }
        } else {
            // Single photorealistic layer with smooth dimming when vehicle small lights / ILL are OFF
            val singleModifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = carBobDp.dp.toPx()
                    translationX = carShiftX.dp.toPx()
                    rotationZ = carPitchDeg
                    scaleX = carScaleX
                    scaleY = 1.03f
                    alpha = 0.62f + lightsAlpha * 0.38f
                }
            val singleCd = if (lightsOn) {
                "خودرو $carName رنگ ${selectedVehicleColor.labelFa} با چراغ‌های روشن"
            } else {
                "خودرو $carName رنگ ${selectedVehicleColor.labelFa} با چراغ‌های خاموش"
            }
            if (paintedLightsOn != null) {
                Image(
                    bitmap = paintedLightsOn,
                    contentDescription = singleCd,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = singleModifier
                )
            } else {
                Image(
                    painter = painterResource(id = selectedVehicle.lightsOnDrawableRes),
                    contentDescription = singleCd,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = singleModifier
                )
            }
            if (lightsAlpha < 0.995f) {
                // Darken the right-side headlight glare smoothly when lights are switched OFF
                val offStrength = (1f - lightsAlpha).coerceIn(0f, 1f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF03060B).copy(alpha = 0.62f * offStrength),
                                Color(0xFF03060B).copy(alpha = 0.28f * offStrength),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.72f, size.height * 0.62f),
                            radius = size.width * 0.34f
                        ),
                        size = size
                    )
                }
            }
        }

        // Atmospheric top fade keeping the bright silver Peugeot 405 Mi16 crystal clear
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xFF060A12).copy(alpha = 0.62f),
                        0.38f to Color(0xFF060A12).copy(alpha = 0.22f),
                        0.58f to Color.Transparent,
                        1.0f to Color(0xFF04070C).copy(alpha = 0.30f)
                    )
                )
        )

        // Real speed-reactive road streaks, aerodynamic wind slipstream, headlight sheen & high-speed vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft glowing road reflection sweep visible when headlights are ON (and intensifying with speed)
            if (headlightGlow > 0.005f) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, gaugeAccent.copy(alpha = headlightGlow), Color.Transparent),
                        startX = w * 0.44f,
                        endX = w * 0.98f
                    ),
                    topLeft = Offset(0f, h * 0.68f),
                    size = Size(w, h * 0.24f)
                )
            }

            // High-speed outer road glow vignette above 110 km/h
            if (smoothSpeed >= 110f) {
                val vigAlpha = (((smoothSpeed - 110f) / 60f) * 0.28f).coerceIn(0f, 0.28f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(gaugeAccent.copy(alpha = vigAlpha), Color.Transparent, gaugeAccent.copy(alpha = vigAlpha))
                    ),
                    size = size
                )
            }

            if (!performanceMode && isMoving) {
                // 1. Highway road streaks scrolling RIGHT -> LEFT at exact velocity derived from GPS speed
                val streakRows = listOf(0.75f, 0.84f, 0.93f)
                val lengthScale = 0.55f + speedNorm * 1.45f
                val roadAlphaBoost = (0.30f + speedNorm * 0.55f).coerceIn(0.28f, 0.92f)
                streakRows.forEachIndexed { rowIdx, yRatio ->
                    val y = h * yRatio
                    val laneCount = if (smoothSpeed >= 100f) 4 else 3
                    val segLen = w * (0.07f + rowIdx * 0.025f) * lengthScale
                    for (i in 0 until laneCount) {
                        val offsetFactor = ((i.toFloat() / laneCount) + roadOffset * (1f + rowIdx * 0.25f)) % 1f
                        val endX = w * (1.22f - offsetFactor * 1.48f)
                        val startX = endX - segLen
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    gaugeAccent.copy(alpha = roadAlphaBoost),
                                    Color.Transparent
                                ),
                                startX = startX,
                                endX = endX
                            ),
                            start = Offset(startX, y),
                            end = Offset(endX, y),
                            strokeWidth = (1.4f + rowIdx * 0.65f + speedNorm * 0.7f).dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // 2. Aerodynamic airflow slipstream lines gliding past body & Mi16 spoiler above 35 km/h
                if (smoothSpeed >= 35f) {
                    val windAlpha = (((smoothSpeed - 35f) / 110f) * 0.52f).coerceIn(0f, 0.52f)
                    val windRows = listOf(0.46f, 0.53f, 0.61f)
                    val windLen = w * (0.08f + speedNorm * 0.14f)
                    windRows.forEachIndexed { idx, yRatio ->
                        val y = h * yRatio
                        val offsetFactor = ((idx * 0.37f) + windOffset * (1.1f + idx * 0.18f)) % 1f
                        val endX = w * (1.10f - offsetFactor * 1.35f)
                        val startX = endX - windLen
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    if (smoothSpeed >= 110f) gaugeAccent.copy(alpha = windAlpha) else Color.White.copy(alpha = windAlpha),
                                    Color.Transparent
                                ),
                                startX = startX,
                                endX = endX
                            ),
                            start = Offset(startX, y),
                            end = Offset(endX, y),
                            strokeWidth = 1.2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Top HUD Header: Live Speed Status Pill + Headlight Sync Pill + Telemetry/Permission Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0A1220).copy(alpha = 0.72f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                gps.status == GpsStatus.ACTIVE && activeSpeed >= 110f -> gaugeAccent
                                gps.status == GpsStatus.ACTIVE -> StatusConnected
                                gps.status == GpsStatus.SEARCHING -> StatusWarning
                                else -> Color.White.copy(alpha = 0.45f)
                            }
                        )
                )
                Text(
                    text = speedStatusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (activeSpeed >= 110f) gaugeAccent else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Automotive parking-lights / ILL indicator & mode switch (AUTO / ON / OFF)
                HeadlightStatusPill(
                    isLightsOn = lightsOn,
                    mode = headlightMode,
                    onClick = onCycleHeadlightMode
                )

                when (gps.status) {
                GpsStatus.PERMISSION_REQUIRED -> {
                    Surface(
                        onClick = onRequestLocationPermission,
                        shape = RoundedCornerShape(12.dp),
                        color = primaryColor,
                        modifier = Modifier.testTag("enable_gps_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GpsOff,
                                contentDescription = null,
                                tint = Color(0xFF001C22),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "فعال‌سازی GPS",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001C22)
                            )
                        }
                    }
                }
                GpsStatus.PROVIDER_DISABLED -> {
                    Surface(
                        onClick = onOpenLocationSettings,
                        shape = RoundedCornerShape(12.dp),
                        color = StatusWarning
                    ) {
                        Text(
                            text = "روشن کردن GPS",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F1400),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                GpsStatus.SEARCHING, GpsStatus.ACTIVE -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A1220).copy(alpha = 0.72f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (gps.status == GpsStatus.ACTIVE) Icons.Rounded.Explore else Icons.Rounded.GpsFixed,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (gps.status == GpsStatus.ACTIVE) {
                                    JalaliDateConverter.cardinalDirectionFa(gps.headingDegrees)
                                } else {
                                    "جستجوی GPS"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                        if (gps.status == GpsStatus.ACTIVE) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Height,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${gps.altitudeMeters.roundToInt()}m",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        // LIVE Speedometer Gauge shifted to the physical RIGHT so it never sits over the silver Peugeot 405 Mi16
        // Responsively scales for 1920x1080 landscape and 1080x1920 portrait Full HD monitors
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // Compact dial tucked in clear upper-right sky zone so it never overlaps the car
                val dialSize = minOf(maxWidth * 0.30f, maxHeight * 0.45f).coerceIn(106.dp, 134.dp)
                val gaugeTopPad = (maxHeight * 0.16f).coerceIn(44.dp, 50.dp)
                val gaugeEndPad = (maxWidth * 0.03f).coerceIn(10.dp, 18.dp)
                val speedFontSp = when {
                    dialSize < 116.dp -> 22.sp
                    dialSize < 126.dp -> 25.sp
                    else -> 27.sp
                }

                // Pre-allocated paint for crisp 0..220 km/h scale labels inside Canvas
                val scaleLabelPaint = remember {
                    android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.create(
                            android.graphics.Typeface.MONOSPACE,
                            android.graphics.Typeface.BOLD
                        )
                    }
                }

                // Physical TOP-LEFT automaker logo badge symmetrically opposite the speedometer dial
                CarBrandLogoBadge(
                    brand = selectedVehicle.brand,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = (maxHeight * 0.17f).coerceIn(52.dp, 62.dp), start = 14.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = gaugeTopPad, end = gaugeEndPad)
                        .size(dialSize),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val minDim = size.minDimension
                        val labelR = minDim * 0.470f
                        val outerR = minDim * 0.388f
                        val mainR = minDim * 0.338f
                        val innerR = minDim * 0.282f

                        val startAngle = 128f
                        val totalSweep = 284f
                        val activeSweep = (totalSweep * animatedFraction).coerceAtLeast(0f)

                        fun speedToAngleDeg(spd: Float): Float =
                            startAngle + (spd / maxGaugeSpeed).coerceIn(0f, 1f) * totalSweep

                        fun drawRingArc(
                            radius: Float,
                            start: Float,
                            sweep: Float,
                            color: Color,
                            strokeWidth: Float,
                            cap: StrokeCap = StrokeCap.Round
                        ) {
                            drawArc(
                                color = color,
                                startAngle = start,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(center.x - radius, center.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = strokeWidth, cap = cap)
                            )
                        }

                        // Soft ambient glow disc inside the compact dial
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    gaugeAccent.copy(alpha = 0.09f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = outerR * 1.05f
                            ),
                            center = center,
                            radius = outerR * 1.05f
                        )

                        // Dark subtle backing plate so numbers stay ultra-crisp over sky/horizon
                        drawCircle(
                            color = Color(0xFF06101B).copy(alpha = 0.52f),
                            center = center,
                            radius = minDim * 0.51f
                        )

                        // 0..220 km/h numeric scale & tick marks around outer perimeter
                        val labelSizePx = (minDim * 0.060f).coerceIn(6.2.dp.toPx(), 8.2.dp.toPx())
                        scaleLabelPaint.textSize = labelSizePx
                        val fm = scaleLabelPaint.fontMetrics
                        val verticalMidOffset = -(fm.ascent + fm.descent) / 2f

                        for (spdInt in 0..220 step 10) {
                            val spd = spdInt.toFloat()
                            val isMajor = spdInt % 20 == 0
                            val angleRad = speedToAngleDeg(spd) * PI / 180.0
                            val tickOuter = outerR + (if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx())
                            val tickInner = outerR - (if (isMajor) 2.2.dp.toPx() else 1.0.dp.toPx())
                            val isReached = gps.status == GpsStatus.ACTIVE && spd <= activeSpeed
                            val tickColor = when {
                                isReached -> gaugeAccent
                                spd >= 140f -> zoneRed.copy(alpha = 0.72f)
                                spd >= 120f -> zoneOrange.copy(alpha = 0.68f)
                                spd >= 110f -> zoneYellow.copy(alpha = 0.68f)
                                else -> Color.White.copy(alpha = if (isMajor) 0.52f else 0.28f)
                            }
                            drawLine(
                                color = tickColor,
                                start = Offset(
                                    center.x + (tickOuter * cos(angleRad)).toFloat(),
                                    center.y + (tickOuter * sin(angleRad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (tickInner * cos(angleRad)).toFloat(),
                                    center.y + (tickInner * sin(angleRad)).toFloat()
                                ),
                                strokeWidth = if (isMajor) 1.3.dp.toPx() else 0.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            if (isMajor) {
                                val lx = center.x + (labelR * cos(angleRad)).toFloat()
                                val ly = center.y + (labelR * sin(angleRad)).toFloat() + verticalMidOffset
                                val labelColor = when {
                                    isReached -> gaugeAccent
                                    spd >= 160f -> zoneRed.copy(alpha = 0.85f)
                                    spd >= 140f -> zoneOrange.copy(alpha = 0.85f)
                                    spd >= 120f -> zoneYellow.copy(alpha = 0.85f)
                                    else -> Color.White.copy(alpha = 0.78f)
                                }
                                scaleLabelPaint.color = labelColor.toArgb()
                                drawContext.canvas.nativeCanvas.drawText(
                                    spdInt.toString(),
                                    lx,
                                    ly,
                                    scaleLabelPaint
                                )
                            }
                        }

                        // 1) Outer precision ring
                        drawRingArc(
                            radius = outerR,
                            start = startAngle,
                            sweep = totalSweep,
                            color = gaugeAccent.copy(alpha = 0.34f),
                            strokeWidth = 1.2.dp.toPx()
                        )
                        if (activeSweep > 1f) {
                            drawRingArc(
                                radius = outerR,
                                start = startAngle,
                                sweep = activeSweep,
                                color = gaugeAccent.copy(alpha = 0.75f),
                                strokeWidth = 1.4.dp.toPx()
                            )
                        }

                        // 2) Main bold glowing speed ring + wide bloom stroke
                        val mainStroke = (minDim * 0.032f).coerceIn(3.2.dp.toPx(), 4.8.dp.toPx())
                        drawRingArc(
                            radius = mainR,
                            start = startAngle,
                            sweep = totalSweep,
                            color = gaugeAccent.copy(alpha = 0.20f),
                            strokeWidth = mainStroke
                        )
                        if (activeSweep > 0.5f) {
                            drawRingArc(
                                radius = mainR,
                                start = startAngle,
                                sweep = activeSweep,
                                color = gaugeAccent.copy(alpha = 0.24f),
                                strokeWidth = mainStroke + 5.dp.toPx()
                            )
                            drawRingArc(
                                radius = mainR,
                                start = startAngle,
                                sweep = activeSweep,
                                color = gaugeAccent,
                                strokeWidth = mainStroke
                            )
                        }

                        // Bright luminous tip orb along the main ring (marks current real speed)
                        val orbAngleDeg = startAngle + activeSweep
                        val orbAngleRad = orbAngleDeg * PI / 180.0
                        val orbCenter = Offset(
                            center.x + (mainR * cos(orbAngleRad)).toFloat(),
                            center.y + (mainR * sin(orbAngleRad)).toFloat()
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    gaugeAccent.copy(alpha = 0.76f),
                                    gaugeAccent.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                center = orbCenter,
                                radius = 8.dp.toPx()
                            ),
                            radius = 8.dp.toPx(),
                            center = orbCenter
                        )
                        drawCircle(
                            color = gaugeAccent,
                            radius = (mainStroke * 0.72f).coerceAtLeast(2.8.dp.toPx()),
                            center = orbCenter
                        )
                        drawCircle(
                            color = Color.White,
                            radius = (mainStroke * 0.36f).coerceAtLeast(1.4.dp.toPx()),
                            center = orbCenter
                        )

                        // 3) Inner precision ring + inward-pointing triangular pointer wedge
                        drawRingArc(
                            radius = innerR,
                            start = startAngle,
                            sweep = totalSweep,
                            color = gaugeAccent.copy(alpha = 0.32f),
                            strokeWidth = 1.1.dp.toPx()
                        )
                        if (activeSweep > 0.5f) {
                            drawRingArc(
                                radius = innerR,
                                start = startAngle,
                                sweep = activeSweep,
                                color = gaugeAccent.copy(alpha = 0.62f),
                                strokeWidth = 1.2.dp.toPx()
                            )
                        }

                        val tipR = innerR - 5.5.dp.toPx()
                        val baseR = innerR - 0.5.dp.toPx()
                        val wedgeHalfAngle = 0.06
                        val wedgePath = Path().apply {
                            moveTo(
                                center.x + (tipR * cos(orbAngleRad)).toFloat(),
                                center.y + (tipR * sin(orbAngleRad)).toFloat()
                            )
                            lineTo(
                                center.x + (baseR * cos(orbAngleRad - wedgeHalfAngle)).toFloat(),
                                center.y + (baseR * sin(orbAngleRad - wedgeHalfAngle)).toFloat()
                            )
                            lineTo(
                                center.x + (baseR * cos(orbAngleRad + wedgeHalfAngle)).toFloat(),
                                center.y + (baseR * sin(orbAngleRad + wedgeHalfAngle)).toFloat()
                            )
                            close()
                        }
                        drawPath(path = wedgePath, color = gaugeAccent)

                        // Compact bottom perspective highway road + cyan navigation arrow
                        val roadTopY = center.y + innerR * 0.60f
                        val roadBotY = center.y + outerR * 0.96f
                        val roadTopHalfW = minDim * 0.044f
                        val roadBotHalfW = minDim * 0.090f
                        val roadPath = Path().apply {
                            moveTo(center.x - roadTopHalfW, roadTopY)
                            lineTo(center.x + roadTopHalfW, roadTopY)
                            lineTo(center.x + roadBotHalfW, roadBotY)
                            lineTo(center.x - roadBotHalfW, roadBotY)
                            close()
                        }
                        drawPath(
                            path = roadPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFB5C7D9).copy(alpha = 0.68f),
                                    Color(0xFF90A6BC).copy(alpha = 0.90f)
                                ),
                                startY = roadTopY,
                                endY = roadBotY
                            )
                        )
                        val dashCount = 3
                        val scrollPhase = if (isMoving && !performanceMode) (roadOffset * 0.45f) % 1f else 0f
                        for (i in 0 until dashCount) {
                            val t0 = ((i.toFloat() + scrollPhase * 0.4f) / dashCount).coerceIn(0f, 0.92f)
                            val t1 = (t0 + 0.19f).coerceAtMost(0.98f)
                            val y0 = roadTopY + (roadBotY - roadTopY) * t0
                            val y1 = roadTopY + (roadBotY - roadTopY) * t1
                            val w0 = (0.8f + t0 * 0.9f).dp.toPx()
                            val w1 = (0.8f + t1 * 0.9f).dp.toPx()
                            val dashPath = Path().apply {
                                moveTo(center.x - w0, y0)
                                lineTo(center.x + w0, y0)
                                lineTo(center.x + w1, y1)
                                lineTo(center.x - w1, y1)
                                close()
                            }
                            drawPath(path = dashPath, color = Color(0xFF0A1624).copy(alpha = 0.90f))
                        }

                        // Small glowing cyan navigation arrow beside the road
                        val arrowCenterX = center.x - roadBotHalfW - minDim * 0.044f
                        val arrowCenterY = roadTopY + (roadBotY - roadTopY) * 0.34f
                        val arrowSize = minDim * 0.040f
                        val navArrow = Path().apply {
                            moveTo(arrowCenterX + arrowSize * 0.55f, arrowCenterY - arrowSize * 0.72f)
                            lineTo(arrowCenterX - arrowSize * 0.70f, arrowCenterY + arrowSize * 0.05f)
                            lineTo(arrowCenterX - arrowSize * 0.05f, arrowCenterY + arrowSize * 0.18f)
                            lineTo(arrowCenterX + arrowSize * 0.15f, arrowCenterY + arrowSize * 0.80f)
                            close()
                        }
                        drawPath(path = navArrow, color = gaugeAccent)
                    }

                    // Crisp centered digital readout inside the compact circular dial
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(bottom = dialSize * 0.11f)
                    ) {
                        Text(
                            text = "سرعت",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 9.sp
                            ),
                            color = gaugeAccent.copy(alpha = 0.90f)
                        )
                        Text(
                            text = if (gps.status == GpsStatus.ACTIVE) gps.speedKmh.roundToInt().toString() else "--",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = speedFontSp,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = speedFontSp * 1.0f
                            ),
                            color = if (activeSpeed >= 110f) gaugeAccent else Color.White
                        )
                        Text(
                            text = "km/h",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 8.5.sp,
                                lineHeight = 9.sp
                            ),
                            color = Color.White.copy(alpha = 0.65f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeadlightStatusPill(
    isLightsOn: Boolean,
    mode: HeadlightMode,
    onClick: () -> Unit
) {
    val activeTint = Color(0xFF2EE682)
    val tint = if (isLightsOn) activeTint else Color.White.copy(alpha = 0.58f)
    val bgColor = if (isLightsOn) Color(0xFF0B2418).copy(alpha = 0.80f) else Color(0xFF0A1220).copy(alpha = 0.72f)
    val borderColor = if (isLightsOn) activeTint.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.14f)
    val labelText = when (mode) {
        HeadlightMode.AUTO -> if (isLightsOn) "چراغ خودکار" else "چراغ خاموش"
        HeadlightMode.ON -> "چراغ روشن"
        HeadlightMode.OFF -> "چراغ خاموش"
    }
    val cdText = "حالت چراغ خودرو: ${mode.labelFa}، وضعیت فعلی ${if (isLightsOn) "روشن" else "خاموش"}. برای تغییر ضربه بزنید."

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = cdText }
            .testTag("headlight_mode_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Classic automotive low-beam / parking-lights dashboard telltale icon
            Canvas(modifier = Modifier.size(width = 18.dp, height = 14.dp)) {
                val w = size.width
                val h = size.height
                val stroke = 1.5.dp.toPx()

                // D-shaped lamp housing (facing right)
                drawArc(
                    color = tint,
                    startAngle = 90f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.08f, h * 0.10f),
                    size = Size(w * 0.54f, h * 0.80f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                if (isLightsOn) {
                    drawArc(
                        color = tint.copy(alpha = 0.35f),
                        startAngle = 90f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.08f, h * 0.10f),
                        size = Size(w * 0.54f, h * 0.80f)
                    )
                }

                // 3 forward beam rays
                val rayYs = listOf(0.24f, 0.50f, 0.76f)
                rayYs.forEach { ry ->
                    drawLine(
                        color = tint.copy(alpha = if (isLightsOn) 1f else 0.45f),
                        start = Offset(w * 0.50f, h * ry),
                        end = Offset(w * 0.94f, h * (ry + 0.08f)),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isLightsOn) FontWeight.Bold else FontWeight.Medium,
                color = tint,
                maxLines = 1
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MediaControlWidgetContent(
    telemetry: SystemTelemetry,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onOpenMusicApp: () -> Unit
) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(android.media.AudioManager::class.java)
    }
    var isMusicActive by remember {
        mutableStateOf(runCatching { audioManager?.isMusicActive == true }.getOrDefault(false))
    }
    var wavePhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(audioManager) {
        while (true) {
            isMusicActive = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)
            kotlinx.coroutines.delay(750L)
        }
    }

    LaunchedEffect(isMusicActive) {
        if (!isMusicActive) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    wavePhase = (wavePhase + dt * 3.8f) % 1000f
                }
                lastNanos = nanos
            }
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val baseProfile = remember {
        floatArrayOf(
            0.18f, 0.28f, 0.50f, 0.62f, 0.42f, 0.78f, 0.96f, 0.84f, 0.56f, 0.46f,
            0.64f, 0.26f, 0.52f, 0.66f, 0.82f, 0.60f, 0.36f, 0.28f, 0.16f
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header row: minimal title + vertical equalizer button launching music player
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "پخش موسیقی",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.4.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f),
                maxLines = 1
            )
            IconButton(
                onClick = onOpenMusicApp,
                modifier = Modifier.testTag("open_music_app_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "باز کردن پخش‌کننده",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Segmented LED spectrum equalizer bars matching the attached audio card 1:1
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        ) {
            val cols = baseProfile.size
            val maxRows = 8
            val colGap = 4.dp.toPx()
            val rowGap = 2.2.dp.toPx()
            val totalGapW = colGap * (cols - 1)
            val barW = ((size.width - totalGapW) / cols).coerceAtLeast(3.dp.toPx())
            val segH = ((size.height - rowGap * (maxRows - 1)) / maxRows).coerceAtLeast(2.dp.toPx())

            for (c in 0 until cols) {
                val baseH = baseProfile[c]
                val dynamicMod = if (isMusicActive) {
                    val pulse = 0.72f + 0.28f * sin(wavePhase + c * 0.65f)
                    (baseH * pulse).coerceIn(0.14f, 1f)
                } else {
                    baseH
                }
                val activeRows = (dynamicMod * maxRows).roundToInt().coerceIn(1, maxRows)
                val centerWeight = 1f - (kotlin.math.abs(c - (cols - 1) / 2f) / ((cols - 1) / 2f))
                val x = c * (barW + colGap)

                for (r in 0 until activeRows) {
                    val y = size.height - (r + 1) * segH - r * rowGap
                    val rowRatio = r.toFloat() / maxRows
                    val brightness = (0.35f + centerWeight * 0.45f) * (1f - rowRatio * 0.55f)
                    val segColor = if (rowRatio < 0.45f && centerWeight > 0.25f) {
                        primary.copy(alpha = (0.55f + brightness * 0.45f).coerceIn(0.28f, 0.96f))
                    } else {
                        Color(0xFF7CA4B8).copy(alpha = (0.28f + brightness * 0.52f).coerceIn(0.18f, 0.72f))
                    }
                    drawRoundRect(
                        color = segColor,
                        topLeft = Offset(x, y),
                        size = Size(barW, segH),
                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                    )
                }
            }
        }

        // Track/audio status + rounded square album artwork tile
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (telemetry.isMuted) "صدای سیستم قطع است" else "کنترل صوتی خودرو",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isMusicActive) "در حال پخش" else "آماده پخش",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = onOpenMusicApp,
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, primary.copy(alpha = 0.42f)),
                modifier = Modifier.size(56.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1F384A),
                                    Color(0xFF0A1420),
                                    Color(0xFF172F40)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "پخش‌کننده موسیقی",
                        tint = if (isMusicActive) primary else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Slim electric-cyan live AudioManager volume bar matching the screenshot's sleek timeline row
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("media_mute_button")
                ) {
                    Icon(
                        imageVector = if (telemetry.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = "قطع یا وصل صدا",
                        tint = if (telemetry.isMuted) MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Slider(
                    value = telemetry.volumePercent.toFloat().coerceIn(0f, 100f),
                    onValueChange = { onVolumeChange(it.roundToInt()) },
                    valueRange = 0f..100f,
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(primary)
                        )
                    },
                    track = { sliderState ->
                        SliderDefaults.Track(
                            sliderState = sliderState,
                            colors = SliderDefaults.colors(
                                activeTrackColor = primary,
                                inactiveTrackColor = Color(0xFF6B7F8F).copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.height(3.5.dp)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                )
                Text(
                    text = "${telemetry.volumePercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.width(34.dp),
                    maxLines = 1
                )
            }
        }

        // Centered circular slate-cyan transport controls (physical LTR: Prev | Play/Pause | Next)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("media_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "آهنگ قبلی",
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(28.dp)
                    )
                }
                Surface(
                    onClick = onPlayPause,
                    shape = CircleShape,
                    color = Color(0xFF214E5D).copy(alpha = 0.88f),
                    border = BorderStroke(1.2.dp, primary.copy(alpha = if (isMusicActive) 0.78f else 0.42f)),
                    modifier = Modifier
                        .size(54.dp)
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primary.copy(alpha = if (isMusicActive) 0.34f else 0.16f),
                                        Color.Transparent
                                    ),
                                    radius = size.maxDimension * 0.72f
                                )
                            )
                        }
                        .testTag("media_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isMusicActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "پخش یا توقف",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("media_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "آهنگ بعدی",
                        tint = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SystemStatsWidgetContent(
    telemetry: SystemTelemetry,
    isBoosting: Boolean,
    onBoost: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "وضعیت سیستم",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Surface(
                onClick = onBoost,
                enabled = !isBoosting,
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.testTag("boost_system_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isBoosting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "بهینه‌سازی",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = if (isBoosting) "در حال انجام" else "بهینه‌سازی",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatRing(
                label = "حافظه رم",
                percent = telemetry.ramUsedPercent,
                accentColor = MaterialTheme.colorScheme.primary
            )
            StatRing(
                label = "فضای داخلی",
                percent = telemetry.storageUsedPercent,
                accentColor = MaterialTheme.colorScheme.tertiary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "آزاد: %.1f GB".format(telemetry.storageFreeGb),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = telemetry.networkLabel,
                style = MaterialTheme.typography.labelSmall,
                color = if (telemetry.isConnected) StatusConnected else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatRing(
    label: String,
    percent: Int,
    accentColor: Color
) {
    val track = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 7.dp.toPx()
                val pad = stroke / 2f
                val sz = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = sz,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = (percent.coerceIn(0, 100) / 100f) * 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = sz,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
