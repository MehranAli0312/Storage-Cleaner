package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class FixMyPhonePlanStep(
    val order: Int,
    val finding: FixMyPhoneFinding,
    val action: FixMyPhoneAction,
)
