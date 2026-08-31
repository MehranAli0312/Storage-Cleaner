package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * The result of one diagnosis: what was read, what that suggests, and what to do about it.
 *
 * [snapshot] is kept alongside the findings because it is also the "before" reading — after
 * the user has acted on a step, the same measurements are taken again and compared against it.
 */
data class FixMyPhoneDiagnosis(
    val problem: FixMyPhoneProblem,
    val snapshot: FixMyPhoneSnapshot,
    val findings: List<FixMyPhoneFinding> = emptyList(),
    val plan: List<FixMyPhonePlanStep> = emptyList(),
) {

    /** Whether anything was actually measured, as opposed to only explained. */
    val hasMeasuredCause: Boolean
        get() = findings.any { it.confidence != FixMyPhoneConfidence.INFO }
}
