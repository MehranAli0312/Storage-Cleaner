package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

    @Synchronized
    fun prepare(apps: List<AppInfo>) {
        isFlowActive = false
        currentTargetPackage = ""
        stoppedPackages = emptySet()
        _state.value = ProcessStopState(apps = apps)
    }

    @Synchronized
    fun start(): AppInfo? {
        val first = _state.value.apps.firstOrNull() ?: return null
        isFlowActive = true
        currentTargetPackage = first.packageName
        _state.update {
            it.copy(
                processedCount = 0,
                stoppedCount = 0,
                isActive = true,
                isFinished = false,
                isStoppedByUser = false,
            )
        }
        return first
    }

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
                isActive = next != null,
                isFinished = next == null,
            )
        }
        return next
    }

    @Synchronized
    fun abort() {
        isFlowActive = false
        currentTargetPackage = ""
        _state.update { it.copy(isActive = false) }
    }

    @Synchronized
    fun stopByUser() {
        if (!isFlowActive) return
        isFlowActive = false
        currentTargetPackage = ""
        _state.update { it.copy(isActive = false, isFinished = true, isStoppedByUser = true) }
    }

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
