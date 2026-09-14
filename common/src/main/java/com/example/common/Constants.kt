package com.example.common

import androidx.lifecycle.MutableLiveData

object Constants {
    var splashEnd = false

    var SHOW_ONBOARD_AD_PAGE: Boolean = true

    var isProVersion = MutableLiveData(false)
    fun isProVersion() = isProVersion.value ?: false
}
