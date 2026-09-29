package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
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
    private val context: Context,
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
            val (totalBytes, availableBytes) = readInternalStorage(context)
            StorageSpecs(
                totalBytes = totalBytes,
                availableBytes = availableBytes,
            )
        }.getOrDefault(StorageSpecs(totalBytes = 0L, availableBytes = 0L))
    }

    private fun readInternalStorage(context: Context): Pair<Long, Long> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val manager = context.getSystemService(StorageStatsManager::class.java)
                if (manager != null) {
                    val total = manager.getTotalBytes(StorageManager.UUID_DEFAULT)
                    val free = manager.getFreeBytes(StorageManager.UUID_DEFAULT)
                    if (total > 0L) {
                        val marketedTotal = toMarketedSize(total)
                        return marketedTotal to free.coerceIn(0L, marketedTotal)
                    }
                }
            }
        }
        val statFs = StatFs(Environment.getExternalStorageDirectory().path)
        val marketedTotal = toMarketedSize(statFs.totalBytes)
        return marketedTotal to statFs.availableBytes.coerceIn(0L, marketedTotal)
    }

    private fun toMarketedSize(bytes: Long): Long {
        if (bytes <= 0L) return bytes
        var binaryUnit = 1L
        var decimalUnit = 1L
        while (binaryUnit <= Long.MAX_VALUE / 1024 && bytes % (binaryUnit * 1024) == 0L) {
            binaryUnit *= 1024
            decimalUnit *= 1000
        }
        val binaryCount = bytes / binaryUnit
        if (binaryUnit >= GIB && binaryCount and (binaryCount - 1) == 0L) {
            return binaryCount * decimalUnit
        }
        var value = 1L
        var unit = 1L
        while (value * unit < bytes) {
            value = value shl 1
            if (value > 512) {
                value = 1
                unit *= 1000
            }
        }
        return value * unit
    }

    private companion object {

        const val GIB = 1024L * 1024L * 1024L
        const val SAMPLE_INTERVAL_MS = 1_000L
    }
}

