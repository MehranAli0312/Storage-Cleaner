package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class AppDataUsage(
    val app: AppInfo,
    val bytes: Long,
)

data class DataUsageReport(
    val totalBytes: Long,
    val dailyBytes: List<Long>,
    val apps: List<AppDataUsage>,
) {
    val isEmpty: Boolean get() = totalBytes <= 0L && apps.isEmpty()
}
