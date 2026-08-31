package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDataUsageUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DataUsageUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

class DataUsageViewModel(
    private val getDataUsageUseCase: GetDataUsageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DataUsageUiState())
    val uiState = _uiState.asStateFlow()

    /** Only the filter combination currently being loaded may publish a result. */
    private var loadJob: Job? = null

    init {
        load(_uiState.value.networkType, _uiState.value.period)
    }

    fun selectNetworkType(networkType: NetworkType) {
        if (networkType == _uiState.value.networkType) return
        load(networkType, _uiState.value.period)
    }

    fun selectPeriod(period: UsagePeriod) {
        if (period == _uiState.value.period) return
        load(_uiState.value.networkType, period)
    }

    /** Re-reads after the user has returned from granting Usage Access. */
    fun refresh() {
        load(_uiState.value.networkType, _uiState.value.period)
    }

    private fun load(networkType: NetworkType, period: UsagePeriod) {
        // A filter change abandons the read in flight: a month's worth of per-day queries
        // is slow enough that a stale one could otherwise land after the new selection.
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            _uiState.value = DataUsageUiState(
                networkType = networkType,
                period = period,
                content = DataUsageContent.Loading,
            )

            if (!getDataUsageUseCase.isUsageAccessGranted()) {
                setContent(DataUsageContent.PermissionRequired)
                return@launch
            }

            val content = runCatching { getDataUsageUseCase(networkType, period) }
                .fold(
                    onSuccess = { report ->
                        if (report.isEmpty) DataUsageContent.Empty
                        else DataUsageContent.Ready(report)
                    },
                    onFailure = { throwable ->
                        if (throwable is CancellationException) throw throwable
                        // Access can be revoked between the check above and the query.
                        if (throwable is SecurityException) DataUsageContent.PermissionRequired
                        else DataUsageContent.Error(R.string.data_usage_error)
                    },
                )

            coroutineContext.ensureActive()
            setContent(content)
        }
    }

    private fun setContent(content: DataUsageContent) {
        _uiState.update { it.copy(content = content) }
    }
}
