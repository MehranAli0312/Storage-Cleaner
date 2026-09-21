package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models

import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.CompressDashboardKind

sealed interface CompressDashboardCardState {
    val kind: CompressDashboardKind

    data class Loading(
        override val kind: CompressDashboardKind,
    ) : CompressDashboardCardState

    data class Locked(
        override val kind: CompressDashboardKind,
    ) : CompressDashboardCardState

    data class Retry(
        override val kind: CompressDashboardKind,
    ) : CompressDashboardCardState

    data class Empty(
        override val kind: CompressDashboardKind,
    ) : CompressDashboardCardState

    data class Ready(
        override val kind: CompressDashboardKind,
        val totalSizeBytes: Long,
        val thumbnailPath: String?,
    ) : CompressDashboardCardState
}
