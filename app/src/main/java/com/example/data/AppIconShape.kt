package com.example.data

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Common launcher app icon mask shapes selectable in Settings and applied live
 * across the App Drawer, Dashboard Favorites widget, Bottom Dock, and Landscape Rail.
 */
enum class AppIconShape(val labelFa: String) {
    ROUNDED_SQUARE("مربع گرد"),
    CIRCLE("دایره"),
    SQUIRCLE("اسکوئرکل"),
    SQUARE("مربع"),
    TEARDROP("قطره"),
    HEXAGON("شش‌ضلعی"),
    DIAMOND("الماس"),
    PEBBLE("برگ / گلبرگ");

    fun toShape(): Shape = when (this) {
        ROUNDED_SQUARE -> RoundedCornerShape(percent = 26)
        CIRCLE -> CircleShape
        SQUIRCLE -> SquircleShape
        SQUARE -> RoundedCornerShape(4.dp)
        TEARDROP -> RoundedCornerShape(
            topStartPercent = 50,
            topEndPercent = 50,
            bottomEndPercent = 12,
            bottomStartPercent = 50
        )
        HEXAGON -> HexagonShape
        DIAMOND -> DiamondShape
        PEBBLE -> RoundedCornerShape(
            topStartPercent = 48,
            topEndPercent = 16,
            bottomEndPercent = 48,
            bottomStartPercent = 16
        )
    }

    companion object {
        fun fromName(name: String?): AppIconShape =
            entries.firstOrNull { it.name == name } ?: ROUNDED_SQUARE
    }
}

private val SquircleShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val rx = w / 2f
    val ry = h / 2f
    val n = 4.2f
    val steps = 64
    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * (2.0 * PI)
        val ct = cos(t)
        val st = sin(t)
        val x = cx + (sign(ct) * abs(ct).pow(2.0 / n)).toFloat() * rx
        val y = cy + (sign(st) * abs(st).pow(2.0 / n)).toFloat() * ry
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val HexagonShape: Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(cx, cy)
    for (i in 0 until 6) {
        val angle = (PI / 180.0) * (60 * i - 30)
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private val DiamondShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = w * 0.14f
    moveTo(cx - r * 0.65f, r * 0.65f)
    quadraticTo(cx, 0f, cx + r * 0.65f, r * 0.65f)
    lineTo(w - r * 0.65f, cy - r * 0.65f)
    quadraticTo(w, cy, w - r * 0.65f, cy + r * 0.65f)
    lineTo(cx + r * 0.65f, h - r * 0.65f)
    quadraticTo(cx, h, cx - r * 0.65f, h - r * 0.65f)
    lineTo(r * 0.65f, cy + r * 0.65f)
    quadraticTo(0f, cy, r * 0.65f, cy - r * 0.65f)
    close()
}

val LocalAppIconShape = compositionLocalOf { AppIconShape.ROUNDED_SQUARE }
val LocalAppIconSizeDp = compositionLocalOf { 52.dp }
