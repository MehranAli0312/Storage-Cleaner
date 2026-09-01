package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * A single reading of what the CPU is doing right now.
 *
 * Both fields are optional for the same reason: `/proc/stat` and the cpufreq files are
 * readable on some devices and blocked on others, and a blocked read is reported as such.
 */
data class ProcessorLoad(
    val utilizationPercent: Int?,
    val currentFrequencyKHz: Long?,
)
