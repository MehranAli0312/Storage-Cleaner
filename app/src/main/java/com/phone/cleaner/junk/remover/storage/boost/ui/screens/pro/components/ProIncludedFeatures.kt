package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R

private val includedFeatures = listOf(
    R.string.pro_feature_unlimited_cleaning,
    R.string.pro_feature_ads_free,
    R.string.pro_feature_compressor,
)

@Composable
internal fun ProIncludedFeatures(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.pro_whats_included),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.surface,
            ),
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            includedFeatures.forEach { featureRes ->
                ProIncludedFeatureRow(featureRes = featureRes)
            }
        }
    }
}

@Composable
private fun ProIncludedFeatureRow(@StringRes featureRes: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tick),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(width = 12.dp, height = 9.dp),
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = stringResource(featureRes),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.surface,
            ),
        )
    }
}
