package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.VehicleColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Hardware-independent car body paint engine that isolates ONLY the painted
 * metallic body panels of each normalized vehicle photo. The obsidian sky,
 * wet asphalt road, tire reflections, cyan lane lines, headlights, headlight
 * beams, red taillights, and dark tinted glass remain 100% untouched original
 * pixels across Silver, glossy obsidian Black, and showroom pearl White.
 */
object VehiclePaintRenderer {

    private const val THUMB_CACHE_SIZE = 24
    private const val FULL_CACHE_SIZE = 3

    private data class BodyRoi(
        val x0: Float = 0.15f,
        val x1: Float = 0.71f,
        val y0: Float = 0.36f,
        val y1: Float = 0.72f
    )

    private fun roiForDrawable(@DrawableRes resId: Int): BodyRoi = when (resId) {
        R.drawable.img_peugeot_405_mi16_1797840787223,
        R.drawable.peugeot_405_lights_off_1797848588728 -> BodyRoi(0.16f, 0.70f, 0.44f, 0.72f)
        R.drawable.car_peugeot_207_1797887246709 -> BodyRoi(0.16f, 0.70f, 0.36f, 0.72f)
        R.drawable.car_peugeot_206_1797887247717 -> BodyRoi(0.16f, 0.71f, 0.35f, 0.72f)
        R.drawable.car_peugeot_pars_1797887248135 -> BodyRoi(0.15f, 0.71f, 0.38f, 0.72f)
        R.drawable.car_samand_1797887248252 -> BodyRoi(0.15f, 0.71f, 0.38f, 0.72f)
        R.drawable.car_dena_r_1797887285824 -> BodyRoi(0.15f, 0.71f, 0.37f, 0.72f)
        R.drawable.car_tara_1797887266698 -> BodyRoi(0.15f, 0.71f, 0.38f, 0.72f)
        R.drawable.car_reera_1797887267639 -> BodyRoi(0.15f, 0.71f, 0.34f, 0.69f)
        R.drawable.car_pride_1797887266073 -> BodyRoi(0.16f, 0.70f, 0.41f, 0.72f)
        R.drawable.car_tiba_2_1797887266698 -> BodyRoi(0.15f, 0.71f, 0.36f, 0.72f)
        R.drawable.car_quick_1797887266983 -> BodyRoi(0.15f, 0.71f, 0.36f, 0.72f)
        R.drawable.car_atlas_1797887282087 -> BodyRoi(0.15f, 0.71f, 0.36f, 0.72f)
        R.drawable.car_shahin_v2_1797887300965 -> BodyRoi(0.15f, 0.71f, 0.40f, 0.72f)
        R.drawable.car_tondar_90_1797887282341 -> BodyRoi(0.15f, 0.71f, 0.36f, 0.72f)
        R.drawable.car_xantia_1797887284049 -> BodyRoi(0.15f, 0.71f, 0.42f, 0.72f)
        else -> BodyRoi()
    }

    private val thumbCache = object : LruCache<String, ImageBitmap>(THUMB_CACHE_SIZE) {}
    private val fullCache = object : LruCache<String, ImageBitmap>(FULL_CACHE_SIZE) {}

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun getCached(@DrawableRes resId: Int, color: VehicleColor, thumbnail: Boolean): ImageBitmap? {
        if (color == VehicleColor.SILVER) return null
        val key = "body_v2_${resId}_${color.name}_$thumbnail"
        val cache = if (thumbnail) thumbCache else fullCache
        return synchronized(cache) { cache.get(key) }
    }

    suspend fun loadPaintedBitmap(
        context: Context,
        @DrawableRes resId: Int,
        color: VehicleColor,
        thumbnail: Boolean
    ): ImageBitmap? {
        if (color == VehicleColor.SILVER) return null
        val key = "body_v2_${resId}_${color.name}_$thumbnail"
        val cache = if (thumbnail) thumbCache else fullCache
        synchronized(cache) {
            cache.get(key)?.let { return it }
        }

        return withContext(Dispatchers.Default) {
            runCatching {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                    inMutable = true
                    if (thumbnail) inSampleSize = 4
                }
                val decoded = BitmapFactory.decodeResource(context.resources, resId, opts)
                    ?: return@runCatching null
                val bitmap = if (decoded.isMutable && decoded.config == Bitmap.Config.ARGB_8888) {
                    decoded
                } else {
                    decoded.copy(Bitmap.Config.ARGB_8888, true).also {
                        if (decoded !== it) decoded.recycle()
                    }
                }
                applyBodyOnlyPaint(bitmap, color, roiForDrawable(resId))
                val img = bitmap.asImageBitmap()
                synchronized(cache) { cache.put(key, img) }
                img
            }.getOrNull()
        }
    }

    private fun applyBodyOnlyPaint(bitmap: Bitmap, color: VehicleColor, roi: BodyRoi) {
        val w = bitmap.width
        val h = bitmap.height
        val total = w * h
        val pixels = IntArray(total)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val isBlack = color == VehicleColor.BLACK
        val invW = 1f / w.toFloat()
        val invH = 1f / h.toFloat()

        // Precompute horizontal envelope weights so inner loop stays ultra-fast
        val xWeights = FloatArray(w) { x ->
            val xf = x * invW
            smoothstep(roi.x0 - 0.015f, roi.x0 + 0.012f, xf) *
                (1f - smoothstep(roi.x1 - 0.012f, roi.x1 + 0.018f, xf))
        }

        for (y in 0 until h) {
            val yf = y * invH
            val vy = smoothstep(roi.y0 - 0.015f, roi.y0 + 0.012f, yf) *
                (1f - smoothstep(roi.y1 - 0.012f, roi.y1 + 0.020f, yf))
            if (vy < 0.004f) continue

            val rowOffset = y * w
            for (x in 0 until w) {
                val env = xWeights[x] * vy
                if (env < 0.005f) continue

                val i = rowOffset + x
                val px = pixels[i]
                val a = px and 0xFF000000.toInt()
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF

                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                // Keep dark sky, tires, wheel wells, black trim & tinted glass 100% untouched
                if (lum <= 32f) continue

                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val sat = (maxC - minC).toFloat()

                // Keep neon cyan road bounces & red brake/tail lights 100% untouched
                val cyan = smoothstep(48f, 78f, (b - r).toFloat())
                val redTail = smoothstep(26f, 50f, (r - g).toFloat())
                val lowCut = smoothstep(32f, 52f, lum)
                val satCut = 1f - smoothstep(52f, 84f, sat)

                // Smooth per-pixel headlight core protection on front of vehicle
                val xf = x * invW
                val highCut = if (xf > 0.56f) {
                    1f - smoothstep(214f, 236f, lum)
                } else {
                    1f - smoothstep(236f, 250f, lum)
                }

                val mask = env * lowCut * highCut * (1f - cyan) * (1f - redTail) * satCut
                if (mask < 0.01f) continue

                val tr: Float
                val tg: Float
                val tb: Float
                if (isBlack) {
                    // Cool obsidian jet-black metallic lacquer — no ambient lighting shift
                    val t = ((lum - 32f) / 200f).coerceIn(0f, 1f)
                    val targetL = 8f + t.pow(1.80f) * 52f
                    tr = targetL * 0.88f
                    tg = targetL * 0.95f
                    tb = targetL * 1.09f
                } else {
                    // Neutral showroom pearl-white body paint — zero glow on road, sky, or lamps
                    val t = ((lum - 32f) / 192f).coerceIn(0f, 1f)
                    val targetL = 108f + t.pow(0.56f) * 140f
                    tr = targetL * 0.99f
                    tg = targetL * 1.00f
                    tb = targetL * 1.01f
                }

                val invMask = 1f - mask
                val nr = (r * invMask + tr * mask).roundToInt().coerceIn(0, 255)
                val ng = (g * invMask + tg * mask).roundToInt().coerceIn(0, 255)
                val nb = (b * invMask + tb * mask).roundToInt().coerceIn(0, 255)

                pixels[i] = a or (nr shl 16) or (ng shl 8) or nb
            }
        }

        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}

/**
 * Remembers the body-only painted ImageBitmap for [resId] in [color], returning
 * null when [color] is [VehicleColor.SILVER] so the caller draws the original asset.
 */
@Composable
fun rememberPaintedVehicleBitmap(
    @DrawableRes resId: Int,
    color: VehicleColor,
    thumbnail: Boolean
): ImageBitmap? {
    val context = LocalContext.current
    val initial = if (color == VehicleColor.SILVER) {
        null
    } else {
        VehiclePaintRenderer.getCached(resId, color, thumbnail)
    }
    val state by produceState(
        initialValue = initial,
        key1 = resId,
        key2 = color,
        key3 = thumbnail
    ) {
        value = if (color == VehicleColor.SILVER) {
            null
        } else {
            VehiclePaintRenderer.loadPaintedBitmap(
                context = context.applicationContext,
                resId = resId,
                color = color,
                thumbnail = thumbnail
            )
        }
    }
    return state
}
