package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddSpacer() {
    Spacer(Modifier.height(10.dp))
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f),
        thickness = 0.5.dp,
    )
    Spacer(Modifier.height(10.dp))
}