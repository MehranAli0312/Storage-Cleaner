package com.phone.cleaner.junk.remover.storage.boost.domain.session

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerSessionState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

typealias CleanerOperation = suspend (onProgress: (processed: Int) -> Unit) -> CleanResult

class CleanerSession {

    private class Request(
        val kind: CleanerOperationKind,
        val total: Int,
        val operation: CleanerOperation,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow<CleanerSessionState>(CleanerSessionState.Idle)
    val state: StateFlow<CleanerSessionState> = _state.asStateFlow()

    private var retryRequest: Request? = null

    fun start(kind: CleanerOperationKind, total: Int, operation: CleanerOperation): Boolean =
        start(Request(kind, total, operation))

    fun retry(): Boolean {
        val request = retryRequest ?: return false
        return start(request)
    }

    private fun start(request: Request): Boolean {
        if (request.total <= 0) return false
        val current = _state.value
        val running = CleanerSessionState.Running(request.kind, processed = 0, total = request.total)
        if (current is CleanerSessionState.Running || !_state.compareAndSet(current, running)) return false

        retryRequest = request
        scope.launch { execute(request) }
        return true
    }

    private suspend fun execute(request: Request) {
        val finalState = try {
            val result = request.operation { processed -> reportProgress(request.kind, processed) }
            CleanerSessionState.Finished(request.kind, result)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            CleanerSessionState.Failed(request.kind)
        }
        if (finalState is CleanerSessionState.Finished && finalState.result.deletedCount > 0) {
            retryRequest = null
        }
        _state.value = finalState
    }

    private fun reportProgress(kind: CleanerOperationKind, processed: Int) {
        _state.update { state ->
            if (state is CleanerSessionState.Running && state.kind == kind) {
                state.copy(processed = processed.coerceIn(state.processed, state.total))
            } else {
                state
            }
        }
    }
}
