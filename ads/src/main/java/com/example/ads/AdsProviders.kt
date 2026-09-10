package com.example.ads

import kotlinx.coroutines.flow.StateFlow

fun interface AdUnitProvider {
    fun adUnitId(format: AdFormat, placement: AdPlacement): String?
}

fun interface ProStatusProvider {
    fun proStatus(): StateFlow<ProStatus>
}

interface AdSlotStyleProvider {

    fun styleFor(placement: AdPlacement): AdSlotStyle

    fun fullscreenStyleFor(placement: AdPlacement): FullscreenAdStyle = FullscreenAdStyle.Hidden
}
