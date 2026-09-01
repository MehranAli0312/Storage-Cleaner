package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * The weekly walk of the storage volume, and nothing else.
 *
 * It posts nothing and decides nothing — it only refreshes the readings the planner is
 * allowed to quote. Keeping the scan apart from the decision is what lets the expensive
 * half wait for a charger while the cheap half still runs every evening.
 *
 * A run that cannot read storage leaves the cached readings exactly as they were rather
 * than overwriting them with zeros. The staleness rule then decides whether they are still
 * quotable, which is the right place for that judgement: a week-old junk total is a number
 * the screen will disagree with.
 */
class HeavySignalScanWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters), KoinComponent {

    private val collector: HeavySignalCollector by inject()
    private val stateStore: NotificationStateStore by inject()

    override suspend fun doWork(): Result {
        if (!collector.canScan()) return Result.success()

        return runCatching {
            val nowMs = System.currentTimeMillis()
            val cached = SignalSnapshot.fromJson(stateStore.read().snapshotJson)
            val merged = cached.mergedWith(collector.collect(nowMs))
            stateStore.recordSnapshot(merged.toJson(), heavyScanAt = nowMs)
            Result.success()
        }.getOrElse {
            // The device met the constraints and the scan still failed — a volume that went
            // away mid-walk, most likely. Retry once the constraints are met again rather
            // than waiting out the full week.
            Result.retry()
        }
    }
}
