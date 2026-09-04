package com.example.ads

import android.app.Application
import android.content.Context
import com.example.ads.di.adsModule
import com.example.ads.internal.BuildConfigAdUnitProvider
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

/**
 * Verifies the module's dependency graph resolves. Constructor injection means a missing or
 * misordered binding is otherwise only discovered at runtime, on a user's device.
 */
class AdsModuleTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `ads module graph resolves given the app-supplied bindings`() {
        adsModule.verify(
            extraTypes = listOf(
                // Supplied by androidContext() at runtime.
                Context::class,
                Application::class,
                // The three bindings a consuming app provides - see AdsManager's docs.
                // AdUnitProvider is NOT one of them: the module binds its own build-config-backed
                // implementation, so no app or server value can choose an ad unit.
                AdsConfig::class,
                ProStatusProvider::class,
                AdSlotStyleProvider::class,
            ),
        )
    }

    // The Remote Config number -> style mapping lives in AdRemoteStylesTest.

    /**
     * The unit tests run against the debug variant, so this asserts the debug half of the
     * build-config contract directly: every format resolves to a Google test unit, and no
     * production publisher id can leak into a developer build.
     */
    @Test
    fun `the debug build configuration supplies only Google test units`() {
        val provider = BuildConfigAdUnitProvider()

        AdFormat.entries.forEach { format ->
            val unit = provider.adUnitId(format, AdPlacement.Default)

            assertNotNull("$format has no ad unit in the debug build configuration", unit)
            assertTrue(
                "$format resolved to $unit, which is not a Google test unit",
                unit!!.startsWith(GOOGLE_TEST_PUBLISHER_ID),
            )
        }
    }

    private companion object {
        const val GOOGLE_TEST_PUBLISHER_ID = "ca-app-pub-3940256099942544/"
    }
}
