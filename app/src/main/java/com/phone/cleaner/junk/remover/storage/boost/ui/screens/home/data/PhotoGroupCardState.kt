package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.PhotoGroupViewModel

@Composable
fun rememberPhotoGroupCardState(
    viewModel: PhotoGroupViewModel,
    emptyType: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
): HomeFeatureCardState {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()

    return remember(uiState, summary, emptyType) {
        duplicateGroupCardState(
            uiState = uiState,
            emptyType = emptyType,
            cachedSummary = summary,
        )
    }
}
