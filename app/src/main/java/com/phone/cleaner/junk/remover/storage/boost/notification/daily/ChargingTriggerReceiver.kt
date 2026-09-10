package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ChargingTriggerReceiver : BroadcastReceiver(), KoinComponent {

    private val scheduler: NotificationScheduler by inject()
    private val appDataStore: AppDataStore by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_POWER_CONNECTED) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                if (appDataStore.isNotificationsEnabled()) {
                    scheduler.scheduleContextTriggeredRun()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
