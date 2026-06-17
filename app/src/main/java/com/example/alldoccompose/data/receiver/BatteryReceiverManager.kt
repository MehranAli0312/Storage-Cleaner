package com.example.alldoccompose.data.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.example.alldoccompose.ui.screens.states.BatteryUiState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BatteryReceiverManager(
    private val context: Context
) {

    fun observeBattery(): Flow<BatteryUiState> =
        callbackFlow {

            val receiver = object : BroadcastReceiver() {

                override fun onReceive(
                    context: Context,
                    intent: Intent
                ) {

                    val level = intent.getIntExtra(
                        BatteryManager.EXTRA_LEVEL,
                        -1
                    )

                    val scale = intent.getIntExtra(
                        BatteryManager.EXTRA_SCALE,
                        100
                    )

                    val percentage =
                        (level * 100) / scale

                    val health =
                        getBatteryHealthStatus(
                            intent.getIntExtra(
                                BatteryManager.EXTRA_HEALTH,
                                -1
                            )
                        )

                    val powerStatus =
                        getBatteryPowerStatus(
                            intent.getIntExtra(
                                BatteryManager.EXTRA_PLUGGED,
                                -1
                            )
                        )

                    val temperature =
                        intent.getIntExtra(
                            BatteryManager.EXTRA_TEMPERATURE,
                            0
                        ) / 10f

                    val voltage =
                        intent.getIntExtra(
                            BatteryManager.EXTRA_VOLTAGE,
                            0
                        )

                    trySend(
                        BatteryUiState(
                            level = percentage,
                            health = health,
                            powerStatus = powerStatus,
                            temperature = temperature,
                            voltage =
                                if (voltage > 1000) {
                                    "${voltage / 1000.0} V"
                                } else {
                                    "$voltage mV"
                                }
                        )
                    )
                }
            }

            context.registerReceiver(
                receiver,
                IntentFilter(
                    Intent.ACTION_BATTERY_CHANGED
                )
            )

            awaitClose {
                context.unregisterReceiver(
                    receiver
                )
            }
        }

    private fun getBatteryHealthStatus(
        status: Int
    ): String {
        return when (status) {
            BatteryManager.BATTERY_HEALTH_COLD ->
                "Cold"

            BatteryManager.BATTERY_HEALTH_DEAD ->
                "Dead"

            BatteryManager.BATTERY_HEALTH_GOOD ->
                "Good"

            BatteryManager.BATTERY_HEALTH_OVERHEAT ->
                "Overheat"

            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE ->
                "Over Voltage"

            else -> "Unknown"
        }
    }

    private fun getBatteryPowerStatus(
        plugged: Int
    ): String {
        return when (plugged) {
            0 -> "Unplugged"

            BatteryManager.BATTERY_PLUGGED_AC ->
                "Plugged (AC)"

            BatteryManager.BATTERY_PLUGGED_USB ->
                "Plugged (USB)"

            BatteryManager.BATTERY_PLUGGED_WIRELESS ->
                "Plugged (Wireless)"

            else -> "Plugged"
        }
    }
}