package com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote

enum class RemoteConfigResolution {

    Pending,

    DefaultsOrPreviouslyActivatedApplied,

    FetchResolved,

    FetchFailed,
    ;

    val isTerminal: Boolean
        get() = this == FetchResolved || this == FetchFailed

    fun isEnoughToDecide(hasEverActivated: Boolean): Boolean =
        if (hasEverActivated) this != Pending else isTerminal
}
