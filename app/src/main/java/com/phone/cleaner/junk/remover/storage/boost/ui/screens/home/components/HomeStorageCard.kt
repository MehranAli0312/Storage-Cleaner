package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun HomeStorageCard(storageSpecs: StorageSpecs?, modifier: Modifier = Modifier) {
    val storage = storageSpecs?.takeIf { it.totalBytes > 0L }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(28.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StorageRow(R.string.home_storage_total, storage?.totalBytes)
        StorageRow(R.string.home_storage_used, storage?.usedBytes)
        StorageRow(R.string.home_storage_free, storage?.availableBytes)
    }
}

@Composable
private fun StorageRow(@StringRes label: Int, bytes: Long?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(label),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = bytes?.formatStorageSize() ?: stringResource(R.string.app_usage_unavailable),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
