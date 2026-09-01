package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import kotlinx.coroutines.flow.Flow

/**
 * What the app can read about the hardware it is running on.
 *
 * Only Fix My Phone's diagnosis reads any of this now, and it reads each figure once, so
 * everything here is a single measurement rather than a screen's worth of live readings.
 */
class GetDeviceInfoUseCase(
    private val repository: DeviceInfoRepository,
) {

    fun processorLoad(): Flow<ProcessorLoad> = repository.observeProcessorLoad()

    fun batterySpecs(): Flow<BatterySpecs> = repository.observeBatterySpecs()

    suspend fun displaySpecs(): DisplaySpecs = repository.getDisplaySpecs()

    /**
     * Free space on the internal volume.
     *
     * Read on demand rather than observed: it only moves when something is written or
     * deleted, and the callers that care re-read it once that has happened.
     */
    suspend fun storageSpecs(): StorageSpecs = repository.getStorageSpecs()

    suspend fun networkSpecs(): NetworkSpecs = repository.getNetworkSpecs()
}
