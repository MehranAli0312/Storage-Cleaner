package com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@Composable
internal fun CleanerProcessingErrorContent(
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    CleanerProcessingSurface(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Icon3D(
            iconRes = R.drawable.ic_app_action_info,
            palette = Icon3DPalette.Rose,
            size = 72.dp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.processing_error_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            ),
        )
        Text(
            text = stringResource(R.string.processing_error_body),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
        )
        Spacer(modifier = Modifier.height(24.dp))
        AppButton(
            text = stringResource(R.string.processing_try_again),
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth(),
        )
        AppButton(
            text = stringResource(R.string.back),
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            useGradient = false,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onBackground,
        )
    }
}
