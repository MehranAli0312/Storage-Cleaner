package com.phone.cleaner.junk.remover.storage.boost.domain.models

sealed interface CleanerSessionState {

    data object Idle : CleanerSessionState

    data class Running(
        val kind: CleanerOperationKind,
        val processed: Int,
        val total: Int,
    ) : CleanerSessionState

    data class Finished(
        val kind: CleanerOperationKind,
        val result: CleanResult,
    ) : CleanerSessionState

    data class Failed(val kind: CleanerOperationKind) : CleanerSessionState
}
