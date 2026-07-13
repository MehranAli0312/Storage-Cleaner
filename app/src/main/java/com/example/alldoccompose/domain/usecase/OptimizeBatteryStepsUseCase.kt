package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.data.local.BatteryOptimizeHelper
import com.example.alldoccompose.domain.models.BatteryOptimizeStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class OptimizeBatteryStepsUseCase(
    private val optimizeHelper: BatteryOptimizeHelper,
) {

    /**
     * Runs [onStepStarted] → applies the setting → short delay → [onStepCompleted]
     * for each step in order so the UI can reveal + check them one by one.
     */
    suspend operator fun invoke(
        onStepStarted: (BatteryOptimizeStep) -> Unit,
        onStepCompleted: (BatteryOptimizeStep) -> Unit,
        onAllCompleted: () -> Unit,
    ) = withContext(Dispatchers.Default) {
        BatteryOptimizeStep.ordered.forEach { step ->
            onStepStarted(step)
            withContext(Dispatchers.IO) {
                optimizeHelper.apply(step)
            }
            delay(STEP_VISIBLE_MS)
            onStepCompleted(step)
            delay(STEP_GAP_MS)
        }
        onAllCompleted()
    }

    private companion object {
        const val STEP_VISIBLE_MS = 700L
        const val STEP_GAP_MS = 250L
    }
}
