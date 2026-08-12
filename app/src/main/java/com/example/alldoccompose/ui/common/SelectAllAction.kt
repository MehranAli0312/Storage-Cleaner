package com.example.alldoccompose.ui.common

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
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.theme.AppTheme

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
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.padding(end = 6.dp),
        )
        AppCheckbox(
            checked = allSelected,
            onCheckedChange = onToggle,
            size = 20.dp,
            uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
        )
    }
}
