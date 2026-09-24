package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerSessionState
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import kotlinx.coroutines.flow.StateFlow

class CleanerProcessingViewModel(
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    val state: StateFlow<CleanerSessionState> = cleanerSession.state

    fun retry() {
        cleanerSession.retry()
    }
}
