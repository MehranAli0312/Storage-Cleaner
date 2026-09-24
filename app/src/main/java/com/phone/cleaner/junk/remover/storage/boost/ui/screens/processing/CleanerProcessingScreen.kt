package com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerSessionState
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components.CleanerOperationProgressContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components.CleanerProcessingErrorContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components.JunkProcessingContent
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.CleanerProcessingViewModel
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

private const val FINISH_REVEAL_MS = 500

@Composable
fun CleanerProcessingScreen(
    navController: NavHostController,
    callerRoute: String,
    viewModel: CleanerProcessingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isOutcomeFailed = state.isOutcomeFailed()

    BackHandler(enabled = !isOutcomeFailed) {}

    LaunchedEffect(Unit) {
        if (viewModel.state.value is CleanerSessionState.Idle) navController.popBackStack()
    }

    LaunchedEffect(state) {
        val finished = state as? CleanerSessionState.Finished ?: return@LaunchedEffect
        if (finished.result.deletedCount == 0) return@LaunchedEffect
        delay(FINISH_REVEAL_MS.milliseconds)
        navController.navigateToSuccess(
            deletedCount = finished.result.deletedCount,
            freedBytes = finished.result.freedBytes,
            callerRoute = callerRoute,
            failedCount = finished.result.failedCount,
        )
    }

    when (val current = state) {
        is CleanerSessionState.Running -> ProcessingContent(
            kind = current.kind,
            processed = current.processed,
            total = current.total,
            isFinished = false,
        )

        is CleanerSessionState.Finished -> if (isOutcomeFailed) {
            CleanerProcessingErrorContent(
                onRetry = viewModel::retry,
                onBack = { navController.popBackStackOnClick() },
            )
        } else {
            ProcessingContent(
                kind = current.kind,
                processed = current.result.deletedCount,
                total = current.result.deletedCount + current.result.failedCount,
                isFinished = true,
            )
        }

        is CleanerSessionState.Failed -> CleanerProcessingErrorContent(
            onRetry = viewModel::retry,
            onBack = { navController.popBackStackOnClick() },
        )

        CleanerSessionState.Idle -> Unit
    }
}

@Composable
private fun ProcessingContent(
    kind: CleanerOperationKind,
    processed: Int,
    total: Int,
    isFinished: Boolean,
) {
    if (kind == CleanerOperationKind.JUNK) {
        JunkProcessingContent(isFinished = isFinished)
    } else {
        CleanerOperationProgressContent(
            kind = kind,
            processed = processed,
            total = total,
            isFinished = isFinished,
        )
    }
}

private fun CleanerSessionState.isOutcomeFailed(): Boolean = when (this) {
    is CleanerSessionState.Failed -> true
    is CleanerSessionState.Finished -> result.deletedCount == 0
    else -> false
}
