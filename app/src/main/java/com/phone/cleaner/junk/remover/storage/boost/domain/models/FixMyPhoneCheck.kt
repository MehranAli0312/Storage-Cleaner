package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class FixMyPhoneCheck {
    STORAGE,
    DISPLAY,
    CPU_LOAD,
    NETWORK,
    RUNNING_APPS,
    INSTALLED_APPS,
    DAY_USAGE,
    MOBILE_DATA,
}

val FixMyPhoneProblem.checks: List<FixMyPhoneCheck>
    get() = when (this) {
        FixMyPhoneProblem.FEELS_SLOW -> listOf(
            FixMyPhoneCheck.STORAGE,
            FixMyPhoneCheck.RUNNING_APPS,
            FixMyPhoneCheck.CPU_LOAD,
            FixMyPhoneCheck.INSTALLED_APPS,
        )

        FixMyPhoneProblem.GETTING_HOT -> listOf(
            FixMyPhoneCheck.CPU_LOAD,
            FixMyPhoneCheck.RUNNING_APPS,
            FixMyPhoneCheck.DISPLAY,
        )

        FixMyPhoneProblem.SLOW_INTERNET -> listOf(FixMyPhoneCheck.NETWORK)

        FixMyPhoneProblem.APP_KEEPS_CRASHING -> listOf(FixMyPhoneCheck.STORAGE)

        FixMyPhoneProblem.APPS_OPEN_SLOWLY -> listOf(
            FixMyPhoneCheck.STORAGE,
            FixMyPhoneCheck.RUNNING_APPS,
            FixMyPhoneCheck.CPU_LOAD,
        )

        FixMyPhoneProblem.TOO_MUCH_MOBILE_DATA -> listOf(FixMyPhoneCheck.MOBILE_DATA)

        FixMyPhoneProblem.TOO_MANY_NOTIFICATIONS -> listOf(FixMyPhoneCheck.DAY_USAGE)

        FixMyPhoneProblem.SOMETHING_ELSE -> listOf(
            FixMyPhoneCheck.STORAGE,
            FixMyPhoneCheck.NETWORK,
            FixMyPhoneCheck.RUNNING_APPS,
            FixMyPhoneCheck.DISPLAY,
        )
    }
