package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.data.local.BatteryOptimizeHelper
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class OptimizeBatteryStepsUseCase(
    private val optimizeHelper: BatteryOptimizeHelper,
) {

    /**
     * Runs only [steps] in enum order: start → apply → complete/skip.
     */
    suspend operator fun invoke(
        steps: Collection<BatteryOptimizeStep>,
        onStepStarted: (BatteryOptimizeStep) -> Unit,
        onStepCompleted: (BatteryOptimizeStep, applied: Boolean) -> Unit,
        onAllCompleted: () -> Unit,
    ) = withContext(Dispatchers.Default) {
        val ordered = BatteryOptimizeStep.ordered.filter { it in steps }
        if (ordered.isEmpty()) {
            onAllCompleted()
            return@withContext
        }

        ordered.forEach { step ->
            onStepStarted(step)
            val applied = withContext(Dispatchers.IO) {
                optimizeHelper.apply(step)
            }
            delay(STEP_VISIBLE_MS.milliseconds)
            onStepCompleted(step, applied)
            delay(STEP_GAP_MS.milliseconds)
        }
        onAllCompleted()
    }

    private companion object {
        const val STEP_VISIBLE_MS = 700L
        const val STEP_GAP_MS = 250L
    }
}
