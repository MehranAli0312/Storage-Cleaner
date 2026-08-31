package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneDiagnosis
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem

/**
 * One metric read before a fix and again after coming back from it.
 *
 * Both figures are real readings of the same measurement. There is no entry here for anything
 * the device could not be asked twice, which is what keeps the verify section from ever
 * claiming an improvement it did not see.
 */
@Keep
data class FixMyPhoneVerification(
    val metric: FixMyPhoneMetric,
    val before: Long,
    val after: Long,
) {
    val changed: Boolean get() = before != after

    /** Positive when the reading moved the way the fix intended. */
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
    data class Diagnosing(val problem: FixMyPhoneProblem) : FixMyPhoneUiState

    /**
     * [verifications] stays empty until the user has actually come back from a step, and
     * [checkedAfterFix] is what separates "nothing to report yet" from "we looked and the
     * numbers did not move" — the second is worth saying, the first is not.
     */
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
