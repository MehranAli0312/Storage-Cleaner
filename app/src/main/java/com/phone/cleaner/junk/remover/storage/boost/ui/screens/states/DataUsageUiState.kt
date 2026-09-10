package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod

sealed interface DataUsageContent {

    data object Loading : DataUsageContent

    data object PermissionRequired : DataUsageContent

    data object Empty : DataUsageContent

    data class Error(@StringRes val messageRes: Int) : DataUsageContent

    data class Ready(val report: DataUsageReport) : DataUsageContent
}

data class DataUsageUiState(
    val networkType: NetworkType = NetworkType.MOBILE,
    val period: UsagePeriod = UsagePeriod.THIS_MONTH,
    val content: DataUsageContent = DataUsageContent.Loading,
)
