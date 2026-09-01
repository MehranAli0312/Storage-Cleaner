package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import kotlinx.coroutines.flow.Flow

/**
 * What the app can read about the hardware it is running on.
 *
 * The split between the suspending reads and the flows is the split between what the
 * device *is* and what it is *doing*: storage, display and the current link are read once,
 * while load and battery keep changing and are watched.
 */
interface DeviceInfoRepository {

    /** One reading per second; the first carries no utilization, which needs a delta. */
    fun observeProcessorLoad(): Flow<ProcessorLoad>

    fun observeBatterySpecs(): Flow<BatterySpecs>

    suspend fun getDisplaySpecs(): DisplaySpecs

    suspend fun getNetworkSpecs(): NetworkSpecs

    /** Size and free space of the internal volume, read fresh on every call. */
    suspend fun getStorageSpecs(): StorageSpecs
}
