package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

/**
 * Shared state for one stop run.
 *
 * The accessibility service runs outside the composition and outside Koin, so the selection and
 * progress it has to read live here rather than in a ViewModel.
 */
object ProcessManagerSession {

    @Volatile
    var selectedApps: List<AppInfo> = emptyList()
        private set

    @Volatile
    var automaticMode: Boolean = false
        private set

    @Volatile
    var stoppedCount: Int = 0

    @Volatile
    var isFlowActive: Boolean = false

    @Volatile
    var currentTargetPackage: String = ""

    @Volatile
    var wasStoppedBeforeOpen: Boolean = false

    @Volatile
    private var stoppedPackages: Set<String> = emptySet()

    fun start(apps: List<AppInfo>, automaticMode: Boolean) {
        selectedApps = apps
        this.automaticMode = automaticMode
        stoppedCount = 0
        isFlowActive = true
        currentTargetPackage = apps.firstOrNull()?.packageName.orEmpty()
        wasStoppedBeforeOpen = false
        stoppedPackages = emptySet()
    }

    @Synchronized
    fun markStopped(packageName: String) {
        if (packageName.isBlank()) return
        stoppedPackages = stoppedPackages + packageName
    }

    /** Returns the packages stopped since the last call and forgets them. */
    @Synchronized
    fun consumeStoppedPackages(): Set<String> {
        val stopped = stoppedPackages
        stoppedPackages = emptySet()
        return stopped
    }

    @Synchronized
    fun clear() {
        selectedApps = emptyList()
        automaticMode = false
        stoppedCount = 0
        isFlowActive = false
        currentTargetPackage = ""
        wasStoppedBeforeOpen = false
        stoppedPackages = emptySet()
    }
}
