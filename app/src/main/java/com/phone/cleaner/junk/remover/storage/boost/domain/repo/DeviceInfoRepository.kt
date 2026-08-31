package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CameraSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DeviceSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkThroughput
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import kotlinx.coroutines.flow.Flow

/**
 * Everything the Device Info screen reads about the hardware it is running on.
 *
 * The split between the suspending reads and the flows is the split between what the
 * device *is* and what it is *doing*: specs are fixed for as long as the screen is open,
 * while load, battery and traffic keep changing and are watched.
 */
interface DeviceInfoRepository {

    suspend fun getDeviceSpecs(): DeviceSpecs

    suspend fun getProcessorSpecs(): ProcessorSpecs

    /** One reading per second; the first carries no utilization, which needs a delta. */
    fun observeProcessorLoad(): Flow<ProcessorLoad>

    fun observeBatterySpecs(): Flow<BatterySpecs>

    suspend fun getCameraSpecs(): List<CameraSpecs>

    suspend fun getDisplaySpecs(): DisplaySpecs

    suspend fun getNetworkSpecs(): NetworkSpecs

    /** Size and free space of the internal volume, read fresh on every call. */
    suspend fun getStorageSpecs(): StorageSpecs

    /** One reading per second, derived from the platform's cumulative traffic counters. */
    fun observeNetworkThroughput(): Flow<NetworkThroughput>
}
