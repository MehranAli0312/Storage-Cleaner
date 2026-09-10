package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class FixMyPhoneDiagnosis(
    val problem: FixMyPhoneProblem,
    val snapshot: FixMyPhoneSnapshot,
    val findings: List<FixMyPhoneFinding> = emptyList(),
    val plan: List<FixMyPhonePlanStep> = emptyList(),
) {

    val hasMeasuredCause: Boolean
        get() = findings.any { it.confidence != FixMyPhoneConfidence.INFO }
}
