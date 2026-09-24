package com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.models.processingTitleRes
import java.text.NumberFormat

@Composable
internal fun CleanerOperationProgressContent(
    kind: CleanerOperationKind,
    processed: Int,
    total: Int,
    isFinished: Boolean,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val shownProcessed = if (isFinished) total else processed
    CleanerProcessingLayout(
        progress = if (total > 0) shownProcessed.toFloat() / total else 0f,
        orbHeadline = stringResource(
            R.string.processing_count,
            numberFormat.format(shownProcessed),
            numberFormat.format(total),
        ),
        orbCaption = stringResource(R.string.processing_count_caption),
        title = stringResource(kind.processingTitleRes),
        subtitle = stringResource(R.string.processing_subtitle),
        isFinished = isFinished,
    )
}
