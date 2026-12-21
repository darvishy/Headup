package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import com.example.data.SystemTelemetry

class SystemMonitorHelper(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun readTelemetry(): SystemTelemetry {
        // RAM
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = ((usedMb * 100f) / totalMb).toInt().coerceIn(0, 100)

        // Storage
        val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalBytes = statFs?.totalBytes ?: 1L
        val freeBytes = statFs?.availableBytes ?: 0L
        val storageUsedPct = (((totalBytes - freeBytes) * 100f) / totalBytes).toInt().coerceIn(0, 100)
        val storageFreeGb = freeBytes / (1024f * 1024f * 1024f)

        // Battery
        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        // Network
        val (netLabel, isConnected) = readNetworkStatus()

        // Volume
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val volPct = ((curVol * 100f) / maxVol).toInt().coerceIn(0, 100)

        return SystemTelemetry(
            ramUsedPercent = ramPct,
            ramUsedMb = usedMb,
            ramTotalMb = totalMb,
            storageUsedPercent = storageUsedPct,
            storageFreeGb = storageFreeGb,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            networkLabel = netLabel,
            isConnected = isConnected,
            volumePercent = volPct,
            isMuted = curVol == 0
        )
    }

    private fun readNetworkStatus(): Pair<String, Boolean> {
        return runCatching {
            val active = connectivityManager.activeNetwork ?: return@runCatching "آفلاین" to false
            val caps = connectivityManager.getNetworkCapabilities(active) ?: return@runCatching "آفلاین" to false
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "وای‌فای" to true
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "دیتا" to true
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "شبکه" to true
                caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "بلوتوث" to true
                else -> "متصل" to true
            }
        }.getOrDefault("آفلاین" to false)
    }

    fun setMusicVolumePercent(percent: Int) {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((percent.coerceIn(0, 100) / 100f) * maxVol).toInt().coerceIn(0, maxVol)
        runCatching {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun toggleMute() {
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (curVol > 0) {
            runCatching {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_MUTE,
                    0
                )
            }
        } else {
            runCatching {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_UNMUTE,
                    0
                )
            }
        }
    }

    fun dispatchMediaKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now + 20, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    fun requestMemoryTrim() {
        System.gc()
    }

    fun openWifiSettings() {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        startSettingsSafely(action, Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() {
        startSettingsSafely(Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_SETTINGS)
    }

    fun openDisplaySettings() {
        startSettingsSafely(Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SETTINGS)
    }

    fun openSoundSettings() {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_VOLUME
        } else {
            Settings.ACTION_SOUND_SETTINGS
        }
        startSettingsSafely(action, Settings.ACTION_SOUND_SETTINGS)
    }

    fun openSystemSettings() {
        startSettingsSafely(Settings.ACTION_SETTINGS, Settings.ACTION_SETTINGS)
    }

    fun openMusicApp() {
        val intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching { context.startActivity(intent); true }.getOrDefault(false)
        if (!opened) openSoundSettings()
    }

    fun openGoogleMaps() {
        val mapsIntent = context.packageManager.getLaunchIntentForPackage("com.google.android.apps.maps")
        if (mapsIntent != null) {
            mapsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(mapsIntent); true }.getOrDefault(false)) return
        }
        val geoFallback = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!runCatching { context.startActivity(geoFallback); true }.getOrDefault(false)) {
            val webFallback = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webFallback) }
        }
    }

    fun startGoogleNavigation(query: String) {
        val encoded = Uri.encode(query.trim())
        val navIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$encoded")).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(navIntent); true }.getOrDefault(false)) return

        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(geoIntent); true }.getOrDefault(false)) return

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$encoded")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(webIntent) }
    }

    private fun startSettingsSafely(primaryAction: String, fallbackAction: String) {
        val primary = Intent(primaryAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!runCatching { context.startActivity(primary); true }.getOrDefault(false)) {
            runCatching {
                context.startActivity(Intent(fallbackAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}
