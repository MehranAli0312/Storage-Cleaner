package com.phone.cleaner.junk.remover.storage.boost.accessibility

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object CleanerAutomationSession {

    private val _state = MutableStateFlow(CleanerAutomationState())
    val state: StateFlow<CleanerAutomationState> = _state.asStateFlow()

    @Volatile
    var isFlowActive: Boolean = false
        private set

    @Volatile
    var currentTargetPackage: String = ""
        private set

    val task: CleanerAutomationTask get() = _state.value.task

    @Synchronized
    fun start(task: CleanerAutomationTask, packageNames: List<String>): String? {
        val first = packageNames.firstOrNull() ?: return null
        _state.value = CleanerAutomationState(
            task = task,
            packageNames = packageNames,
            isActive = true,
        )
        isFlowActive = true
        currentTargetPackage = first
        return first
    }

    @Synchronized
    fun completeCurrent(): String? {
        if (!isFlowActive) return null
        val processedCount = _state.value.processedCount + 1
        val next = _state.value.packageNames.getOrNull(processedCount)

        isFlowActive = next != null
        currentTargetPackage = next.orEmpty()
        _state.update {
            it.copy(
                processedCount = processedCount,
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
        _state.update { it.copy(isActive = false, isFinished = true) }
    }

    @Synchronized
    fun stopByUser() {
        if (!isFlowActive) return
        isFlowActive = false
        currentTargetPackage = ""
        _state.update { it.copy(isActive = false, isFinished = true, isStoppedByUser = true) }
    }
}
