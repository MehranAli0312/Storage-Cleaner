package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import kotlinx.coroutines.flow.Flow

class GetDeviceInfoUseCase(
    private val repository: DeviceInfoRepository,
) {

    fun processorLoad(): Flow<ProcessorLoad> = repository.observeProcessorLoad()

    fun batterySpecs(): Flow<BatterySpecs> = repository.observeBatterySpecs()

    suspend fun displaySpecs(): DisplaySpecs = repository.getDisplaySpecs()

    suspend fun storageSpecs(): StorageSpecs = repository.getStorageSpecs()

    suspend fun networkSpecs(): NetworkSpecs = repository.getNetworkSpecs()
}
