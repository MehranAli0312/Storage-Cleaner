package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import java.util.concurrent.TimeUnit

class NotificationScheduler(
    private val context: Context,
    private val appDataStore: AppDataStore,
    private val stateStore: NotificationStateStore,
    private val slotCalculator: NotificationSlotCalculator,
    private val poster: CleanerNotificationPoster,
) {

    suspend fun sync() {
        if (poster.canPost() != PostOutcome.POSTED) {
            cancel()
            return
        }
        CleanerNotificationChannels.ensureCreated(context)
        stateStore.ensureInstalledAt(System.currentTimeMillis())
        schedulePlanner(ExistingWorkPolicy.KEEP)
        scheduleHeavyScan()
    }

    suspend fun onEnabled() {
        CleanerNotificationChannels.ensureCreated(context)
        stateStore.ensureInstalledAt(System.currentTimeMillis())
        schedulePlanner(ExistingWorkPolicy.REPLACE)
        scheduleHeavyScan()
    }

    suspend fun schedulePlanner(policy: ExistingWorkPolicy) {
        val nowMs = System.currentTimeMillis()
        val settings = NotificationSettings.resolve()
        val state = stateStore.read()
        val slot = slotCalculator.nextSlot(
            nowMs = nowMs,
            settings = settings,
            personalSlotHour = personalSlotHour(state, settings, nowMs),
            installationId = stateStore.installationId(),
        )

        val request = OneTimeWorkRequestBuilder<NotificationPlannerWorker>()
            .setInitialDelay(
                (slot.triggerAtMs - nowMs).coerceAtLeast(0L),
                TimeUnit.MILLISECONDS,
            )
            .setInputData(
                Data.Builder()
                    .putInt(NotificationPlannerWorker.INPUT_SLOT_HOUR, slot.hour)
                    .putBoolean(NotificationPlannerWorker.INPUT_RESCHEDULE, true)
                    .build(),
            )
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_DAILY_PLAN, policy, request)

        NotificationAnalytics.scheduled(slot.hour)
    }

    private fun scheduleHeavyScan() {
        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiresDeviceIdle(true)
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()

        val request = PeriodicWorkRequestBuilder<HeavySignalScanWorker>(
            HEAVY_SCAN_INTERVAL_DAYS,
            TimeUnit.DAYS,
        ).setConstraints(constraints).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_HEAVY_SCAN,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun scheduleContextTriggeredRun() {
        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()

        val request = OneTimeWorkRequestBuilder<NotificationPlannerWorker>()
            .setConstraints(constraints)
            .setInputData(
                Data.Builder()
                    .putBoolean(NotificationPlannerWorker.INPUT_RESCHEDULE, false)
                    .putBoolean(NotificationPlannerWorker.INPUT_CONTEXT_TRIGGER, true)
                    .build(),
            )
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_CONTEXT_TRIGGER, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel() {
        WorkManager.getInstance(context).apply {
            cancelUniqueWork(WORK_DAILY_PLAN)
            cancelUniqueWork(WORK_HEAVY_SCAN)
            cancelUniqueWork(WORK_CONTEXT_TRIGGER)
        }
    }

    private suspend fun personalSlotHour(
        state: NotificationState,
        settings: NotificationSettings,
        nowMs: Long,
    ): Int {
        val age = nowMs - state.personalSlotComputedAt
        val refreshAfter = TimeUnit.DAYS.toMillis(settings.personalSlotRefreshDays.toLong())
        if (state.personalSlotComputedAt > 0L && age < refreshAfter) {
            return state.personalSlotHour
        }

        val computed = slotCalculator.computePersonalSlotHour(nowMs)
            ?: return NotificationStateStore.NO_PERSONAL_SLOT
        stateStore.recordPersonalSlot(computed, nowMs)
        return computed
    }

    suspend fun isEnabled(): Boolean = appDataStore.isNotificationsEnabled()

    companion object {

        const val WORK_DAILY_PLAN = "daily_notification_plan"
        const val WORK_HEAVY_SCAN = "heavy_signal_scan"
        const val WORK_CONTEXT_TRIGGER = "notification_context_trigger"

        private const val HEAVY_SCAN_INTERVAL_DAYS = 7L
    }
}
