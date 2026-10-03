package com.phone.cleaner.junk.remover.storage.boost.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryChargeStatus
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryHealth
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BatteryReceiverManager(
    private val context: Context,
) {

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
            temperatureCelsius = getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
                .takeIf { it > 0 }
                ?.let { it / 10f },
            technology = getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
                ?.takeIf { it.isNotBlank() },
            currentNowMicroAmps = currentNowMicroAmps(),
        )
    }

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
}
