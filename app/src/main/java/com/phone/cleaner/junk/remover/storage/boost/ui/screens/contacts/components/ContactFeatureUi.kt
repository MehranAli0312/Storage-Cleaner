package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager

@Composable
fun ContactPermissionLoadEffect(
    onLoad: (force: Boolean) -> Unit,
) {
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()

    // Not a forced reload: the repository keeps one shared contact snapshot, so re-entering a
    // contact screen reuses it instead of rescanning the provider behind the navigation animation.
    LaunchedEffect(permissionUiState.grantedPermissions) {
        onLoad(false)
    }
}

@Composable
fun ContactScanningProgressBar(isScanning: Boolean) {
    if (!isScanning) return
    LinearProgressIndicator(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
    )
}

@Composable
fun ContactFeatureMessageState(modifier: Modifier = Modifier, message: String) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            ),
        )
    }
}
