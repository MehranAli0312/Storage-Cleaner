package com.phone.cleaner.junk.remover.storage.boost.premium

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProStatusStore {

    private val _status = MutableStateFlow(false)

    val status: StateFlow<Boolean> = _status.asStateFlow()

    fun resolve(isPro: Boolean) {
        _status.value = isPro
    }
}
