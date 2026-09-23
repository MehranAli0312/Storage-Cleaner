package com.phone.cleaner.junk.remover.storage.boost.domain.models

enum class FixMyPhoneCheck {
    STORAGE,
    BATTERY,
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

        FixMyPhoneProblem.BATTERY_DRAINS -> listOf(
            FixMyPhoneCheck.BATTERY,
            FixMyPhoneCheck.DISPLAY,
            FixMyPhoneCheck.RUNNING_APPS,
            FixMyPhoneCheck.DAY_USAGE,
        )

        FixMyPhoneProblem.GETTING_HOT -> listOf(
            FixMyPhoneCheck.BATTERY,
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
            FixMyPhoneCheck.BATTERY,
            FixMyPhoneCheck.NETWORK,
            FixMyPhoneCheck.RUNNING_APPS,
            FixMyPhoneCheck.DISPLAY,
        )
    }
