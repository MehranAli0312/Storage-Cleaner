package com.phone.cleaner.junk.remover.storage.boost.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryChargeStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryHealth
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BatteryReceiverManager(
    private val context: Context,
) {

    fun observeBattery(): Flow<BatteryUiState> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(parseBatteryIntent(intent))
            }
        }

        val sticky = context.registerReceiver(
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        )
        if (sticky != null) {
            trySend(parseBatteryIntent(sticky))
        }

        awaitClose {
            context.unregisterReceiver(receiver)
        }
    }

    /**
     * The same broadcast, read for the fuller set of values the Device Info screen shows.
     *
     * Kept alongside [observeBattery] so battery intent parsing stays in one place; the
     * two differ only in which of the extras they carry forward. Current draw is not in
     * the broadcast at all — it is a fuel-gauge property, and many devices decline it.
     */
    fun observeSpecs(): Flow<BatterySpecs> =
        callbackFlow {

            val receiver = object : BroadcastReceiver() {

                override fun onReceive(context: Context, intent: Intent) {
                    trySend(intent.toBatterySpecs())
                }
            }

            context.registerReceiver(
                receiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            )

            awaitClose { context.unregisterReceiver(receiver) }
        }

    private fun Intent.toBatterySpecs(): BatterySpecs {
        val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = getIntExtra(BatteryManager.EXTRA_SCALE, 100)

        return BatterySpecs(
            levelPercent = if (level >= 0 && scale > 0) (level * 100) / scale else 0,
            voltageMv = getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0).takeIf { it > 0 },
            status = chargeStatus(getIntExtra(BatteryManager.EXTRA_STATUS, -1)),
            health = batteryHealth(getIntExtra(BatteryManager.EXTRA_HEALTH, -1)),
            // Reported in tenths of a degree; -1 is the platform's "no reading".
            temperatureCelsius = getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
                .takeIf { it > 0 }
                ?.let { it / 10f },
            technology = getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
                ?.takeIf { it.isNotBlank() },
            currentNowMicroAmps = currentNowMicroAmps(),
        )
    }

    /**
     * Instantaneous current from the fuel gauge, in microamperes.
     *
     * Devices without the gauge return [Int.MIN_VALUE], which is not a measurement — zero
     * is, so the two cannot be collapsed.
     */
    private fun currentNowMicroAmps(): Int? {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE)
            as? BatteryManager ?: return null

        return runCatching {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        }.getOrNull()?.takeIf { it != Int.MIN_VALUE }
    }

    private fun chargeStatus(status: Int): BatteryChargeStatus = when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING -> BatteryChargeStatus.CHARGING
        BatteryManager.BATTERY_STATUS_DISCHARGING -> BatteryChargeStatus.DISCHARGING
        BatteryManager.BATTERY_STATUS_FULL -> BatteryChargeStatus.FULL
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> BatteryChargeStatus.NOT_CHARGING
        else -> BatteryChargeStatus.UNKNOWN
    }

    private fun batteryHealth(health: Int): BatteryHealth = when (health) {
        BatteryManager.BATTERY_HEALTH_GOOD -> BatteryHealth.GOOD
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> BatteryHealth.OVERHEAT
        BatteryManager.BATTERY_HEALTH_DEAD -> BatteryHealth.DEAD
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> BatteryHealth.OVER_VOLTAGE
        BatteryManager.BATTERY_HEALTH_COLD -> BatteryHealth.COLD
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> BatteryHealth.FAILURE
        else -> BatteryHealth.UNKNOWN
    }

    private fun parseBatteryIntent(intent: Intent): BatteryUiState {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percentage = if (level >= 0) (level * 100) / scale else 0

        val health = healthLabel(
            intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN),
        )
        val powerStatus = powerStatusLabel(
            intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
        )
        val chargeStatus = chargeStatusLabel(
            intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN),
        )
        val technology = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.battery_unknown)

        val temperature = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val currentMa = readCurrentMa()

        return BatteryUiState(
            level = percentage,
            health = health,
            powerStatus = powerStatus,
            chargeStatus = chargeStatus,
            technology = technology,
            temperature = temperature,
            voltageMv = voltage,
            currentMa = currentMa,
        )
    }

    private fun readCurrentMa(): Int {
        return runCatching {
            val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val microAmps = manager.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            if (microAmps == Long.MIN_VALUE) 0 else (microAmps / 1000L).toInt()
        }.getOrDefault(0)
    }

    private fun healthLabel(status: Int): String = when (status) {
        BatteryManager.BATTERY_HEALTH_COLD -> context.getString(R.string.battery_health_cold)
        BatteryManager.BATTERY_HEALTH_DEAD -> context.getString(R.string.battery_health_dead)
        BatteryManager.BATTERY_HEALTH_GOOD -> context.getString(R.string.battery_health_good)
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> context.getString(R.string.battery_health_overheat)
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ->
            context.getString(R.string.battery_health_over_voltage)
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE ->
            context.getString(R.string.battery_health_failure)
        else -> context.getString(R.string.battery_unknown)
    }

    private fun powerStatusLabel(plugged: Int): String = when (plugged) {
        0 -> context.getString(R.string.battery_power_unplugged)
        BatteryManager.BATTERY_PLUGGED_AC -> context.getString(R.string.battery_power_ac)
        BatteryManager.BATTERY_PLUGGED_USB -> context.getString(R.string.battery_power_usb)
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> context.getString(R.string.battery_power_wireless)
        else -> context.getString(R.string.battery_power_plugged)
    }

    private fun chargeStatusLabel(status: Int): String = when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING ->
            context.getString(R.string.battery_status_charging)
        BatteryManager.BATTERY_STATUS_DISCHARGING ->
            context.getString(R.string.battery_status_discharging)
        BatteryManager.BATTERY_STATUS_FULL ->
            context.getString(R.string.battery_status_full)
        BatteryManager.BATTERY_STATUS_NOT_CHARGING ->
            context.getString(R.string.battery_status_not_charging)
        else -> context.getString(R.string.battery_unknown)
    }
}
