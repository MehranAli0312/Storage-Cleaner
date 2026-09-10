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

class DeviceInfoRepositoryImpl(
    private val processorDataSource: ProcessorDataSource,
    private val displaySpecsDataSource: DisplaySpecsDataSource,
    private val networkSpecsDataSource: NetworkSpecsDataSource,
    private val batteryReceiverManager: BatteryReceiverManager,
) : DeviceInfoRepository {

    override fun observeProcessorLoad(): Flow<ProcessorLoad> = flow {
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

        const val SAMPLE_INTERVAL_MS = 1_000L
    }
}
