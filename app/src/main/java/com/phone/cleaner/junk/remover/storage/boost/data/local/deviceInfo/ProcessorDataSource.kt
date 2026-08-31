package com.phone.cleaner.junk.remover.storage.boost.data.local.deviceInfo

import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorSpecs
import java.io.File

/**
 * CPU facts and live load, read from the kernel's own interfaces.
 *
 * Both `cpufreq` and `/proc/stat` are readable on some devices and blocked by SELinux on
 * others, with no way to ask in advance. Every read is therefore attempted and allowed to
 * fail: a blocked file yields null, which the screen renders as unavailable rather than as
 * a zero that would look like a real measurement.
 *
 * Utilization is a delta between two `/proc/stat` samples, so [processorLoad] must be
 * called repeatedly — the first call has no previous sample and reports no utilization.
 */
class ProcessorDataSource {

    private var previousCpuTimes: CpuTimes? = null

    fun getProcessorSpecs(): ProcessorSpecs = ProcessorSpecs(
        abis = Build.SUPPORTED_ABIS?.toList().orEmpty(),
        is64Bit = Build.SUPPORTED_64_BIT_ABIS?.isNotEmpty() == true,
        architecture = runCatching { System.getProperty("os.arch") }.getOrNull()
            ?.takeIf { it.isNotBlank() },
        coreCount = Runtime.getRuntime().availableProcessors(),
        governor = readCpuFile("scaling_governor"),
        maxFrequencyKHz = readCpuFrequency("cpuinfo_max_freq"),
        minFrequencyKHz = readCpuFrequency("cpuinfo_min_freq"),
    )

    /** One reading. Utilization needs a previous sample, so the first call omits it. */
    fun processorLoad(): ProcessorLoad = ProcessorLoad(
        utilizationPercent = utilizationPercent(),
        currentFrequencyKHz = readCpuFrequency("scaling_cur_freq"),
    )

    /** Drops the previous sample so a re-entered screen does not average over the gap. */
    fun resetLoadSampling() {
        previousCpuTimes = null
    }

    /**
     * Share of CPU time that was not idle between this sample and the last.
     *
     * A single `/proc/stat` line is cumulative since boot, so one reading on its own says
     * nothing about the present — only the difference between two does.
     */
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

    /**
     * The aggregate `cpu` line of `/proc/stat`, in jiffies.
     *
     * Fields after the first are user, nice, system, idle, iowait, irq, softirq, steal;
     * idle and iowait are both time the CPU was not doing work.
     */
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

        /** cpu0 stands in for the package: every core shares the governor and the range. */
        const val CPU_FREQ_DIR = "/sys/devices/system/cpu/cpu0/cpufreq"

        val WHITESPACE = Regex("\\s+")

        const val MINIMUM_CPU_FIELDS = 5
        const val IDLE_INDEX = 3
        const val IO_WAIT_INDEX = 4
    }
}
