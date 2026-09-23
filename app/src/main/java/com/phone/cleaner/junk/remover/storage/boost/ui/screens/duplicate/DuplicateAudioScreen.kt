package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.rememberCallerRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.toAudioScreenState
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateAudioViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicateAudioScreen(
    navController: NavHostController,
    vm: DuplicateAudioViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val returnRoute = rememberCallerRoute(navController)

    OnResumeEffect {
        vm.loadDuplicates(context)
    }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val selectedPaths by vm.selectedPaths.collectAsStateWithLifecycle()
    val keepBestShots by vm.keepBestShots.collectAsStateWithLifecycle()
    val screenState = remember(uiState) { uiState.toAudioScreenState() }

    DuplicateCopyScreenContent(
        state = screenState,
        kind = DuplicateCopyKind.AUDIO,
        selectedPaths = selectedPaths,
        keepBestShots = keepBestShots,
        titleRes = R.string.dup_audios,
        emptyMessageRes = R.string.no_duplicate_audios,
        onBack = { navController.popBackStackOnClick() },
        onKeepBestShotsChange = vm::setKeepBestShots,
        onToggle = vm::toggleSelection,
        onSetSelection = vm::setSelection,
        onSelectAll = vm::selectAll,
        onClearSelection = vm::clearSelection,
        onDelete = {
            vm.deleteSelected { result ->
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = returnRoute,
                    )
                }
            }
        },
    )
}
