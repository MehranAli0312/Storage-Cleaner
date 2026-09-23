package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneCheck
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneDiagnosis
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem

@Keep
data class FixMyPhoneVerification(
    val metric: FixMyPhoneMetric,
    val before: Long,
    val after: Long,
) {
    val changed: Boolean get() = before != after

    val improved: Boolean
        get() = when (metric) {
            FixMyPhoneMetric.FREE_STORAGE -> after > before
            FixMyPhoneMetric.BRIGHTNESS,
            FixMyPhoneMetric.SCREEN_TIMEOUT,
            FixMyPhoneMetric.RUNNING_APPS,
            -> after < before
        }
}

sealed interface FixMyPhoneUiState {

    @Keep
    data object SelectingProblem : FixMyPhoneUiState

    @Keep
    data class Diagnosing(
        val problem: FixMyPhoneProblem,
        val checks: List<FixMyPhoneCheck>,
        val completedChecks: Set<FixMyPhoneCheck> = emptySet(),
    ) : FixMyPhoneUiState {

        val completedCount: Int get() = checks.count { it in completedChecks }

        val progress: Float get() = if (checks.isEmpty()) 0f else completedCount.toFloat() / checks.size
    }

    @Keep
    data class Ready(
        val diagnosis: FixMyPhoneDiagnosis,
        val verifications: List<FixMyPhoneVerification> = emptyList(),
        val isVerifying: Boolean = false,
        val checkedAfterFix: Boolean = false,
    ) : FixMyPhoneUiState {

        val confirmedChanges: List<FixMyPhoneVerification>
            get() = verifications.filter { it.changed }

        val hasVerifySection: Boolean get() = isVerifying || checkedAfterFix
    }
}
