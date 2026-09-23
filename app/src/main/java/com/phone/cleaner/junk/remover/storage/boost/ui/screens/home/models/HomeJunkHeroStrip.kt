package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkScanStage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState

sealed interface HomeJunkHeroStrip {
    data object Privacy : HomeJunkHeroStrip
    data object CacheAccess : HomeJunkHeroStrip
    data object Clean : HomeJunkHeroStrip
    data class Summary(val itemCount: Int, val categoryCount: Int) : HomeJunkHeroStrip
    data class Scanning(
        val stages: List<JunkScanStage>,
        val completedStages: Set<JunkScanStage>,
    ) : HomeJunkHeroStrip {
        val activeStage: JunkScanStage
            get() = stages.firstOrNull { it !in completedStages } ?: stages.last()

        val activeStep: Int
            get() = stages.indexOf(activeStage) + 1
    }
}

fun homeJunkHeroStrip(
    uiState: JunkCleanerUiState,
    hasStorageAccess: Boolean,
): HomeJunkHeroStrip = when {
    !hasStorageAccess -> HomeJunkHeroStrip.Privacy
    uiState.isScanning -> HomeJunkHeroStrip.Scanning(
        stages = uiState.scanStages,
        completedStages = uiState.completedScanStages,
    )

    !uiState.canScanAutomation -> HomeJunkHeroStrip.CacheAccess
    uiState.foundItemCount == 0 -> HomeJunkHeroStrip.Clean
    else -> HomeJunkHeroStrip.Summary(
        itemCount = uiState.foundItemCount,
        categoryCount = uiState.foundCategoryCount,
    )
}
