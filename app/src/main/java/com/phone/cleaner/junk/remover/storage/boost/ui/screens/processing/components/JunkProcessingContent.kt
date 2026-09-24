package com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkCleaningStepsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components.JunkHandsOffBanner
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkStepStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.progress
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.statusOf
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.JunkCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun JunkProcessingContent(
    isFinished: Boolean,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val plan = viewModel.cleaningPlan
    val stage = uiState.cleaningStage
    val steps = plan.steps.map { it to plan.statusOf(it, stage, isFinished) }
    val isAutomating =
        steps.any { (step, status) -> step.isAutomated && status is JunkStepStatus.Running }

    CleanerProcessingLayout(
        progress = plan.progress(stage, isFinished),
        orbHeadline = plan.selectedBytes.formatStorageSize(),
        orbCaption = stringResource(R.string.junk_clean_being_cleaned),
        title = stringResource(R.string.junk_clean_title),
        subtitle = stringResource(R.string.junk_clean_subtitle),
        isFinished = isFinished,
    ) {
        if (steps.isNotEmpty()) {
            JunkCleaningStepsCard(steps = steps, modifier = Modifier.fillMaxWidth())
        }
        AnimatedVisibility(
            visible = isAutomating,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            JunkHandsOffBanner()
        }
    }
}
