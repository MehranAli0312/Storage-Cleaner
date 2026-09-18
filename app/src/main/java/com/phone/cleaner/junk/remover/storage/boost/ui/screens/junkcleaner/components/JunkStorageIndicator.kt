package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun JunkStorageIndicator(
    modifier: Modifier = Modifier,
    selectedCount: Int,
    totalSizeBytes: Long,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        val selectedText = stringResource(R.string.n_selected, selectedCount)
        Text(
            text = if (totalSizeBytes > 0L) {
                stringResource(R.string.selected_with_size, selectedText, totalSizeBytes.formatStorageSize())
            } else {
                selectedText
            },
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}
