package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared state for one stop run.
 *
 * The accessibility service walks the whole selection while our app sits in the background, so the
 * queue and its progress live here rather than in a ViewModel: the service drives it and the start
 * screen only observes [state].
 */
object ProcessManagerSession {

    private val _state = MutableStateFlow(ProcessStopState())
    val state: StateFlow<ProcessStopState> = _state.asStateFlow()

    @Volatile
    var isFlowActive: Boolean = false
        private set

    @Volatile
    var currentTargetPackage: String = ""
        private set

    val stoppedCount: Int get() = _state.value.stoppedCount

    @Volatile
    private var stoppedPackages: Set<String> = emptySet()

    /** Hands the selection over to the start screen; the run itself begins with [start]. */
    @Synchronized
    fun prepare(apps: List<AppInfo>) {
        isFlowActive = false
        currentTargetPackage = ""
        stoppedPackages = emptySet()
        _state.value = ProcessStopState(apps = apps)
    }

    /** Marks the run as active and returns the app whose App Info page has to be opened first. */
    @Synchronized
    fun start(): AppInfo? {
        val first = _state.value.apps.firstOrNull() ?: return null
        isFlowActive = true
        currentTargetPackage = first.packageName
        _state.update {
            it.copy(
                processedCount = 0,
                stoppedCount = 0,
                isFinished = false,
            )
        }
        return first
    }

    /**
     * Records the outcome of the current app and returns the next one to open, or null once the
     * whole selection has been handled.
     */
    @Synchronized
    fun completeCurrent(stopped: Boolean): AppInfo? {
        if (!isFlowActive) return null
        val current = _state.value.currentApp ?: return null
        if (stopped) stoppedPackages = stoppedPackages + current.packageName

        val processedCount = _state.value.processedCount + 1
        val stoppedCount = _state.value.stoppedCount + if (stopped) 1 else 0
        val next = _state.value.apps.getOrNull(processedCount)

        isFlowActive = next != null
        currentTargetPackage = next?.packageName.orEmpty()
        _state.update {
            it.copy(
                processedCount = processedCount,
                stoppedCount = stoppedCount,
                isFinished = next == null,
            )
        }
        return next
    }

    @Synchronized
    fun abort() {
        isFlowActive = false
        currentTargetPackage = ""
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
        isFlowActive = false
        currentTargetPackage = ""
        stoppedPackages = emptySet()
        _state.value = ProcessStopState()
    }
}
