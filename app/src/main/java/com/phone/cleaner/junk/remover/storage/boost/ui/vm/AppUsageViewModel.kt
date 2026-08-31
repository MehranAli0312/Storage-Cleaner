package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetAppUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUsageOverviewContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUsageOverviewUiState
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDayFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

/** Today's usage, as the App Usage entry screen summarises it. */
class AppUsageViewModel(
    private val getAppUsageUseCase: GetAppUsageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUsageOverviewUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    /** Re-reads after the user has returned from granting a permission in Settings. */
    fun refresh() {
        load()
    }

    private fun load() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.value = AppUsageOverviewUiState(
                isNotificationAccessGranted = getAppUsageUseCase.isNotificationAccessGranted(),
                content = AppUsageOverviewContent.Loading,
            )

            if (!getAppUsageUseCase.isUsageAccessGranted()) {
                setContent(AppUsageOverviewContent.PermissionRequired)
                return@launch
            }

            val today = UsageDayFactory.dayContaining(System.currentTimeMillis())
            val content = runCatching { getAppUsageUseCase.dayReport(today) }
                .fold(
                    onSuccess = { report ->
                        if (report.isEmpty) {
                            AppUsageOverviewContent.Empty
                        } else {
                            AppUsageOverviewContent.Ready(report)
                        }
                    },
                    onFailure = { throwable ->
                        if (throwable is CancellationException) throw throwable
                        // Access can be revoked between the check above and the query.
                        if (throwable is SecurityException) {
                            AppUsageOverviewContent.PermissionRequired
                        } else {
                            AppUsageOverviewContent.Error(R.string.app_usage_error)
                        }
                    },
                )

            coroutineContext.ensureActive()
            setContent(content)
        }
    }

    private fun setContent(content: AppUsageOverviewContent) {
        _uiState.update { it.copy(content = content) }
    }
}
