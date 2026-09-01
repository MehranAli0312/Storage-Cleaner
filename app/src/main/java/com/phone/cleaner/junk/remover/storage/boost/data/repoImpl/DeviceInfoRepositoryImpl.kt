package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.os.Environment
import android.os.StatFs
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.DisplaySpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.NetworkSpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.ProcessorDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.receiver.BatteryReceiverManager
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.DeviceInfoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Reads the device through the platform, one data source per subject.
 *
 * Every read runs off the main thread: the CPU and display reads touch the file system, and
 * that does not belong on the frame loop.
 *
 * Battery is not read here at all — [BatteryReceiverManager] already owns the battery
 * broadcast for the Battery Manager feature, and this reuses it rather than registering a
 * second receiver for the same intent.
 */
class DeviceInfoRepositoryImpl(
    private val processorDataSource: ProcessorDataSource,
    private val displaySpecsDataSource: DisplaySpecsDataSource,
    private val networkSpecsDataSource: NetworkSpecsDataSource,
    private val batteryReceiverManager: BatteryReceiverManager,
) : DeviceInfoRepository {

    override fun observeProcessorLoad(): Flow<ProcessorLoad> = flow {
        // A fresh subscription starts a fresh series, so utilization is never averaged
        // across the gap since the last one.
        processorDataSource.resetLoadSampling()

        while (true) {
            emit(processorDataSource.processorLoad())
            delay(SAMPLE_INTERVAL_MS)
        }
    }.flowOn(Dispatchers.IO)

    override fun observeBatterySpecs(): Flow<BatterySpecs> =
        batteryReceiverManager.observeSpecs()

    override suspend fun getDisplaySpecs(): DisplaySpecs = withContext(Dispatchers.IO) {
        displaySpecsDataSource.getDisplaySpecs()
    }

    override suspend fun getNetworkSpecs(): NetworkSpecs = withContext(Dispatchers.IO) {
        networkSpecsDataSource.getNetworkSpecs()
    }

    /**
     * The data volume, straight from the filesystem.
     *
     * [Environment.getDataDirectory] is the partition that both app data and the emulated
     * external storage sit on, so this is the number that moves when the cleaners delete
     * something. Available blocks rather than free ones: the difference is the reserve the
     * filesystem keeps for itself, which no app is allowed to use.
     *
     * A volume the platform will not describe reports zero rather than a guess.
     */
    override suspend fun getStorageSpecs(): StorageSpecs = withContext(Dispatchers.IO) {
        runCatching {
            val stats = StatFs(Environment.getDataDirectory().path)
            StorageSpecs(
                totalBytes = stats.blockCountLong * stats.blockSizeLong,
                availableBytes = stats.availableBlocksLong * stats.blockSizeLong,
            )
        }.getOrDefault(StorageSpecs(totalBytes = 0L, availableBytes = 0L))
    }

    private companion object {

        /** One sample a second, which is the granularity utilization is derived over. */
        const val SAMPLE_INTERVAL_MS = 1_000L
    }
}
