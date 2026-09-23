package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.data.compressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoGroupViewModel

@Composable
fun rememberCompressDashboardCardState(
    kind: CompressDashboardKind,
    viewModel: PhotoGroupViewModel,
): CompressDashboardCardState {
    val context = LocalContext.current
    val permissionUiState by LocalAppPermissionManager.current.uiState
        .collectAsStateWithLifecycle()
    val hasPermission = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    LaunchedEffect(hasPermission) {
        viewModel.loadGroups(context)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    return remember(kind, uiState, summary) {
        compressDashboardCardState(
            kind = kind,
            uiState = uiState,
            cachedSummary = summary,
        )
    }
}
