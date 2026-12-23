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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
    val borderColor = if (isEditMode) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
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
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.55f, 0.96f)),
        tonalElevation = if (isEditMode) 6.dp else 2.dp,
        border = BorderStroke(if (isEditMode) 1.5.dp else 1.dp, borderColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
    val amPm = if (hour24 < 12) "ق.ظ" else "ب.ظ"
    val jalali = remember(calendar.get(Calendar.DAY_OF_YEAR), calendar.get(Calendar.YEAR)) {
        JalaliDateConverter.fromCalendar(calendar)
    }
    val greeting = remember(hour24) { JalaliDateConverter.greetingForHour(hour24) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        Color.Transparent
                    )
                )
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        if (isFullWidth) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isCompactBar = maxWidth < 740.dp
                val weatherIconSize = if (isCompactBar) 38.dp else 46.dp

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Start side (Right in RTL): Crisp Clock + Jalali Date + Greeting
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactBar) 8.dp else 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "%02d:%02d".format(hour, minute),
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = if (isCompactBar) 24.sp else 30.sp,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (showSeconds) {
                                Text(
                                    text = ":%02d".format(second),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 3.dp, start = 2.dp)
                                )
                            }
                        }

                        if (!isCompactBar) {
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .width(1.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            )
                        }

                        Column(verticalArrangement = Arrangement.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                                if (!use24Hour) {
                                    Text(
                                        text = amPm,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isCompactBar) jalali.formattedShort else jalali.formattedLong,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // CENTER: Live Weather with relatively large colorful condition icon
                    WeatherCenterModule(
                        weather = weather,
                        onRefresh = onRefreshWeather,
                        iconSize = weatherIconSize,
                        compact = isCompactBar,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // End side (Left in RTL): Merged Live System Telemetry + Boost Action
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactBar) 5.dp else 7.dp)
                    ) {
                        InlineStatPill(
                            label = "رم",
                            value = "${telemetry.ramUsedPercent}%",
                            accent = MaterialTheme.colorScheme.primary
                        )
                        if (!isCompactBar) {
                            InlineStatPill(
                                label = "آزاد",
                                value = "%.0fG".format(telemetry.storageFreeGb),
                                accent = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        InlineStatPill(
                            label = "باتری",
                            value = "${telemetry.batteryPercent}%",
                            accent = if (telemetry.isCharging) StatusConnected else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!isCompactBar) {
                            InlineStatPill(
                                label = "شبکه",
                                value = telemetry.networkLabel,
                                accent = if (telemetry.isConnected) StatusConnected else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            onClick = onBoost,
                            enabled = !isBoosting,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("boost_system_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = if (isCompactBar) 9.dp else 11.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isBoosting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = "بهینه‌سازی",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Text(
                                    text = if (isBoosting) "..." else "بهینه",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "رم ${telemetry.ramUsedPercent}% • باتری ${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%02d:%02d".format(hour, minute),
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 28.sp,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    WeatherCenterModule(
                        weather = weather,
                        onRefresh = onRefreshWeather,
                        iconSize = 36.dp,
                        compact = true
                    )
                }
                Text(
                    text = jalali.formattedLong,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
    val maxGaugeSpeed = 200f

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
                val gaugeWidth = (maxWidth * 0.46f).coerceIn(146.dp, 210.dp)
                val gaugeHeight = (maxHeight * 0.44f).coerceIn(92.dp, 122.dp)
                val gaugeTopPad = (maxHeight * 0.14f).coerceIn(28.dp, 46.dp)
                val gaugeEndPad = (maxWidth * 0.04f).coerceIn(12.dp, 26.dp)
                val speedFontSp = if (gaugeWidth < 168.dp) 28.sp else 36.sp

                // Physical TOP-LEFT automaker logo badge symmetrically opposite the top-right speedometer dial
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
                        .size(width = gaugeWidth, height = gaugeHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 10.dp.toPx()
                        val arcDiameter = size.height * 1.44f
                        val left = (size.width - arcDiameter) / 2f
                        val top = 8.dp.toPx()
                        val arcSize = Size(arcDiameter, arcDiameter)
                        val startAngle = 190f
                        val totalSweep = 160f

                        fun speedToAngle(speed: Float): Float =
                            (speed / maxGaugeSpeed).coerceIn(0f, 1f) * totalSweep

                        // Segmented zone track showing 0-110 (cyan), 110-120 (yellow), 120-140 (orange), 140-200 (red)
                        val zoneSegments = listOf(
                            Triple(0f, 110f, primaryColor.copy(alpha = 0.28f)),
                            Triple(110f, 120f, zoneYellow.copy(alpha = 0.55f)),
                            Triple(120f, 140f, zoneOrange.copy(alpha = 0.60f)),
                            Triple(140f, 200f, zoneRed.copy(alpha = 0.65f))
                        )
                        zoneSegments.forEach { (fromSpd, toSpd, segColor) ->
                            drawArc(
                                color = segColor,
                                startAngle = startAngle + speedToAngle(fromSpd),
                                sweepAngle = speedToAngle(toSpd) - speedToAngle(fromSpd),
                                useCenter = false,
                                topLeft = Offset(left, top),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Butt)
                            )
                        }

                        // Subtle soft glow behind whole active gauge when in warning/high speed zone
                        if (activeSpeed >= 110f) {
                            drawArc(
                                color = gaugeAccent.copy(alpha = 0.26f),
                                startAngle = startAngle,
                                sweepAngle = totalSweep,
                                useCenter = false,
                                topLeft = Offset(left, top),
                                size = arcSize,
                                style = Stroke(width = strokeW + 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // Whole active speed sweep adopting dynamic zone color
                        val sweep = (totalSweep * animatedFraction).coerceAtLeast(if (gps.status == GpsStatus.ACTIVE) 4f else 0f)
                        if (sweep > 0f) {
                            drawArc(
                                color = gaugeAccent,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(left, top),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        // Precision tick marks tinted to match whole-gauge color zone (or natural zone color when idle)
                        val center = Offset(size.width / 2f, top + arcDiameter / 2f)
                        val tickOuterR = arcDiameter / 2f - strokeW - 3.dp.toPx()
                        val tickSpeeds = listOf(0f, 20f, 40f, 60f, 80f, 100f, 110f, 120f, 140f, 160f, 180f, 200f)
                        tickSpeeds.forEach { spd ->
                            val angleRad = ((startAngle + speedToAngle(spd)) * PI / 180.0)
                            val isMajor = spd == 0f || spd == 110f || spd == 120f || spd == 140f || spd == 200f
                            val innerLen = if (isMajor) 8.dp.toPx() else 4.5.dp.toPx()
                            val tickColor = when {
                                activeSpeed >= 110f -> gaugeAccent.copy(alpha = if (spd <= activeSpeed) 1f else 0.4f)
                                spd >= 140f -> zoneRed
                                spd >= 120f -> zoneOrange
                                spd >= 110f -> zoneYellow
                                spd <= activeSpeed -> primaryColor
                                else -> Color.White.copy(alpha = 0.35f)
                            }
                            val p1 = Offset(
                                center.x + (tickOuterR * cos(angleRad)).toFloat(),
                                center.y + (tickOuterR * sin(angleRad)).toFloat()
                            )
                            val p2 = Offset(
                                center.x + ((tickOuterR - innerLen) * cos(angleRad)).toFloat(),
                                center.y + ((tickOuterR - innerLen) * sin(angleRad)).toFloat()
                            )
                            drawLine(
                                color = tickColor,
                                start = p1,
                                end = p2,
                                strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Digital Speed Readout inside the gauge — colors shift with the whole gauge
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 18.dp)
                    ) {
                        Text(
                            text = if (gps.status == GpsStatus.ACTIVE) gps.speedKmh.roundToInt().toString() else "--",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = speedFontSp,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (activeSpeed >= 110f) gaugeAccent else Color.White
                        )
                        Text(
                            text = if (gps.status == GpsStatus.ACTIVE) {
                                "km/h • حداکثر ${gps.maxSpeedKmh.roundToInt()}"
                            } else {
                                "km/h"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = gaugeAccent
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "کنترل رسانه",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = onOpenMusicApp,
                modifier = Modifier.testTag("open_music_app_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "باز کردن پخش‌کننده",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Tactile playback buttons (next/play/prev — RTL aware)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.testTag("media_prev_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "آهنگ قبلی",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }
            Surface(
                onClick = onPlayPause,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("media_play_pause_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "پخش یا توقف",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("media_next_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "آهنگ بعدی",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Live AudioManager volume slider with percentage badge
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "بلندی صدا",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${telemetry.volumePercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("media_mute_button")
                ) {
                    Icon(
                        imageVector = if (telemetry.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = "قطع یا وصل صدا",
                        tint = if (telemetry.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Slider(
                    value = telemetry.volumePercent.toFloat(),
                    onValueChange = { onVolumeChange(it.roundToInt()) },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.weight(1f)
                )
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
