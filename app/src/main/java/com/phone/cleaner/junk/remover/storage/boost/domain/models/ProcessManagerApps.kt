package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class ProcessManagerApps(
    val installedApps: List<AppInfo> = emptyList(),
    val systemApps: List<AppInfo> = emptyList(),
    val vitalApps: List<AppInfo> = emptyList(),
) {
    val isEmpty: Boolean
        get() = installedApps.isEmpty() && systemApps.isEmpty() && vitalApps.isEmpty()
}
