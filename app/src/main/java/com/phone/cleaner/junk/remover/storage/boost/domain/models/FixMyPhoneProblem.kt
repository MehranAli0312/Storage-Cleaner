package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * The complaints Fix My Phone starts from, in the user's own words.
 *
 * They are deliberately not named after the features that answer them: picking the right tool
 * is the app's job, and a user who already knew it was a Process Manager problem would not
 * need this screen.
 */
enum class FixMyPhoneProblem {
    FEELS_SLOW,
    BATTERY_DRAINS,
    GETTING_HOT,
    SLOW_INTERNET,
    APP_KEEPS_CRASHING,
    APPS_OPEN_SLOWLY,
    TOO_MUCH_MOBILE_DATA,
    TOO_MANY_NOTIFICATIONS,
    SOMETHING_ELSE,
}
