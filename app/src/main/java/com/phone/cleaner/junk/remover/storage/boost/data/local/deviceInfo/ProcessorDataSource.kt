package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import java.io.File

class ProcessorDataSource {

    private var previousCpuTimes: CpuTimes? = null

    fun processorLoad(): ProcessorLoad = ProcessorLoad(
        utilizationPercent = utilizationPercent(),
        currentFrequencyKHz = readCpuFrequency("scaling_cur_freq"),
    )

    fun resetLoadSampling() {
        previousCpuTimes = null
    }

    private fun utilizationPercent(): Int? {
        val current = readCpuTimes() ?: return null
        val previous = previousCpuTimes
        previousCpuTimes = current

        if (previous == null) return null

        val totalDelta = current.total - previous.total
        val idleDelta = current.idle - previous.idle
        if (totalDelta <= 0L) return null

        val busy = (totalDelta - idleDelta).coerceAtLeast(0L)
        return ((busy * 100.0) / totalDelta).toInt().coerceIn(0, 100)
    }

    private fun readCpuTimes(): CpuTimes? = runCatching {
        val line = File(PROC_STAT).useLines { lines ->
            lines.firstOrNull { it.startsWith("cpu ") }
        } ?: return@runCatching null

        val values = line.split(WHITESPACE)
            .drop(1)
            .mapNotNull(String::toLongOrNull)

        if (values.size < MINIMUM_CPU_FIELDS) return@runCatching null

        CpuTimes(
            total = values.sum(),
            idle = values[IDLE_INDEX] + values[IO_WAIT_INDEX],
        )
    }.getOrNull()

    private fun readCpuFrequency(fileName: String): Long? =
        readCpuFile(fileName)?.toLongOrNull()?.takeIf { it > 0L }

    private fun readCpuFile(fileName: String): String? = runCatching {
        File(CPU_FREQ_DIR, fileName)
            .takeIf { it.canRead() }
            ?.readText()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }.getOrNull()

    private data class CpuTimes(val total: Long, val idle: Long)

    private companion object {

        const val PROC_STAT = "/proc/stat"

        const val CPU_FREQ_DIR = "/sys/devices/system/cpu/cpu0/cpufreq"

        val WHITESPACE = Regex("\\s+")

        const val MINIMUM_CPU_FIELDS = 5
        const val IDLE_INDEX = 3
        const val IO_WAIT_INDEX = 4
    }
}
