package com.example.ads.internal

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mutual-exclusion audit for the full-screen lock: at most one caller may hold it at a time.
 *
 * [AdsRuntimeState.markFullScreenVisible], [AdsRuntimeState.releaseFullScreen] and
 * [AdsRuntimeState.enoughTimeSinceLastFullScreenAd] call [android.os.SystemClock], which is not
 * available on the plain JVM unit test runner used by this module, so this only exercises the
 * lock's compare-and-set semantics - the part [AdGate.tryAcquireFullScreen] and
 * [FullScreenAdController.show] rely on to guarantee Interstitial, Rewarded, Rewarded Interstitial
 * and App Open can never be shown at the same time.
 */
class AdsRuntimeStateTest {

    @Test
    fun `second acquire fails while the first still holds the lock`() {
        val state = AdsRuntimeState()

        assertTrue(state.tryAcquireFullScreen())
        assertFalse(state.tryAcquireFullScreen())
    }
}
