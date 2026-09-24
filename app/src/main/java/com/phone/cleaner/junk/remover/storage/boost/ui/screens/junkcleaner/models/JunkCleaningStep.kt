package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleaningStage

enum class JunkCleaningStep(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
    val isAutomated: Boolean,
) {
    FILES(R.string.junk_step_files, R.drawable.ic_hero_glyph_junk, Icon3DPalette.Amber, isAutomated = false),
    APP_CACHE(R.string.junk_step_app_cache, R.drawable.ic_hero_glyph_cache, Icon3DPalette.Sky, isAutomated = true),
    BROWSER_DATA(R.string.junk_step_browser, R.drawable.ic_hero_glyph_browser, Icon3DPalette.Teal, isAutomated = true),
}

@Immutable
sealed interface JunkStepStatus {
    data object Waiting : JunkStepStatus

    data class Running(val current: Int, val total: Int) : JunkStepStatus {
        val fraction: Float get() = if (total > 0) current.toFloat() / total else 0f
    }

    data object Done : JunkStepStatus
}

@Immutable
data class JunkCleaningPlan(
    val steps: List<JunkCleaningStep>,
    val selectedBytes: Long,
    val selectedCount: Int,
)

fun JunkCleanerUiState.cleaningPlan(): JunkCleaningPlan {
    val selectedTypes = categories.filter { it.selectedIds.isNotEmpty() }.map { it.type }.toSet()
    val steps = buildList {
        if (selectedTypes.any { !it.requiresAutomationAccess }) add(JunkCleaningStep.FILES)
        if (JunkCategoryType.APP_CACHE in selectedTypes) add(JunkCleaningStep.APP_CACHE)
        if (JunkCategoryType.BROWSER_DATA in selectedTypes) add(JunkCleaningStep.BROWSER_DATA)
    }
    return JunkCleaningPlan(
        steps = steps,
        selectedBytes = totalSelectedSizeBytes,
        selectedCount = totalSelectedCount,
    )
}

private val JunkCleaningStage.step: JunkCleaningStep
    get() = when (this) {
        is JunkCleaningStage.DeletingFiles -> JunkCleaningStep.FILES
        is JunkCleaningStage.ClearingAppCache -> JunkCleaningStep.APP_CACHE
        is JunkCleaningStage.ClearingBrowserData -> JunkCleaningStep.BROWSER_DATA
    }

fun JunkCleaningPlan.statusOf(
    step: JunkCleaningStep,
    stage: JunkCleaningStage?,
    isFinished: Boolean,
): JunkStepStatus {
    if (isFinished) return JunkStepStatus.Done
    val activeStep = stage?.step
        ?: return if (steps.firstOrNull() == step) JunkStepStatus.Running(0, 0) else JunkStepStatus.Waiting
    val stepIndex = steps.indexOf(step)
    val activeIndex = steps.indexOf(activeStep)
    return when {
        stepIndex < activeIndex -> JunkStepStatus.Done
        stepIndex > activeIndex -> JunkStepStatus.Waiting
        stage is JunkCleaningStage.DeletingFiles -> JunkStepStatus.Running(stage.current, stage.total)
        stage is JunkCleaningStage.ClearingAppCache -> JunkStepStatus.Running(stage.current, stage.total)
        stage is JunkCleaningStage.ClearingBrowserData -> JunkStepStatus.Running(stage.current, stage.total)
        else -> JunkStepStatus.Running(0, 0)
    }
}

fun JunkCleaningPlan.progress(stage: JunkCleaningStage?, isFinished: Boolean): Float {
    if (isFinished) return 1f
    if (steps.isEmpty()) return 0f
    val statuses = steps.map { statusOf(it, stage, isFinished = false) }
    val completed = statuses.count { it is JunkStepStatus.Done }
    val running = statuses.filterIsInstance<JunkStepStatus.Running>().firstOrNull()?.fraction ?: 0f
    return ((completed + running) / steps.size).coerceIn(0f, 1f)
}
