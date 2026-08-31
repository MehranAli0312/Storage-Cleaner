package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R

/**
 * Shared app-bar Select All / Unselect All control.
 * Shows a checkbox plus label that toggles with [allSelected].
 */
@Composable
fun SelectAllAction(
    allSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.clickable(onClick = onToggle),
    ) {
        Text(
            text = stringResource(
                if (allSelected) R.string.unselect_all else R.string.select_all,
            ),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.padding(end = 7.dp),
        )
        AppCheckbox(
            checked = allSelected,
            onCheckedChange = onToggle,
        )
    }
}
