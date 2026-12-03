package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import kotlinx.coroutines.flow.Flow

interface DeviceInfoRepository {

    fun observeProcessorLoad(): Flow<ProcessorLoad>

    suspend fun getStorageSpecs(): StorageSpecs
}
