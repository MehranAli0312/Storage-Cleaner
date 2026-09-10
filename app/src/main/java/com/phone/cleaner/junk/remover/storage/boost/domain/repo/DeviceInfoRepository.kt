package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import kotlinx.coroutines.flow.Flow

interface DeviceInfoRepository {

    fun observeProcessorLoad(): Flow<ProcessorLoad>

    fun observeBatterySpecs(): Flow<BatterySpecs>

    suspend fun getDisplaySpecs(): DisplaySpecs

    suspend fun getNetworkSpecs(): NetworkSpecs

    suspend fun getStorageSpecs(): StorageSpecs
}
