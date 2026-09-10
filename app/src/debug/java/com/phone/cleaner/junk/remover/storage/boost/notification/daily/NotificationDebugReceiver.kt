package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.TimeUnit

class NotificationDebugReceiver : BroadcastReceiver(), KoinComponent {

    private val appDataStore: AppDataStore by inject()
    private val stateStore: NotificationStateStore by inject()
    private val heavyCollector: HeavySignalCollector by inject()
    private val planner: NotificationPlanner by inject()
    private val poster: CleanerNotificationPoster by inject()
    private val scheduler: NotificationScheduler by inject()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action?.substringAfterLast('.').orEmpty()
        val app = context.applicationContext
        val pendingResult = goAsync()

        scope.launch {
            try {
                when (action) {
                    ACTION_SCAN -> scan()
                    ACTION_SEED -> seed()
                    ACTION_PREPARE -> prepare(intent)
                    ACTION_RUN -> run()
                    ACTION_POST -> post(intent, app)
                    ACTION_STATE -> dumpState(app)
                    ACTION_CANCEL -> cancel()
                    else -> Log.w(TAG, "Unknown action: $action")
                }
            } catch (error: Exception) {
                Log.e(TAG, "$action failed", error)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun scan() {
        if (!heavyCollector.canScan()) {
            Log.w(TAG, "scan: no storage access — grant All Files Access first")
            return
        }

        Log.i(TAG, "scan: starting (this walks the whole volume, give it a minute)")
        val nowMs = System.currentTimeMillis()
        val merged = SignalSnapshot.fromJson(stateStore.read().snapshotJson)
            .mergedWith(heavyCollector.collect(nowMs))
        stateStore.recordSnapshot(merged.toJson(), heavyScanAt = nowMs)

        Log.i(TAG, "scan: done, ${merged.readings.size} readings")
        merged.readings.values.forEach { Log.i(TAG, "  $it") }
    }

    private suspend fun seed() {
        val nowMs = System.currentTimeMillis()
        val settings = NotificationSettings.resolve()

        val readings = NotificationCandidate.entries.map { candidate ->
            val threshold = settings.threshold(candidate)
            val value = when (candidate.direction) {
                ThresholdDirection.ABOVE -> threshold * PAST_THRESHOLD_FACTOR
                ThresholdDirection.BELOW -> threshold / PAST_THRESHOLD_FACTOR
            }
            when (candidate.signal.unit) {
                SignalUnit.BYTES -> SignalReading.ofBytes(candidate.signal, value.toLong(), nowMs)
                SignalUnit.COUNT -> SignalReading.ofCount(candidate.signal, value.toInt(), nowMs)
                SignalUnit.PERCENT -> SignalReading.ofPercent(candidate.signal, value.toInt(), nowMs)
            }
        }

        stateStore.recordSnapshot(SignalSnapshot.of(readings).toJson(), heavyScanAt = nowMs)

        Log.i(TAG, "seed: ${readings.size} synthetic readings written")
        readings.forEach { Log.i(TAG, "  $it") }
    }

    private suspend fun prepare(intent: Intent) {
        val firstWeekStep = intent.getIntExtra(EXTRA_FIRST_WEEK_STEP, FIRST_WEEK_DONE)
        val installedAt = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(AGED_INSTALL_DAYS)

        stateStore.prepareForTesting(installedAtMs = installedAt, firstWeekStep = firstWeekStep)
        Log.i(TAG, "prepare: install aged $AGED_INSTALL_DAYS days, firstWeekStep=$firstWeekStep")
    }

    private suspend fun run() {
        val gate = poster.canPost()
        if (gate != PostOutcome.POSTED) {
            Log.w(TAG, "run: blocked by $gate — check the Settings switch and the permission")
            return
        }

        val nowMs = System.currentTimeMillis()
        val settings = NotificationSettings.resolve()
        val planned = planner.plan(stateStore.read(), settings, nowMs)

        when (val decision = planned.decision) {
            is PlannerDecision.Suppress ->
                Log.i(TAG, "run: nothing sent — ${decision.reason.value}")

            is PlannerDecision.Post -> {
                val outcome = poster.post(decision.plan)
                Log.i(TAG, "run: $outcome — ${decision.plan.candidateId}")
                Log.i(TAG, "  title: ${decision.plan.content.title}")
                Log.i(TAG, "  route: ${decision.plan.route}")
            }
        }
    }

    private suspend fun post(intent: Intent, context: Context) {
        val settings = NotificationSettings.resolve()
        val snapshot = SignalSnapshot.fromJson(stateStore.read().snapshotJson)
        val ranked = CandidateScorer(settings).rank(snapshot)

        val requested = intent.getStringExtra(EXTRA_CANDIDATE)
        val scored = if (requested.isNullOrEmpty()) {
            ranked.firstOrNull()
        } else {
            ranked.firstOrNull { it.candidate.id == requested }
        }

        if (scored == null) {
            Log.w(
                TAG,
                "post: no reading for ${requested ?: "any candidate"} — run scan first, " +
                    "or pick one of ${ranked.map { it.candidate.id }}",
            )
            return
        }

        val plan = scored.toPlan(context, CleanerNotificationChannels.STORAGE_ALERTS)
        Log.i(TAG, "post: ${poster.post(plan)} — ${plan.candidateId} / ${plan.content.title}")
    }

    private suspend fun dumpState(context: Context) {
        val state = stateStore.read()
        val snapshot = SignalSnapshot.fromJson(state.snapshotJson)
        val settings = NotificationSettings.resolve()

        Log.i(TAG, "consent=${appDataStore.isNotificationsEnabled()} gate=${poster.canPost()}")
        Log.i(TAG, "installedAt=${state.installedAt} lastHeavyScanAt=${state.lastHeavyScanAt}")
        Log.i(TAG, "lastSentAt=${state.lastSentAt} lastCandidate=${state.lastCandidate}")
        Log.i(TAG, "lastAppOpenAt=${state.lastAppOpenAt} ignores=${state.consecutiveIgnores}")
        Log.i(TAG, "firstWeekStep=${state.firstWeekStep} winbackStage=${state.winbackStage}")
        Log.i(TAG, "cooldowns=${state.candidateLastSent}")
        Log.i(TAG, "quietNow=${NotificationSlotCalculator(context).isQuietNow(System.currentTimeMillis(), settings)}")
        Log.i(TAG, "readings=${snapshot.readings.size}")
        snapshot.readings.values.forEach { Log.i(TAG, "  $it") }
        CandidateScorer(settings).rank(snapshot).forEach {
            Log.i(TAG, "  ranked ${it.candidate.id} score=${"%.2f".format(it.score)}")
        }
    }

    private fun cancel() {
        scheduler.cancel()
        Log.i(TAG, "cancel: all scheduled notification work cancelled")
    }

    private companion object {

        const val TAG = "CleanerNotif"

        const val ACTION_SCAN = "NOTIF_SCAN"
        const val ACTION_SEED = "NOTIF_SEED"
        const val ACTION_PREPARE = "NOTIF_PREPARE"
        const val ACTION_RUN = "NOTIF_RUN"
        const val ACTION_POST = "NOTIF_POST"
        const val ACTION_STATE = "NOTIF_STATE"
        const val ACTION_CANCEL = "NOTIF_CANCEL"

        const val EXTRA_CANDIDATE = "candidate"
        const val EXTRA_FIRST_WEEK_STEP = "firstWeekStep"

        const val PAST_THRESHOLD_FACTOR = 3.0

        const val AGED_INSTALL_DAYS = 10L

        const val FIRST_WEEK_DONE = 3
    }
}
