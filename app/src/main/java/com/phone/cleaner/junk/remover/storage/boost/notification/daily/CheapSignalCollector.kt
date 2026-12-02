package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.app.ActivityManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import android.os.storage.StorageManager
import com.phone.cleaner.junk.remover.storage.boost.data.local.notification.NotificationCountStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDataUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.UsageAccessHelper
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class CheapSignalCollector(
    private val getDeviceInfoUseCase: GetDeviceInfoUseCase,
) {

    suspend fun collect(nowMs: Long): SignalSnapshot = withContext(Dispatchers.IO) {
        SignalSnapshot.of(
            listOfNotNull(
                read { freeStoragePercent(nowMs) },
            ),
        )
    }

    private suspend fun freeStoragePercent(nowMs: Long): SignalReading? {
        val specs = getDeviceInfoUseCase.storageSpecs()
        val percent = specs.freePercent ?: return null
        return SignalReading(
            type = SignalType.FREE_STORAGE_PERCENT,
            value = percent.toDouble(),
            bytes = specs.availableBytes,
            count = percent,
            computedAt = nowMs,
        )
    }

    private inline fun read(block: () -> SignalReading?): SignalReading? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}
