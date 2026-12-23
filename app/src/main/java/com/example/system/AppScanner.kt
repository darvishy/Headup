package com.example.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import com.example.data.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class AppScanner(
    private val context: Context,
    val iconPackManager: IconPackManager = IconPackManager(context)
) {

    // In-memory LRU icon cache storing unmasked full-bleed square bitmaps (or active third-party
    // icon pack bitmaps) so custom launcher icon shapes apply cleanly everywhere
    private val iconCache = object : LruCache<String, Bitmap>(200) {}

    fun clearIconCache() {
        iconCache.evictAll()
    }

    suspend fun loadInstalledApps(iconPackPackage: String? = null): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val selfPkg = context.packageName
        val resolveInfos = runCatching {
            pm.queryIntentActivities(intent, 0)
        }.getOrDefault(emptyList())

        val loadedPack = iconPackManager.loadIconPack(iconPackPackage)
        val packKey = loadedPack?.packageName ?: "default"

        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != selfPkg }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
                val cacheKey = "$packKey|$pkg/$act"
                val icon = iconCache.get(cacheKey) ?: run {
                    val originalDrawable = runCatching { info.loadIcon(pm) }.getOrNull()
                    val packBitmap = loadedPack?.let { pack ->
                        iconPackManager.resolveIcon(
                            pack = pack,
                            appPackage = pkg,
                            appActivity = act,
                            fallbackDrawable = originalDrawable,
                            sizePx = 168
                        )
                    }
                    val bmp = packBitmap ?: drawableToUnmaskedSquareBitmap(originalDrawable)
                    if (bmp != null) iconCache.put(cacheKey, bmp)
                    bmp
                }
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = icon
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            runCatching {
                val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
        }
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun openDefaultHomeSettings() {
        val primary = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching { context.startActivity(primary); true }.getOrDefault(false)
        if (!started) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    /**
     * Converts any installed app icon into a crisp full-bleed square Bitmap WITHOUT Android's
     * built-in AdaptiveIconDrawable circle/squircle mask. This ensures Compose shape clipping
     * visibly transforms EVERY icon into Circle, Square, Squircle, Hexagon, Diamond, etc.
     */
    private fun drawableToUnmaskedSquareBitmap(drawable: Drawable?, sizePx: Int = 168): Bitmap? {
        if (drawable == null) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
                val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                // Standard Android adaptive icon layer is 108dp with 72dp visible viewport -> 1/6 overshoot per side
                val inset = (sizePx * 0.22f).roundToInt()
                val left = -inset
                val top = -inset
                val right = sizePx + inset
                val bottom = sizePx + inset

                drawable.background?.let { bg ->
                    bg.setBounds(left, top, right, bottom)
                    bg.draw(canvas)
                } ?: canvas.drawColor(Color.rgb(24, 34, 52))

                drawable.foreground?.let { fg ->
                    fg.setBounds(left, top, right, bottom)
                    fg.draw(canvas)
                }
                bitmap
            } else {
                // Legacy / non-adaptive icon: render once to inspect outer transparency
                val raw = if (drawable is BitmapDrawable && drawable.bitmap != null) {
                    Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
                } else {
                    val tmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                    val tmpCanvas = Canvas(tmp)
                    drawable.setBounds(0, 0, sizePx, sizePx)
                    drawable.draw(tmpCanvas)
                    tmp
                }

                if (hasTransparentOuterCorners(raw)) {
                    // Seat legacy shaped/transparent icons onto a clean unified full-bleed plate
                    // so every selected launcher mask shape renders sharply and uniformly
                    val plated = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(plated)
                    canvas.drawColor(samplePlateBackgroundColor(raw))
                    val pad = (sizePx * 0.14f).roundToInt()
                    val inner = sizePx - pad * 2
                    val scaled = Bitmap.createScaledBitmap(raw, inner, inner, true)
                    canvas.drawBitmap(scaled, pad.toFloat(), pad.toFloat(), null)
                    if (scaled !== raw) scaled.recycle()
                    raw.recycle()
                    plated
                } else {
                    raw
                }
            }
        }.getOrNull()
    }

    private fun hasTransparentOuterCorners(bitmap: Bitmap): Boolean {
        val w = bitmap.width
        val h = bitmap.height
        val off = (w * 0.06f).roundToInt().coerceAtLeast(1)
        val corners = listOf(
            bitmap.getPixel(off, off),
            bitmap.getPixel(w - 1 - off, off),
            bitmap.getPixel(off, h - 1 - off),
            bitmap.getPixel(w - 1 - off, h - 1 - off)
        )
        return corners.count { Color.alpha(it) < 200 } >= 2
    }

    private fun samplePlateBackgroundColor(bitmap: Bitmap): Int {
        // Sample opaque pixels and blend lightly toward deep dark slate for cohesive cockpit styling
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0
        val step = (bitmap.width / 10).coerceAtLeast(1)
        for (y in step until bitmap.height step step) {
            for (x in step until bitmap.width step step) {
                val px = bitmap.getPixel(x, y)
                if (Color.alpha(px) > 180) {
                    rSum += Color.red(px)
                    gSum += Color.green(px)
                    bSum += Color.blue(px)
                    count++
                }
            }
        }
        if (count == 0) return Color.rgb(24, 36, 54)
        val avgR = (rSum / count).toInt()
        val avgG = (gSum / count).toInt()
        val avgB = (bSum / count).toInt()
        // Subtle 22% brand tint mixed into dark glass base so icons stay vibrant yet unified
        val r = (22 * 0.78f + avgR * 0.22f).roundToInt().coerceIn(0, 255)
        val g = (32 * 0.78f + avgG * 0.22f).roundToInt().coerceIn(0, 255)
        val b = (48 * 0.78f + avgB * 0.22f).roundToInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }
}
