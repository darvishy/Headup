package com.example.system

import android.app.UiModeManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.LightingSource
import com.example.data.VehicleLightingState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Monitors real vehicle parking-light / illumination (ILL wire) state exposed by Android car head units
 * (FYT/Teyes/Joying, Microntek/MTC, Topway/TS, XYAuto/AC8227L, Choiceway, etc.) via MCU broadcasts
 * and System/Global settings, falling back to Android's standard UiModeManager / Configuration night mode
 * (which modern Android monitors toggle automatically when the car's small lights turn on).
 */
class VehicleLightingMonitor(private val context: Context) {

    private val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager

    fun readCurrentState(): VehicleLightingState {
        readHeadUnitSettingState()?.let { isOn ->
            return VehicleLightingState(
                isSmallLightsOn = isOn,
                source = LightingSource.HEAD_UNIT_ILL
            )
        }
        return readSystemNightState()
    }

    fun observeLighting(): Flow<VehicleLightingState> = callbackFlow {
        var explicitIllState: Boolean? = readHeadUnitSettingState()

        val emitCurrent: () -> Unit = {
            val state = if (explicitIllState != null) {
                VehicleLightingState(
                    isSmallLightsOn = explicitIllState == true,
                    source = LightingSource.HEAD_UNIT_ILL
                )
            } else {
                readSystemNightState()
            }
            trySend(state)
        }

        // Emit immediately on collection
        emitCurrent()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val action = intent?.action ?: return
                when (action) {
                    Intent.ACTION_CONFIGURATION_CHANGED -> {
                        // Head unit toggled UI_MODE_NIGHT via ILL wire
                        emitCurrent()
                    }
                    UiModeManager.ACTION_ENTER_CAR_MODE,
                    UiModeManager.ACTION_EXIT_CAR_MODE -> {
                        emitCurrent()
                    }
                    else -> {
                        val parsed = extractLightStateFromIntent(intent)
                        if (parsed != null) {
                            explicitIllState = parsed
                            emitCurrent()
                        } else if (action.contains("night", ignoreCase = true)) {
                            emitCurrent()
                        }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            ILL_BROADCAST_ACTIONS.forEach { addAction(it) }
        }

        runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }

        val handler = Handler(Looper.getMainLooper())
        val settingsObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                val updated = readHeadUnitSettingState()
                if (updated != null) {
                    explicitIllState = updated
                    emitCurrent()
                }
            }
        }

        val resolver = context.contentResolver
        ILL_SETTING_KEYS.forEach { key ->
            runCatching {
                resolver.registerContentObserver(
                    Settings.System.getUriFor(key),
                    false,
                    settingsObserver
                )
            }
            runCatching {
                resolver.registerContentObserver(
                    Settings.Global.getUriFor(key),
                    false,
                    settingsObserver
                )
            }
        }

        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
            runCatching { resolver.unregisterContentObserver(settingsObserver) }
        }
    }.distinctUntilChanged()

    private fun readSystemNightState(): VehicleLightingState {
        val configNight = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val managerNight = runCatching {
            uiModeManager?.nightMode == UiModeManager.MODE_NIGHT_YES
        }.getOrDefault(false)
        val isNight = configNight || managerNight
        return VehicleLightingState(
            isSmallLightsOn = isNight,
            source = if (isNight) LightingSource.SYSTEM_NIGHT else LightingSource.SYSTEM_DAY
        )
    }

    private fun readHeadUnitSettingState(): Boolean? {
        val resolver = context.contentResolver
        for (key in ILL_SETTING_KEYS) {
            val sysVal = runCatching { Settings.System.getString(resolver, key) }.getOrNull()
            parseLightString(sysVal)?.let { return it }
            val globalVal = runCatching { Settings.Global.getString(resolver, key) }.getOrNull()
            parseLightString(globalVal)?.let { return it }
        }
        return null
    }

    private fun extractLightStateFromIntent(intent: Intent): Boolean? {
        val action = intent.action ?: ""
        val extras = intent.extras ?: return null

        // First check well-known head-unit extra keys
        for (key in ILL_EXTRA_KEYS) {
            if (!extras.containsKey(key)) continue
            @Suppress("DEPRECATION")
            val raw = extras.get(key)
            val parsed = parseLightValue(raw, key, action)
            if (parsed != null) return parsed
        }

        // Fallback: if broadcast has a single boolean/int extra on a dedicated ILL/lamp action
        if (action.contains("ill", ignoreCase = true) ||
            action.contains("lamp", ignoreCase = true) ||
            action.contains("light", ignoreCase = true)
        ) {
            for (key in extras.keySet()) {
                @Suppress("DEPRECATION")
                val raw = extras.get(key)
                val parsed = parseLightValue(raw, key, action)
                if (parsed != null) return parsed
            }
        }
        return null
    }

    private fun parseLightValue(raw: Any?, key: String, action: String): Boolean? {
        return when (raw) {
            is Boolean -> raw
            is Int -> parseLightInt(raw, key, action)
            is Long -> parseLightInt(raw.toInt(), key, action)
            is Byte -> parseLightInt(raw.toInt(), key, action)
            is Short -> parseLightInt(raw.toInt(), key, action)
            is String -> parseLightString(raw)
            else -> null
        }
    }

    private fun parseLightInt(value: Int, key: String, action: String): Boolean? {
        val isModeKey = key.contains("mode", ignoreCase = true) || action.contains("night_mode", ignoreCase = true)
        if (isModeKey) {
            return when (value) {
                UiModeManager.MODE_NIGHT_YES -> true // 2 = Night / Lights ON
                UiModeManager.MODE_NIGHT_NO -> false // 1 = Day / Lights OFF
                0 -> false
                else -> null
            }
        }
        return when (value) {
            0 -> false
            1, 2, 3 -> true
            else -> null
        }
    }

    private fun parseLightString(raw: String?): Boolean? {
        val clean = raw?.trim()?.lowercase() ?: return null
        return when (clean) {
            "1", "true", "on", "yes", "night", "enable", "enabled" -> true
            "0", "false", "off", "no", "day", "disable", "disabled" -> false
            else -> null
        }
    }

    companion object {
        private val ILL_BROADCAST_ACTIONS = listOf(
            Intent.ACTION_CONFIGURATION_CHANGED,
            UiModeManager.ACTION_ENTER_CAR_MODE,
            UiModeManager.ACTION_EXIT_CAR_MODE,
            "android.intent.action.NIGHT_MODE_CHANGED",
            "android.car.intent.action.NIGHT_MODE",
            "android.intent.action.ILL_STATE",
            "com.android.intent.action.ILL_STATE",
            "com.android.systemui.nightmode",
            // FYT / SYU / Teyes / Joying
            "com.syu.ms.ill",
            "com.syu.action.ILL",
            "com.syu.action.HEADLIGHT",
            "com.fyt.ill",
            "com.fyt.action.ILL",
            // Microntek / MTC (PX5/PX6)
            "com.microntek.lamp",
            "com.microntek.action.LAMP",
            "com.microntek.nightmode",
            "com.hct.action.LIGHT",
            // Topway (TS7/TS10/TS18)
            "com.tw.ACTION_ILL",
            "com.tw.action.ILL_STATE",
            "com.ts.main.LIGHT_CHANGE",
            "com.forfan.carassistant.LIGHT_STATE",
            // XYAuto / AC8227L / Junsun
            "com.xyauto.action.ILL_STATUS",
            "com.xyauto.action.LIGHT_STATE",
            "com.autochips.car.ILL_STATE",
            "com.qf.action.LAMP_STATE",
            // Generic / Choiceway / Other head units
            "com.car.light.state",
            "com.szchoiceway.eventcenter.EventUtils.LIGHT_STATE",
            "com.unisound.action.ILL_STATE",
            "com.ecar.ill",
            "com.launcher.action.ILL"
        )

        private val ILL_EXTRA_KEYS = listOf(
            "ill",
            "ill_state",
            "state",
            "lamp",
            "light",
            "lights",
            "light_state",
            "headlight",
            "status",
            "value",
            "night",
            "isNight",
            "night_mode",
            "mode",
            "on",
            "enable",
            "param",
            "arg1",
            "data"
        )

        private val ILL_SETTING_KEYS = listOf(
            "ill_state",
            "headlight_state",
            "car_light_state",
            "lamp_state",
            "fyt_ill_state",
            "tw_ill_state",
            "xy_ill_state",
            "mtc_lamp_state",
            "small_light_state",
            "parking_light_state"
        )
    }
}
