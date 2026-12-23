package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.InstalledApp

/**
 * Draws clean, colorful vector-styled Android head-unit app icon bitmaps strictly for
 * unit-test screenshot rendering (so the real AppDrawerScreen and LandscapeSideRail
 * pinned slots display realistic icons without modifying production app code).
 */
object TestIconFactory {

    private fun newCanvas(size: Int = 192): Pair<Bitmap, Canvas> {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        return bmp to Canvas(bmp)
    }

    private fun drawRoundedBg(canvas: Canvas, size: Int, topColor: Int, bottomColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, size.toFloat(), size.toFloat(),
                topColor, bottomColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
    }

    private fun makeIcon(top: Int, bottom: Int, drawSymbol: (Canvas, Float) -> Unit): Bitmap {
        val s = 192
        val (bmp, c) = newCanvas(s)
        drawRoundedBg(c, s, top, bottom)
        drawSymbol(c, s.toFloat())
        return bmp
    }

    private fun whiteFill() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private fun whiteStroke(width: Float) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    fun buildSampleHeadUnitApps(): List<InstalledApp> = listOf(
        // 1. Maps (pinned)
        InstalledApp(
            packageName = "com.google.android.apps.maps",
            activityName = ".MapsActivity",
            label = "نقشه گوگل",
            isPinned = true,
            isFavorite = true,
            launchCount = 42,
            icon = makeIcon(Color.parseColor("#EEF4FA"), Color.parseColor("#D5E3F0")) { c, s ->
                val pin = Path().apply {
                    moveTo(s * 0.50f, s * 0.80f)
                    cubicTo(s * 0.28f, s * 0.58f, s * 0.26f, s * 0.44f, s * 0.26f, s * 0.38f)
                    cubicTo(s * 0.26f, s * 0.24f, s * 0.37f, s * 0.16f, s * 0.50f, s * 0.16f)
                    cubicTo(s * 0.63f, s * 0.16f, s * 0.74f, s * 0.24f, s * 0.74f, s * 0.38f)
                    cubicTo(s * 0.74f, s * 0.44f, s * 0.72f, s * 0.58f, s * 0.50f, s * 0.80f)
                    close()
                }
                c.save()
                c.clipPath(pin)
                c.drawRect(0f, 0f, s * 0.5f, s * 0.45f, Paint().apply { color = Color.parseColor("#EA4335") })
                c.drawRect(s * 0.5f, 0f, s, s * 0.45f, Paint().apply { color = Color.parseColor("#4285F4") })
                c.drawRect(0f, s * 0.45f, s * 0.5f, s, Paint().apply { color = Color.parseColor("#FBBC04") })
                c.drawRect(s * 0.5f, s * 0.45f, s, s, Paint().apply { color = Color.parseColor("#34A853") })
                c.restore()
                c.drawCircle(s * 0.50f, s * 0.39f, s * 0.12f, whiteFill())
            }
        ),
        // 2. Music (pinned)
        InstalledApp(
            packageName = "com.shetab.music",
            activityName = ".PlayerActivity",
            label = "پخش موسیقی",
            isPinned = true,
            isFavorite = true,
            launchCount = 38,
            icon = makeIcon(Color.parseColor("#0B2A22"), Color.parseColor("#136F4A")) { c, s ->
                c.drawCircle(s * 0.5f, s * 0.5f, s * 0.31f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1DB954") })
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#091A13")
                    style = Paint.Style.STROKE
                    strokeWidth = 10f
                    strokeCap = Paint.Cap.ROUND
                }
                c.drawArc(RectF(s * 0.27f, s * 0.35f, s * 0.73f, s * 0.75f), 205f, 130f, false, p)
                p.strokeWidth = 8.5f
                c.drawArc(RectF(s * 0.30f, s * 0.46f, s * 0.70f, s * 0.80f), 208f, 124f, false, p)
                p.strokeWidth = 7f
                c.drawArc(RectF(s * 0.34f, s * 0.56f, s * 0.66f, s * 0.84f), 210f, 120f, false, p)
            }
        ),
        // 3. Messages / Phone (pinned)
        InstalledApp(
            packageName = "com.android.mms",
            activityName = ".MainActivity",
            label = "پیام‌ها",
            isPinned = true,
            isFavorite = false,
            launchCount = 21,
            icon = makeIcon(Color.parseColor("#32A8FF"), Color.parseColor("#0E6AD8")) { c, s ->
                val p = Path().apply {
                    addOval(RectF(s * 0.20f, s * 0.24f, s * 0.80f, s * 0.70f), Path.Direction.CW)
                }
                c.drawPath(p, whiteFill())
                val tail = Path().apply {
                    moveTo(s * 0.36f, s * 0.64f)
                    lineTo(s * 0.24f, s * 0.80f)
                    lineTo(s * 0.48f, s * 0.68f)
                    close()
                }
                c.drawPath(tail, whiteFill())
            }
        ),
        // 4. Neshan / Navigation
        InstalledApp(
            packageName = "org.rajman.neshan",
            activityName = ".MainActivity",
            label = "نشان",
            isFavorite = true,
            launchCount = 31,
            icon = makeIcon(Color.parseColor("#103B78"), Color.parseColor("#1B8AE6")) { c, s ->
                val arrow = Path().apply {
                    moveTo(s * 0.50f, s * 0.20f)
                    lineTo(s * 0.77f, s * 0.76f)
                    lineTo(s * 0.50f, s * 0.62f)
                    lineTo(s * 0.23f, s * 0.76f)
                    close()
                }
                c.drawPath(arrow, whiteFill())
            }
        ),
        // 5. Radio
        InstalledApp(
            packageName = "com.car.fmradio",
            activityName = ".RadioActivity",
            label = "رادیو FM",
            launchCount = 19,
            icon = makeIcon(Color.parseColor("#0C2032"), Color.parseColor("#12485B")) { c, s ->
                val stroke = whiteStroke(8f)
                c.drawRoundRect(RectF(s * 0.20f, s * 0.34f, s * 0.80f, s * 0.74f), 18f, 18f, stroke)
                c.drawLine(s * 0.32f, s * 0.34f, s * 0.66f, s * 0.19f, stroke)
                c.drawCircle(s * 0.63f, s * 0.54f, s * 0.10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1FE2FF") })
                c.drawLine(s * 0.30f, s * 0.48f, s * 0.46f, s * 0.48f, stroke)
                c.drawLine(s * 0.30f, s * 0.60f, s * 0.46f, s * 0.60f, stroke)
            }
        ),
        // 6. YouTube Music / Video
        InstalledApp(
            packageName = "com.google.android.apps.youtube.music",
            activityName = ".MusicActivity",
            label = "موزیک ویدیو",
            launchCount = 29,
            icon = makeIcon(Color.parseColor("#FF2434"), Color.parseColor("#B50016")) { c, s ->
                c.drawCircle(s * 0.5f, s * 0.5f, s * 0.32f, whiteStroke(7f))
                val tri = Path().apply {
                    moveTo(s * 0.43f, s * 0.35f)
                    lineTo(s * 0.68f, s * 0.50f)
                    lineTo(s * 0.43f, s * 0.65f)
                    close()
                }
                c.drawPath(tri, whiteFill())
            }
        ),
        // 7. Phone Dialer
        InstalledApp(
            packageName = "com.android.dialer",
            activityName = ".DialtactsActivity",
            label = "تلفن",
            isFavorite = true,
            launchCount = 24,
            icon = makeIcon(Color.parseColor("#2BE072"), Color.parseColor("#139E4D")) { c, s ->
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    style = Paint.Style.STROKE
                    strokeWidth = 22f
                    strokeCap = Paint.Cap.ROUND
                }
                c.drawArc(RectF(s * 0.28f, s * 0.14f, s * 0.90f, s * 0.76f), 115f, 110f, false, p)
            }
        ),
        // 8. Contacts
        InstalledApp(
            packageName = "com.android.contacts",
            activityName = ".ContactsActivity",
            label = "مخاطبین",
            icon = makeIcon(Color.parseColor("#2A4B7C"), Color.parseColor("#193052")) { c, s ->
                val blue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#47B6FF") }
                c.drawCircle(s * 0.5f, s * 0.36f, s * 0.15f, blue)
                c.drawArc(RectF(s * 0.24f, s * 0.55f, s * 0.76f, s * 0.98f), 180f, 180f, true, blue)
            }
        ),
        // 9. Bluetooth
        InstalledApp(
            packageName = "com.car.bluetooth",
            activityName = ".BtActivity",
            label = "بلوتوث",
            icon = makeIcon(Color.parseColor("#1A355B"), Color.parseColor("#0D1F38")) { c, s ->
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#2EB6FF")
                    style = Paint.Style.STROKE
                    strokeWidth = 10f
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                }
                val path = Path().apply {
                    moveTo(s * 0.36f, s * 0.34f)
                    lineTo(s * 0.64f, s * 0.66f)
                    lineTo(s * 0.50f, s * 0.80f)
                    lineTo(s * 0.50f, s * 0.20f)
                    lineTo(s * 0.64f, s * 0.34f)
                    lineTo(s * 0.36f, s * 0.66f)
                }
                c.drawPath(path, p)
            }
        ),
        // 10. Camera / Rear Cam
        InstalledApp(
            packageName = "com.car.rearcam",
            activityName = ".CamActivity",
            label = "دوربین عقب",
            icon = makeIcon(Color.parseColor("#3B4D60"), Color.parseColor("#1D2A37")) { c, s ->
                c.drawRoundRect(RectF(s * 0.20f, s * 0.32f, s * 0.80f, s * 0.74f), 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D6E3EF") })
                c.drawRoundRect(RectF(s * 0.38f, s * 0.23f, s * 0.62f, s * 0.36f), 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D6E3EF") })
                c.drawCircle(s * 0.50f, s * 0.53f, s * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1D4ED8") })
                c.drawCircle(s * 0.50f, s * 0.53f, s * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#88E8FF") })
            }
        ),
        // 11. Weather
        InstalledApp(
            packageName = "com.shetab.weather",
            activityName = ".WeatherActivity",
            label = "آب‌وهوا",
            icon = makeIcon(Color.parseColor("#1C5D8A"), Color.parseColor("#0F2D49")) { c, s ->
                c.drawCircle(s * 0.60f, s * 0.36f, s * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD23F") })
                val cloud = whiteFill()
                c.drawCircle(s * 0.38f, s * 0.58f, s * 0.15f, cloud)
                c.drawCircle(s * 0.54f, s * 0.52f, s * 0.18f, cloud)
                c.drawCircle(s * 0.68f, s * 0.59f, s * 0.13f, cloud)
                c.drawRect(s * 0.36f, s * 0.56f, s * 0.70f, s * 0.73f, cloud)
            }
        ),
        // 12. Browser
        InstalledApp(
            packageName = "com.android.chrome",
            activityName = ".Main",
            label = "مرورگر",
            icon = makeIcon(Color.parseColor("#1D344A"), Color.parseColor("#0F1D2C")) { c, s ->
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.31f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EA4335") })
                c.drawArc(RectF(s * 0.19f, s * 0.19f, s * 0.81f, s * 0.81f), 90f, 125f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#34A853") })
                c.drawArc(RectF(s * 0.19f, s * 0.19f, s * 0.81f, s * 0.81f), 330f, 120f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FBBC04") })
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.15f, whiteFill())
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#4285F4") })
            }
        ),
        // 13. Gallery
        InstalledApp(
            packageName = "com.android.gallery",
            activityName = ".GalleryActivity",
            label = "گالری",
            icon = makeIcon(Color.parseColor("#254A8A"), Color.parseColor("#13B7D4")) { c, s ->
                val m1 = Path().apply {
                    moveTo(s * 0.15f, s * 0.78f)
                    lineTo(s * 0.43f, s * 0.40f)
                    lineTo(s * 0.68f, s * 0.78f)
                    close()
                }
                c.drawPath(m1, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22D3EE") })
                val m2 = Path().apply {
                    moveTo(s * 0.44f, s * 0.78f)
                    lineTo(s * 0.66f, s * 0.50f)
                    lineTo(s * 0.86f, s * 0.78f)
                    close()
                }
                c.drawPath(m2, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#A855F7") })
                c.drawCircle(s * 0.70f, s * 0.30f, s * 0.09f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFD23F") })
            }
        ),
        // 14. Car Info / OBD
        InstalledApp(
            packageName = "com.car.obd",
            activityName = ".ObdActivity",
            label = "دیاگ خودرو",
            icon = makeIcon(Color.parseColor("#132D42"), Color.parseColor("#0A1A28")) { c, s ->
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1FE2FF")
                    style = Paint.Style.STROKE
                    strokeWidth = 10f
                    strokeCap = Paint.Cap.ROUND
                }
                c.drawArc(RectF(s * 0.22f, s * 0.22f, s * 0.78f, s * 0.78f), 140f, 260f, false, p)
                c.drawLine(s * 0.50f, s * 0.52f, s * 0.66f, s * 0.34f, p)
                c.drawCircle(s * 0.50f, s * 0.52f, 9f, whiteFill())
            }
        ),
        // 15. Files
        InstalledApp(
            packageName = "com.android.documentsui",
            activityName = ".FilesActivity",
            label = "فایل‌ها",
            icon = makeIcon(Color.parseColor("#F59E0B"), Color.parseColor("#B45309")) { c, s ->
                val p = whiteFill()
                c.drawRoundRect(RectF(s * 0.18f, s * 0.34f, s * 0.82f, s * 0.76f), 16f, 16f, p)
                c.drawRoundRect(RectF(s * 0.18f, s * 0.26f, s * 0.48f, s * 0.40f), 10f, 10f, p)
            }
        ),
        // 16. Calendar
        InstalledApp(
            packageName = "com.android.calendar",
            activityName = ".CalendarActivity",
            label = "تقویم شمسی",
            icon = makeIcon(Color.parseColor("#1E3A5F"), Color.parseColor("#0F2138")) { c, s ->
                c.drawRoundRect(RectF(s * 0.20f, s * 0.24f, s * 0.80f, s * 0.78f), 16f, 16f, whiteFill())
                c.drawRoundRect(RectF(s * 0.20f, s * 0.24f, s * 0.80f, s * 0.40f), 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0EA5E9") })
                c.drawRect(s * 0.20f, s * 0.32f, s * 0.80f, s * 0.40f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0EA5E9") })
                val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#0F172A")
                    textSize = 54f
                    isFakeBoldText = true
                    textAlign = Paint.Align.CENTER
                }
                c.drawText("14", s * 0.50f, s * 0.67f, numPaint)
            }
        ),
        // 17. Equalizer / DSP
        InstalledApp(
            packageName = "com.car.dsp",
            activityName = ".DspActivity",
            label = "تنظیم صدا",
            icon = makeIcon(Color.parseColor("#103040"), Color.parseColor("#0A1D29")) { c, s ->
                val cyan = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#22F2FF")
                    strokeWidth = 10f
                    strokeCap = Paint.Cap.ROUND
                }
                c.drawLine(s * 0.30f, s * 0.26f, s * 0.30f, s * 0.74f, cyan)
                c.drawLine(s * 0.50f, s * 0.26f, s * 0.50f, s * 0.74f, cyan)
                c.drawLine(s * 0.70f, s * 0.26f, s * 0.70f, s * 0.74f, cyan)
                c.drawCircle(s * 0.30f, s * 0.40f, 13f, whiteFill())
                c.drawCircle(s * 0.50f, s * 0.60f, 13f, whiteFill())
                c.drawCircle(s * 0.70f, s * 0.35f, 13f, whiteFill())
            }
        ),
        // 18. Settings
        InstalledApp(
            packageName = "com.android.settings",
            activityName = ".Settings",
            label = "تنظیمات سیستم",
            icon = makeIcon(Color.parseColor("#344454"), Color.parseColor("#1D2834")) { c, s ->
                val gear = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B8CADB") }
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.23f, gear)
                for (i in 0 until 8) {
                    c.save()
                    c.rotate(i * 45f, s * 0.50f, s * 0.50f)
                    c.drawRoundRect(RectF(s * 0.44f, s * 0.19f, s * 0.56f, s * 0.34f), 6f, 6f, gear)
                    c.restore()
                }
                c.drawCircle(s * 0.50f, s * 0.50f, s * 0.11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#24313E") })
            }
        )
    )
}
