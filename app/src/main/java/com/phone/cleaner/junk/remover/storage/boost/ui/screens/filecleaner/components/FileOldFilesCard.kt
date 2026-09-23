package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.InsightGradientCard
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

@Composable
internal fun FileOldFilesCard(
    fileCount: Int,
    totalBytes: Long,
    onReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    InsightGradientCard(
        iconRes = R.drawable.ic_file_old_clock,
        title = stringResource(R.string.fm_old_files),
        subtitle = pluralStringResource(
            R.plurals.fm_old_files_subtitle,
            fileCount,
            NumberFormat.getIntegerInstance().format(fileCount),
        ),
        amount = totalBytes.formatStorageSize(),
        amountCaption = stringResource(R.string.fm_can_be_freed),
        actionLabel = stringResource(R.string.fm_review),
        onClick = onReview,
        modifier = modifier,
    )
}
