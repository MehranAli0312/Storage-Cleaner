package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import androidx.annotation.RequiresApi
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryEstimate
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUsageStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * The live battery reading the Battery Usage header shows: level, charging state and the
 * platform's own time estimate.
 *
 * Kept separate from Battery Manager's receiver because Battery Usage is a standalone
 * feature and needs the estimate, which the manager's state does not carry.
 */
class BatteryUsageStatusSource(
    private val context: Context,
) {

    fun observeStatus(): Flow<BatteryUsageStatus> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(parse(intent))
            }
        }

        val sticky = context.registerReceiver(
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )
        if (sticky != null) {
            trySend(parse(sticky))
        }

        awaitClose { context.unregisterReceiver(receiver) }
    }

    private fun parse(intent: Intent): BatteryUsageStatus {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percentage = if (level >= 0) (level * 100) / scale else 0

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        return BatteryUsageStatus(
            level = percentage,
            isCharging = isCharging,
            estimate = batteryEstimate(isCharging),
            temperatureCelsius = temperatureCelsius(intent),
        )
    }

    /**
     * The intent reports tenths of a degree Celsius, and 0 is the value the extra also
     * carries on devices that do not sense the battery at all, so only a positive
     * reading is treated as real.
     */
    private fun temperatureCelsius(intent: Intent): Float? {
        val tenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, UNKNOWN_TEMPERATURE)
        return if (tenths > 0) tenths / 10f else null
    }

    /**
     * Both directions come from the platform's own model, so the two are never mixed and
     * neither is derived locally.
     */
    private fun batteryEstimate(isCharging: Boolean): BatteryEstimate {
        if (!isCharging) return dischargeEstimate()

        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            ?: return BatteryEstimate.Unavailable

        return chargeEstimate(batteryManager)
    }

    /** Android's own time-to-full, available from API 28 and only while charging. */
    private fun chargeEstimate(batteryManager: BatteryManager): BatteryEstimate {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return BatteryEstimate.Unavailable
        }

        val remainingMs = runCatching {
            batteryManager.computeChargeTimeRemaining()
        }.getOrDefault(UNKNOWN_CHARGE_TIME)

        // The platform reports -1 when it has no estimate, but 0 is a real answer: the
        // battery is within the reporting granularity of full. Keeping it lets the label
        // say "less than a minute" instead of falling back to the plain charging state.
        return if (remainingMs >= 0L) {
            BatteryEstimate.UntilFull(remainingMs)
        } else {
            BatteryEstimate.Unavailable
        }
    }

    /**
     * Android's own time-to-empty, available from API 31. The platform returns null whenever
     * it has no prediction, so there is nothing to fall back to and nothing is invented.
     */
    private fun dischargeEstimate(): BatteryEstimate {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return BatteryEstimate.Unavailable
        }

        val remainingMs = dischargePredictionMs() ?: return BatteryEstimate.Unavailable
        return BatteryEstimate.UntilEmpty(remainingMs)
    }

    /** Kept apart so [java.time.Duration] is only referenced where the API level allows it. */
    @RequiresApi(Build.VERSION_CODES.S)
    private fun dischargePredictionMs(): Long? {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            ?: return null

        return runCatching {
            powerManager.batteryDischargePrediction?.toMillis()
        }.getOrNull()
    }

    private companion object {
        const val UNKNOWN_CHARGE_TIME = -1L
        const val UNKNOWN_TEMPERATURE = 0
    }
}
