package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * The fixed facts about the CPU.
 *
 * Frequencies come from the kernel's cpufreq interface in kHz, which many devices restrict
 * to system apps; those fields are null when the files cannot be read.
 */
data class ProcessorSpecs(
    val abis: List<String>,
    val is64Bit: Boolean,
    val architecture: String?,
    val coreCount: Int,
    val governor: String?,
    val maxFrequencyKHz: Long?,
    val minFrequencyKHz: Long?,
)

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
