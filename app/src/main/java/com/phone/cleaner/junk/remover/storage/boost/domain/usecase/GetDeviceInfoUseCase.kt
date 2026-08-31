package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkThroughput
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import kotlinx.coroutines.flow.Flow

/**
 * The Device Info screen's single entry point to the hardware.
 *
 * Each tab reads only what it shows, so opening the screen does not enumerate cameras or
 * start sampling the CPU until the tab that needs it is actually on screen.
 */
class GetDeviceInfoUseCase(
    private val repository: DeviceInfoRepository,
) {

    suspend fun deviceSpecs(): DeviceSpecs = repository.getDeviceSpecs()

    suspend fun processorSpecs(): ProcessorSpecs = repository.getProcessorSpecs()

    fun processorLoad(): Flow<ProcessorLoad> = repository.observeProcessorLoad()

    fun batterySpecs(): Flow<BatterySpecs> = repository.observeBatterySpecs()

    suspend fun cameraSpecs(): List<CameraSpecs> = repository.getCameraSpecs()

    suspend fun displaySpecs(): DisplaySpecs = repository.getDisplaySpecs()

    /**
     * Free space on the internal volume.
     *
     * Read on demand rather than observed: it only moves when something is written or
     * deleted, and the callers that care re-read it once that has happened.
     */
    suspend fun storageSpecs(): StorageSpecs = repository.getStorageSpecs()

    suspend fun networkSpecs(): NetworkSpecs = repository.getNetworkSpecs()

    fun networkThroughput(): Flow<NetworkThroughput> = repository.observeNetworkThroughput()
}
