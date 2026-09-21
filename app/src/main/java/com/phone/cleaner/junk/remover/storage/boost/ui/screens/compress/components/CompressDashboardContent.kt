package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.ContentModel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.data.compressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoGroupViewModel

@Composable
fun CompressDashboardContent(
    contentModel: ContentModel,
    viewModel: PhotoGroupViewModel,
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current
    val permissionUiState by LocalAppPermissionManager.current.uiState
        .collectAsStateWithLifecycle()
    val hasPermission = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    LaunchedEffect(hasPermission) {
        viewModel.loadGroups(context)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val cardState = remember(contentModel.kind, uiState, summary) {
        compressDashboardCardState(
            kind = contentModel.kind,
            uiState = uiState,
            cachedSummary = summary,
        )
    }

    CompressDashboardContentBody(
        contentModel = contentModel,
        cardState = cardState,
        onClick = onClick,
    )
}
