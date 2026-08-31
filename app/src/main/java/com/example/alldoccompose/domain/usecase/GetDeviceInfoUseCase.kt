package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.models.BatterySpecs
import com.example.alldoccompose.domain.models.CameraSpecs
import com.example.alldoccompose.domain.models.DeviceSpecs
import com.example.alldoccompose.domain.models.DisplaySpecs
import com.example.alldoccompose.domain.models.NetworkSpecs
import com.example.alldoccompose.domain.models.NetworkThroughput
import com.example.alldoccompose.domain.models.ProcessorLoad
import com.example.alldoccompose.domain.models.ProcessorSpecs
import com.example.alldoccompose.domain.models.StorageSpecs
import com.example.alldoccompose.domain.repo.DeviceInfoRepository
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
