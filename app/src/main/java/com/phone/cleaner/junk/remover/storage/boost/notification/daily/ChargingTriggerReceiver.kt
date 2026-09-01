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

/**
 * The moment the phone goes on charge.
 *
 * A cleaner app has one obviously good time to speak that the clock cannot know about: the
 * phone is plugged in, so the user has just put it down and is not in the middle of
 * anything. This receiver only asks for a run — every rule still applies to it, the daily
 * cap included, so it can bring a message forward but never add one.
 *
 * `ACTION_POWER_CONNECTED` is one of the few implicit broadcasts a manifest receiver may
 * still register for, which is why the trigger is this event rather than a screen-off one.
 */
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
