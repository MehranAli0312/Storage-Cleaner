package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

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
            Result.retry()
        }
    }
}
