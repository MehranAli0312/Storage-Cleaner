package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import kotlinx.coroutines.flow.Flow

class GetDeviceInfoUseCase(
    private val repository: DeviceInfoRepository,
) {

    fun processorLoad(): Flow<ProcessorLoad> = repository.observeProcessorLoad()

    suspend fun storageSpecs(): StorageSpecs = repository.getStorageSpecs()
}
