package com.example.common

import androidx.lifecycle.MutableLiveData

object Constants {
    var clickCount = 3
    var isInterstitialShowed = false
    var OTHER_AD_ON_DISPLAY = false

    var appIsForeground = true
    var appOpenStarted = false
    var splashEnd = false

    var isFromFeatured = false
    var isFromRewarded = false
    var isInterstitial = false

    var notFirstLaunch: Boolean = false

    var SHOW_ONBOARD_AD_PAGE: Boolean = true

    var isProVersion = MutableLiveData(false)
    fun isProVersion() = isProVersion.value ?: false
}
