package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.os.Environment
import android.os.StatFs
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.CameraSpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.DeviceSpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.DisplaySpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.NetworkSpecsDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo.ProcessorDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.receiver.BatteryReceiverManager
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Reads the device through the platform, one data source per subject.
 *
 * Every read runs off the main thread: `Build` is cheap, but the CPU and display reads
 * touch the file system and the camera read asks the camera service to describe every
 * lens, and none of that belongs on the frame loop.
 *
 * Battery is not read here at all — [BatteryReceiverManager] already owns the battery
 * broadcast for the Battery Manager feature, and this reuses it rather than registering a
 * second receiver for the same intent.
 */
class DeviceInfoRepositoryImpl(
    private val deviceSpecsDataSource: DeviceSpecsDataSource,
    private val processorDataSource: ProcessorDataSource,
    private val cameraSpecsDataSource: CameraSpecsDataSource,
    private val displaySpecsDataSource: DisplaySpecsDataSource,
    private val networkSpecsDataSource: NetworkSpecsDataSource,
    private val batteryReceiverManager: BatteryReceiverManager,
) : DeviceInfoRepository {

    override suspend fun getDeviceSpecs(): DeviceSpecs = withContext(Dispatchers.IO) {
        deviceSpecsDataSource.getDeviceSpecs()
    }

    override suspend fun getProcessorSpecs(): ProcessorSpecs = withContext(Dispatchers.IO) {
        processorDataSource.getProcessorSpecs()
    }

    override fun observeProcessorLoad(): Flow<ProcessorLoad> = flow {
        // A fresh subscription starts a fresh series, so utilization is never averaged
        // across the gap while the screen was away.
        processorDataSource.resetLoadSampling()

        while (true) {
            emit(processorDataSource.processorLoad())
            delay(SAMPLE_INTERVAL_MS)
        }
    }.flowOn(Dispatchers.IO)

    override fun observeBatterySpecs(): Flow<BatterySpecs> =
        batteryReceiverManager.observeSpecs()

    override suspend fun getCameraSpecs(): List<CameraSpecs> = withContext(Dispatchers.IO) {
        cameraSpecsDataSource.getCameraSpecs()
    }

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

    /**
     * Turns the cumulative byte counters into a per-second rate.
     *
     * The elapsed time is measured rather than assumed: the loop is paced by [delay], and
     * a delayed resumption would otherwise be reported as a burst of traffic.
     */
    override fun observeNetworkThroughput(): Flow<NetworkThroughput> = flow {
        var previous = networkSpecsDataSource.totalTrafficBytes()
        var previousAt = System.currentTimeMillis()

        while (true) {
            delay(SAMPLE_INTERVAL_MS)

            val current = networkSpecsDataSource.totalTrafficBytes()
            val now = System.currentTimeMillis()

            val last = previous
            val throughput = if (last != null && current != null) {
                current.rateSince(last, now - previousAt)
            } else {
                null
            }

            emit(throughput ?: NetworkThroughput(0L, 0L))

            previous = current
            previousAt = now
        }
    }.flowOn(Dispatchers.IO)

    private companion object {

        /** One sample a second, which is the granularity the charts are labelled in. */
        const val SAMPLE_INTERVAL_MS = 1_000L
    }
}
