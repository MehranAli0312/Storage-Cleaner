package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod

/** What the Data Usage screen has to show for the selected filters. */
sealed interface DataUsageContent {

    data object Loading : DataUsageContent

    /** The platform will not answer usage queries until Usage Access is granted. */
    data object PermissionRequired : DataUsageContent

    /** Access is granted and the month genuinely has no traffic on this transport. */
    data object Empty : DataUsageContent

    data class Error(@StringRes val messageRes: Int) : DataUsageContent

    data class Ready(val report: DataUsageReport) : DataUsageContent
}

data class DataUsageUiState(
    val networkType: NetworkType = NetworkType.MOBILE,
    val period: UsagePeriod = UsagePeriod.THIS_MONTH,
    val content: DataUsageContent = DataUsageContent.Loading,
)
