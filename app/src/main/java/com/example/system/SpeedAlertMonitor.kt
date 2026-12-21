package com.example.system

import com.example.data.GpsStatus
import com.example.data.GpsTelemetry

data class SpeedAlertRule(
    val thresholdKmh: Int,
    val resetBelowKmh: Float,
    val message: String
)

/**
 * Monitors live GPS speed readings and emits Persian voice alerts when crossing
 * upward past 110, 140, and 160 km/h with hysteresis to prevent repeat nagging.
 */
class SpeedAlertMonitor {

    private val triggeredThresholds = mutableSetOf<Int>()
    private var lastAlertElapsedMs: Long = 0L

    fun onTelemetry(
        telemetry: GpsTelemetry,
        enabled: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): SpeedAlertRule? {
        if (!enabled) {
            triggeredThresholds.clear()
            return null
        }
        if (telemetry.status != GpsStatus.ACTIVE) return null

        val speed = telemetry.speedKmh
        if (speed.isNaN() || speed.isInfinite() || speed < 0f) return null

        // Re-arm any threshold once speed drops comfortably below its hysteresis margin
        for (rule in RULES) {
            if (speed < rule.resetBelowKmh) {
                triggeredThresholds.remove(rule.thresholdKmh)
            }
        }

        // Find the highest newly crossed threshold
        val newlyCrossed = RULES.filter { rule ->
            speed >= rule.thresholdKmh && rule.thresholdKmh !in triggeredThresholds
        }
        if (newlyCrossed.isEmpty()) return null

        // Mark all crossed thresholds (including lower ones) so only the highest relevant alert plays
        val highest = newlyCrossed.maxBy { it.thresholdKmh }
        for (rule in RULES) {
            if (speed >= rule.thresholdKmh) {
                triggeredThresholds.add(rule.thresholdKmh)
            }
        }

        if (nowMs - lastAlertElapsedMs < GLOBAL_COOLDOWN_MS) return null
        lastAlertElapsedMs = nowMs
        return highest
    }

    fun reset() {
        triggeredThresholds.clear()
        lastAlertElapsedMs = 0L
    }

    companion object {
        private const val GLOBAL_COOLDOWN_MS = 3500L

        val RULES: List<SpeedAlertRule> = listOf(
            SpeedAlertRule(
                thresholdKmh = 110,
                resetBelowKmh = 102f,
                message = "بپا جریمه نشی"
            ),
            SpeedAlertRule(
                thresholdKmh = 140,
                resetBelowKmh = 132f,
                message = "الله یارت"
            ),
            SpeedAlertRule(
                thresholdKmh = 160,
                resetBelowKmh = 152f,
                message = "حیف جوونیته"
            )
        )

        fun ruleFor(thresholdKmh: Int): SpeedAlertRule? =
            RULES.firstOrNull { it.thresholdKmh == thresholdKmh }
    }
}
