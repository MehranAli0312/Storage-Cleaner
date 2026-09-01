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

/**
 * Owns the background work the notification system runs on.
 *
 * Two things are scheduled, and they are deliberately different shapes. The planner is a
 * chain of one-time requests that re-enqueue themselves, because a periodic request cannot
 * hold a time of day — its window drifts, and "every evening around eight" turns into
 * "somewhere in a fifteen-minute-or-worse band that moves". The heavy scan is periodic,
 * because it genuinely does not care when it runs, only that the device is charging, idle
 * and on Wi-Fi when it does.
 *
 * There are no exact alarms anywhere in this, and there must not be: Play grants those to
 * alarm clocks and calendars, and a cleaner app asking for one is a policy rejection.
 */
class NotificationScheduler(
    private val context: Context,
    private val appDataStore: AppDataStore,
    private val stateStore: NotificationStateStore,
    private val slotCalculator: NotificationSlotCalculator,
    private val poster: CleanerNotificationPoster,
) {

    /**
     * Brings the scheduled work in line with what the user has consented to.
     *
     * Called on every app start and whenever the switch moves. Consent off, or the system
     * permission revoked, cancels the work rather than leaving it running to be blocked at
     * the last moment — a device that will not be posting should not be waking up either.
     */
    suspend fun sync() {
        if (poster.canPost() != PostOutcome.POSTED) {
            cancel()
            return
        }
        CleanerNotificationChannels.ensureCreated(context)
        stateStore.ensureInstalledAt(System.currentTimeMillis())
        // KEEP, not REPLACE: an app start should not move a slot that is already waiting,
        // and opening the app several times a day would otherwise keep pushing it back.
        schedulePlanner(ExistingWorkPolicy.KEEP)
        scheduleHeavyScan()
    }

    /** The switch moving to on: start from a slot computed now rather than an old one. */
    suspend fun onEnabled() {
        CleanerNotificationChannels.ensureCreated(context)
        stateStore.ensureInstalledAt(System.currentTimeMillis())
        schedulePlanner(ExistingWorkPolicy.REPLACE)
        scheduleHeavyScan()
    }

    /** The next planner run, computed from the slot rules and enqueued as a single request. */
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

    /**
     * The weekly volume walk, held back until the device can afford it.
     *
     * All three constraints matter: charging keeps it off the battery, idle keeps it out of
     * the user's way and away from the OEM task killers that punish background CPU, and
     * unmetered keeps it from touching a data plan. A device that never meets all three
     * simply keeps the readings it has, and the staleness rule stops those being quoted.
     */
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

    /**
     * A run that the charging trigger asked for rather than the clock.
     *
     * It carries the same constraints the trigger describes and is enqueued under its own
     * name, so it can never replace the scheduled plan; the daily cap is what stops it
     * turning into a second notification.
     */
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

    /**
     * The usage-derived hour, recomputed once a week.
     *
     * Recomputing on every run would make the slot chase short-term changes in behaviour;
     * a week is long enough for the answer to mean something and short enough to follow a
     * genuine change in routine.
     */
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

    /** Kept for callers that only need to know whether the user has consented. */
    suspend fun isEnabled(): Boolean = appDataStore.isNotificationsEnabled()

    companion object {

        const val WORK_DAILY_PLAN = "daily_notification_plan"
        const val WORK_HEAVY_SCAN = "heavy_signal_scan"
        const val WORK_CONTEXT_TRIGGER = "notification_context_trigger"

        private const val HEAVY_SCAN_INTERVAL_DAYS = 7L
    }
}
