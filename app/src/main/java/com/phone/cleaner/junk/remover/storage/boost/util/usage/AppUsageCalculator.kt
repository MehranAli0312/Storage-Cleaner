package com.phone.cleaner.junk.remover.storage.boost.util.usage

data class RankedUsage(
    val packageName: String,
    val foregroundTimeMs: Long,
    val usagePercent: Float,
)

object AppUsageCalculator {

    fun rank(foregroundTimeByPackage: Map<String, Long>): List<RankedUsage> {
        val used = foregroundTimeByPackage.filterValues { it > 0L }
        val totalMs = used.values.sum()

        return used
            .map { (packageName, foregroundTimeMs) ->
                RankedUsage(
                    packageName = packageName,
                    foregroundTimeMs = foregroundTimeMs,
                    usagePercent = percentOf(foregroundTimeMs, totalMs),
                )
            }
            .sortedWith(
                compareByDescending<RankedUsage> { it.foregroundTimeMs }
                    .thenBy { it.packageName },
            )
    }

    fun percentOf(valueMs: Long, totalMs: Long): Float =
        if (totalMs <= 0L) 0f else valueMs * 100f / totalMs
}
