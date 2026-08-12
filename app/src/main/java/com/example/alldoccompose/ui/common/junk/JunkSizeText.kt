package com.example.alldoccompose.ui.common.junk

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.util.formatStorageSize

@Composable
fun JunkSizeText(
    sizeBytes: Long,
    modifier: Modifier = Modifier,
) {
    Text(
        text = sizeBytes.formatStorageSize(),
        style = MaterialTheme.typography.labelMedium.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
        ),
        modifier = modifier.padding(end = 14.dp),
    )
}
