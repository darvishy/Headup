package com.example.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import kotlin.math.abs
import kotlin.math.roundToInt

data class InstalledIconPack(
    val packageName: String,
    val label: String,
    val previewIcon: Bitmap? = null
)

class LoadedIconPack(
    val packageName: String,
    val resources: Resources,
    val componentDrawables: Map<String, String>,
    val packageDrawables: Map<String, String>,
    val iconBacks: List<Bitmap>,
    val iconMask: Bitmap?,
    val iconUpon: Bitmap?,
    val scaleFactor: Float
)

/**
 * Discovers installed third-party Android icon packs (Nova, ADW, Apex, Lawnchair, GO Launcher, etc.)
 * and resolves themed app icons or fallback ADW mask compositions from each pack's appfilter.xml.
 */
class IconPackManager(private val context: Context) {

    fun discoverIconPacks(): List<InstalledIconPack> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val discovered = LinkedHashMap<String, InstalledIconPack>()

        val actionQueries = listOf(
            "org.adw.launcher.THEMES",
            "org.adw.launcher.icons.ACTION_PICK_ICON",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.fede.launcher.THEME_ICONPACK",
            "com.gau.go.launcherex.theme",
            "home.solo.launcher.free.THEMES",
            "com.dlto.atom.launcher.THEME"
        )
        val mainCategoryQueries = listOf(
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.fede.launcher.THEME_ICONPACK"
        )

        val intents = buildList {
            actionQueries.forEach { add(Intent(it)) }
            mainCategoryQueries.forEach { cat ->
                add(Intent(Intent.ACTION_MAIN).apply { addCategory(cat) })
            }
        }

        for (intent in intents) {
            val results = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(intent, 0)
                }
            }.getOrDefault(emptyList())

            for (info in results) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == selfPkg || discovered.containsKey(pkg)) continue
                val label = runCatching {
                    val appInfo = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(appInfo)?.toString()?.trim()
                }.getOrNull().takeUnless { it.isNullOrBlank() }
                    ?: info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() }
                    ?: pkg
                val preview = runCatching {
                    drawableToBitmap(info.loadIcon(pm), sizePx = 120)
                }.getOrNull()
                discovered[pkg] = InstalledIconPack(
                    packageName = pkg,
                    label = label,
                    previewIcon = preview
                )
            }
        }

        return discovered.values.sortedBy { it.label.lowercase() }
    }

    fun loadIconPack(packageName: String?): LoadedIconPack? {
        if (packageName.isNullOrBlank()) return null
        val pm = context.packageManager
        val resources = runCatching { pm.getResourcesForApplication(packageName) }.getOrNull() ?: return null

        val componentMap = HashMap<String, String>()
        val packageMap = HashMap<String, String>()
        val backNames = ArrayList<String>()
        var maskName: String? = null
        var uponName: String? = null
        var scale = 1.0f

        val xmlResId = resources.getIdentifier("appfilter", "xml", packageName)
        if (xmlResId != 0) {
            runCatching {
                val parser = resources.getXml(xmlResId)
                try {
                    parseAppFilter(parser, componentMap, packageMap, backNames, { maskName = it }, { uponName = it }, { scale = it })
                } finally {
                    parser.close()
                }
            }
        } else {
            // Some third-party icon packs bundle appfilter.xml inside assets/ instead of res/xml/
            runCatching {
                resources.assets.open("appfilter.xml").use { input ->
                    val factory = XmlPullParserFactory.newInstance()
                    factory.isNamespaceAware = false
                    val parser = factory.newPullParser()
                    parser.setInput(input, "UTF-8")
                    parseAppFilter(parser, componentMap, packageMap, backNames, { maskName = it }, { uponName = it }, { scale = it })
                }
            }
        }

        val iconBacks = backNames.mapNotNull { loadPackBitmap(resources, packageName, it, 168) }
        val iconMask = maskName?.let { loadPackBitmap(resources, packageName, it, 168) }
        val iconUpon = uponName?.let { loadPackBitmap(resources, packageName, it, 168) }

        return LoadedIconPack(
            packageName = packageName,
            resources = resources,
            componentDrawables = componentMap,
            packageDrawables = packageMap,
            iconBacks = iconBacks,
            iconMask = iconMask,
            iconUpon = iconUpon,
            scaleFactor = scale.coerceIn(0.45f, 1.3f)
        )
    }

    fun resolveIcon(
        pack: LoadedIconPack,
        appPackage: String,
        appActivity: String,
        fallbackDrawable: Drawable?,
        sizePx: Int = 168
    ): Bitmap? {
        val exactKey = "ComponentInfo{$appPackage/$appActivity}"
        val shortActivity = if (appActivity.startsWith("$appPackage.")) {
            appActivity.removePrefix(appPackage)
        } else {
            appActivity
        }
        val shortKey = "ComponentInfo{$appPackage/$shortActivity}"

        val drawableName = pack.componentDrawables[exactKey]
            ?: pack.componentDrawables[shortKey]
            ?: pack.packageDrawables[appPackage]

        if (!drawableName.isNullOrBlank()) {
            loadPackBitmap(pack.resources, pack.packageName, drawableName, sizePx)?.let { return it }
        }

        // Unthemed app fallback using the icon pack's own iconback / iconmask / iconupon layers
        if (fallbackDrawable != null && (pack.iconBacks.isNotEmpty() || pack.iconMask != null || pack.iconUpon != null)) {
            return composeWithPackMask(pack, appPackage, fallbackDrawable, sizePx)
        }

        return null
    }

    private fun parseAppFilter(
        parser: XmlPullParser,
        componentMap: MutableMap<String, String>,
        packageMap: MutableMap<String, String>,
        backNames: MutableList<String>,
        onMask: (String) -> Unit,
        onUpon: (String) -> Unit,
        onScale: (Float) -> Unit
    ) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                when (parser.name?.lowercase()) {
                    "item" -> {
                        val comp = parser.getAttributeValue(null, "component")?.trim()
                        val drawable = parser.getAttributeValue(null, "drawable")?.trim()
                        if (!comp.isNullOrBlank() && !drawable.isNullOrBlank()) {
                            componentMap[comp] = drawable
                            val pkg = extractPackageFromComponent(comp)
                            if (pkg != null && !packageMap.containsKey(pkg)) {
                                packageMap[pkg] = drawable
                            }
                        }
                    }
                    "iconback" -> {
                        for (i in 0 until parser.attributeCount) {
                            val name = parser.getAttributeValue(i)?.trim()
                            if (!name.isNullOrBlank()) backNames.add(name)
                        }
                    }
                    "iconmask" -> {
                        for (i in 0 until parser.attributeCount) {
                            val name = parser.getAttributeValue(i)?.trim()
                            if (!name.isNullOrBlank()) {
                                onMask(name)
                                break
                            }
                        }
                    }
                    "iconupon" -> {
                        for (i in 0 until parser.attributeCount) {
                            val name = parser.getAttributeValue(i)?.trim()
                            if (!name.isNullOrBlank()) {
                                onUpon(name)
                                break
                            }
                        }
                    }
                    "scale" -> {
                        val factor = parser.getAttributeValue(null, "factor")?.toFloatOrNull()
                        if (factor != null && factor > 0f) onScale(factor)
                    }
                }
            }
            eventType = parser.next()
        }
    }

    private fun extractPackageFromComponent(component: String): String? {
        if (!component.startsWith("ComponentInfo{")) return null
        val slashIndex = component.indexOf('/')
        if (slashIndex <= "ComponentInfo{".length) return null
        return component.substring("ComponentInfo{".length, slashIndex).trim().takeIf { it.isNotEmpty() }
    }

    private fun loadPackBitmap(
        resources: Resources,
        packPackage: String,
        drawableName: String,
        sizePx: Int
    ): Bitmap? {
        val cleanName = drawableName.trim().substringBeforeLast('.')
        var resId = resources.getIdentifier(cleanName, "drawable", packPackage)
        if (resId == 0) {
            resId = resources.getIdentifier(cleanName, "mipmap", packPackage)
        }
        if (resId == 0) return null
        val drawable = runCatching {
            ResourcesCompat.getDrawable(resources, resId, null)
        }.getOrNull() ?: return null
        return drawableToBitmap(drawable, sizePx)
    }

    private fun composeWithPackMask(
        pack: LoadedIconPack,
        seedKey: String,
        original: Drawable,
        sizePx: Int
    ): Bitmap? {
        return runCatching {
            val baseBitmap = drawableToBitmap(original, sizePx) ?: return null
            val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

            if (pack.iconBacks.isNotEmpty()) {
                val backIdx = abs(seedKey.hashCode()) % pack.iconBacks.size
                val back = pack.iconBacks[backIdx]
                canvas.drawBitmap(back, null, android.graphics.Rect(0, 0, sizePx, sizePx), paint)
            }

            val iconLayer = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val layerCanvas = Canvas(iconLayer)
            val scaledSize = (sizePx * pack.scaleFactor).roundToInt().coerceIn((sizePx * 0.4f).roundToInt(), sizePx)
            val offset = (sizePx - scaledSize) / 2f
            val destRect = android.graphics.RectF(offset, offset, offset + scaledSize, offset + scaledSize)
            layerCanvas.drawBitmap(baseBitmap, null, destRect, paint)

            pack.iconMask?.let { mask ->
                val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
                }
                layerCanvas.drawBitmap(mask, null, android.graphics.Rect(0, 0, sizePx, sizePx), maskPaint)
            }

            canvas.drawBitmap(iconLayer, 0f, 0f, paint)
            iconLayer.recycle()

            pack.iconUpon?.let { upon ->
                canvas.drawBitmap(upon, null, android.graphics.Rect(0, 0, sizePx, sizePx), paint)
            }

            out
        }.getOrNull()
    }

    private fun drawableToBitmap(drawable: Drawable?, sizePx: Int): Bitmap? {
        if (drawable == null) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
                val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                val inset = (sizePx * 0.22f).roundToInt()
                drawable.background?.let { bg ->
                    bg.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
                    bg.draw(canvas)
                }
                drawable.foreground?.let { fg ->
                    fg.setBounds(-inset, -inset, sizePx + inset, sizePx + inset)
                    fg.draw(canvas)
                }
                bmp
            } else if (drawable is BitmapDrawable && drawable.bitmap != null) {
                val src = drawable.bitmap
                val scaled = Bitmap.createScaledBitmap(src, sizePx, sizePx, true)
                if (scaled === src) src.copy(Bitmap.Config.ARGB_8888, false) else scaled
            } else {
                val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(canvas)
                bmp
            }
        }.getOrNull()
    }
}
