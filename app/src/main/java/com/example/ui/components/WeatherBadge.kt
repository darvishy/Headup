package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeatherCondition
import com.example.data.WeatherState
import com.example.data.WeatherStatus
import com.example.ui.theme.JetBrainsMonoFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WeatherCenterModule(
    weather: WeatherState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 44.dp,
    compact: Boolean = false
) {
    val accentTint = when (weather.status) {
        WeatherStatus.READY -> when (weather.condition) {
            WeatherCondition.CLEAR -> if (weather.isDay) Color(0xFFFFCA28) else Color(0xFF90CAF9)
            WeatherCondition.PARTLY_CLOUDY -> Color(0xFFFFD54F)
            WeatherCondition.CLOUDY, WeatherCondition.FOG -> Color(0xFFB0BEC5)
            WeatherCondition.DRIZZLE, WeatherCondition.RAIN -> Color(0xFF4FC3F7)
            WeatherCondition.SNOW -> Color(0xFFE1F5FE)
            WeatherCondition.THUNDERSTORM -> Color(0xFFFFAB40)
        }
        WeatherStatus.LOADING -> MaterialTheme.colorScheme.primary
        WeatherStatus.OFFLINE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val cdText = when (weather.status) {
        WeatherStatus.READY -> "وضعیت هوا: ${weather.condition.labelFa}، ${weather.temperatureC?.roundToInt() ?: 0} درجه سانتی‌گراد. برای به‌روزرسانی ضربه بزنید."
        WeatherStatus.LOADING -> "در حال دریافت وضعیت آب و هوا"
        WeatherStatus.OFFLINE -> "آب و هوا در دسترس نیست. برای تلاش مجدد ضربه بزنید."
    }

    Surface(
        onClick = onRefresh,
        shape = RoundedCornerShape(18.dp),
        color = accentTint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accentTint.copy(alpha = 0.28f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = cdText }
            .testTag("weather_center_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
        ) {
            if (weather.status == WeatherStatus.LOADING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(iconSize * 0.62f),
                    strokeWidth = 2.5.dp,
                    color = accentTint
                )
            } else {
                WeatherConditionIcon(
                    condition = if (weather.status == WeatherStatus.READY) weather.condition else WeatherCondition.PARTLY_CLOUDY,
                    isDay = weather.isDay,
                    isOffline = weather.status == WeatherStatus.OFFLINE,
                    modifier = Modifier.size(iconSize)
                )
            }

            Column(verticalArrangement = Arrangement.Center) {
                val tempText = when {
                    weather.status == WeatherStatus.READY && weather.temperatureC != null -> "${weather.temperatureC.roundToInt()}°"
                    weather.status == WeatherStatus.LOADING -> "--°"
                    else -> "آفلاین"
                }
                Text(
                    text = tempText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (compact) 18.sp else 23.sp,
                        fontFamily = if (weather.status == WeatherStatus.OFFLINE) MaterialTheme.typography.titleSmall.fontFamily else JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )

                val subLabel = when (weather.status) {
                    WeatherStatus.READY -> {
                        if (!compact && !weather.cityName.isNullOrBlank()) {
                            "${weather.condition.labelFa} • ${weather.cityName}"
                        } else {
                            weather.condition.labelFa
                        }
                    }
                    WeatherStatus.LOADING -> "در حال دریافت..."
                    WeatherStatus.OFFLINE -> "لمس برای تلاش"
                }
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Large, vibrant custom-drawn OLED weather icon matching the current WMO weather condition.
 */
@Composable
fun WeatherConditionIcon(
    condition: WeatherCondition,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    isOffline: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val alpha = if (isOffline) 0.45f else 1f

        val sunCore = Color(0xFFFFD54F).copy(alpha = alpha)
        val sunEdge = Color(0xFFFF9800).copy(alpha = alpha)
        val cloudLight = Color(0xFFF1F5F9).copy(alpha = alpha)
        val cloudMid = Color(0xFF94A3B8).copy(alpha = alpha)
        val cloudDark = Color(0xFF475569).copy(alpha = alpha)
        val rainColor = Color(0xFF38BDF8).copy(alpha = alpha)
        val snowColor = Color(0xFFE0F2FE).copy(alpha = alpha)
        val moonColor = Color(0xFFBFDBFE).copy(alpha = alpha)
        val boltColor = Color(0xFFFFC107).copy(alpha = alpha)

        fun drawSun(center: Offset, radius: Float, withRays: Boolean = true) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(sunCore.copy(alpha = 0.36f * alpha), Color.Transparent),
                    center = center,
                    radius = radius * 2.0f
                ),
                radius = radius * 2.0f,
                center = center
            )
            if (withRays) {
                val rayCount = 8
                val rStart = radius * 1.24f
                val rEnd = radius * 1.58f
                for (i in 0 until rayCount) {
                    val angle = (i * (360.0 / rayCount)) * PI / 180.0
                    drawLine(
                        color = sunCore,
                        start = Offset(center.x + (rStart * cos(angle)).toFloat(), center.y + (rStart * sin(angle)).toFloat()),
                        end = Offset(center.x + (rEnd * cos(angle)).toFloat(), center.y + (rEnd * sin(angle)).toFloat()),
                        strokeWidth = (w * 0.06f).coerceAtLeast(1.6f),
                        cap = StrokeCap.Round
                    )
                }
            }
            drawCircle(
                brush = Brush.linearGradient(colors = listOf(sunCore, sunEdge)),
                radius = radius,
                center = center
            )
        }

        fun drawMoon(center: Offset, radius: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(moonColor.copy(alpha = 0.28f * alpha), Color.Transparent),
                    center = center,
                    radius = radius * 1.9f
                ),
                radius = radius * 1.9f,
                center = center
            )
            drawCircle(color = moonColor, radius = radius, center = center)
            drawCircle(
                color = Color(0xFF0B1220).copy(alpha = 0.92f),
                radius = radius * 0.82f,
                center = Offset(center.x + radius * 0.38f, center.y - radius * 0.24f)
            )
            // Twinkling tiny stars
            drawCircle(color = Color.White.copy(alpha = 0.85f * alpha), radius = w * 0.028f, center = Offset(w * 0.78f, h * 0.24f))
            drawCircle(color = Color.White.copy(alpha = 0.65f * alpha), radius = w * 0.020f, center = Offset(w * 0.86f, h * 0.44f))
        }

        fun drawCloud(baseX: Float, baseY: Float, cloudW: Float, cloudH: Float, topColor: Color, bottomColor: Color) {
            val brush = Brush.verticalGradient(
                colors = listOf(topColor, bottomColor),
                startY = baseY - cloudH * 0.9f,
                endY = baseY + cloudH * 0.2f
            )
            drawRoundRect(
                brush = brush,
                topLeft = Offset(baseX, baseY - cloudH * 0.44f),
                size = Size(cloudW, cloudH * 0.56f),
                cornerRadius = CornerRadius(cloudH * 0.30f, cloudH * 0.30f)
            )
            drawCircle(
                brush = brush,
                radius = cloudH * 0.34f,
                center = Offset(baseX + cloudW * 0.34f, baseY - cloudH * 0.42f)
            )
            drawCircle(
                brush = brush,
                radius = cloudH * 0.42f,
                center = Offset(baseX + cloudW * 0.60f, baseY - cloudH * 0.50f)
            )
        }

        when (condition) {
            WeatherCondition.CLEAR -> {
                if (isDay) {
                    drawSun(Offset(w * 0.50f, h * 0.50f), w * 0.24f, withRays = true)
                } else {
                    drawMoon(Offset(w * 0.46f, h * 0.52f), w * 0.27f)
                }
            }
            WeatherCondition.PARTLY_CLOUDY -> {
                if (isDay) {
                    drawSun(Offset(w * 0.64f, h * 0.34f), w * 0.17f, withRays = true)
                } else {
                    drawMoon(Offset(w * 0.66f, h * 0.32f), w * 0.16f)
                }
                drawCloud(w * 0.10f, h * 0.72f, w * 0.72f, h * 0.48f, cloudLight, cloudMid)
            }
            WeatherCondition.CLOUDY -> {
                drawCloud(w * 0.24f, h * 0.54f, w * 0.64f, h * 0.42f, cloudMid, cloudDark)
                drawCloud(w * 0.08f, h * 0.72f, w * 0.76f, h * 0.50f, cloudLight, cloudMid)
            }
            WeatherCondition.FOG -> {
                drawCloud(w * 0.12f, h * 0.54f, w * 0.76f, h * 0.44f, cloudLight, cloudMid)
                val fogYs = listOf(0.68f, 0.80f, 0.91f)
                fogYs.forEachIndexed { idx, yR ->
                    drawLine(
                        color = cloudMid.copy(alpha = (0.75f - idx * 0.15f) * alpha),
                        start = Offset(w * (0.14f + idx * 0.06f), h * yR),
                        end = Offset(w * (0.86f - idx * 0.04f), h * yR),
                        strokeWidth = (h * 0.065f).coerceAtLeast(2f),
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherCondition.DRIZZLE -> {
                drawCloud(w * 0.10f, h * 0.58f, w * 0.80f, h * 0.48f, cloudLight, cloudMid)
                listOf(0.32f, 0.54f, 0.74f).forEach { rx ->
                    drawCircle(
                        color = rainColor,
                        radius = (w * 0.048f).coerceAtLeast(1.8f),
                        center = Offset(w * rx, h * 0.80f)
                    )
                }
            }
            WeatherCondition.RAIN -> {
                drawCloud(w * 0.10f, h * 0.56f, w * 0.80f, h * 0.48f, cloudMid, cloudDark)
                listOf(0.28f, 0.48f, 0.68f).forEachIndexed { i, rx ->
                    val yStart = if (i == 1) 0.70f else 0.66f
                    drawLine(
                        color = rainColor,
                        start = Offset(w * rx, h * yStart),
                        end = Offset(w * (rx - 0.08f), h * (yStart + 0.22f)),
                        strokeWidth = (w * 0.065f).coerceAtLeast(2f),
                        cap = StrokeCap.Round
                    )
                }
            }
            WeatherCondition.SNOW -> {
                drawCloud(w * 0.10f, h * 0.56f, w * 0.80f, h * 0.48f, cloudLight, cloudMid)
                listOf(
                    Offset(w * 0.28f, h * 0.78f),
                    Offset(w * 0.50f, h * 0.86f),
                    Offset(w * 0.72f, h * 0.76f)
                ).forEach { c ->
                    drawCircle(color = snowColor, radius = (w * 0.052f).coerceAtLeast(2f), center = c)
                }
            }
            WeatherCondition.THUNDERSTORM -> {
                drawCloud(w * 0.10f, h * 0.54f, w * 0.80f, h * 0.46f, cloudMid, cloudDark)
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.56f)
                    lineTo(w * 0.38f, h * 0.76f)
                    lineTo(w * 0.50f, h * 0.76f)
                    lineTo(w * 0.42f, h * 0.96f)
                }
                drawPath(
                    path = bolt,
                    color = boltColor,
                    style = Stroke(width = (w * 0.075f).coerceAtLeast(2.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawLine(
                    color = rainColor,
                    start = Offset(w * 0.72f, h * 0.68f),
                    end = Offset(w * 0.64f, h * 0.88f),
                    strokeWidth = (w * 0.058f).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
