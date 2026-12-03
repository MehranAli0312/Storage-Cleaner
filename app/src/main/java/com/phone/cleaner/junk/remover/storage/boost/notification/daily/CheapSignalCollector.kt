package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
