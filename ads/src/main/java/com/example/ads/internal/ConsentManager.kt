package com.example.ads.internal

import android.app.Activity
import android.content.Context
import com.example.ads.ConsentResult
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

/**
 * UMP consent, unchanged in substance by the Next-Gen migration - the User Messaging Platform SDK
 * is the same library. Wrapped in a suspend function so callers can sequence initialisation
 * against it instead of nesting callbacks.
 */
internal class ConsentManager(
    private val context: Context,
    private val log: AdsLog,
) {

    /**
     * UMP hands back a process-wide singleton, so this is the same object the consent form will
     * later update. Built from the application context, which is what makes the cached-consent read
     * below possible before any Activity exists.
     */
    private val consentInformation: ConsentInformation by lazy {
        UserMessagingPlatform.getConsentInformation(context)
    }

    /**
     * True when the SDK may request ads, whether or not a form was shown.
     *
     * UMP persists the previous session's answer, so on every launch after the first this returns
     * the cached result immediately - no network round trip. Reading it at startup is what lets a
     * returning user's ads become eligible as soon as the SDK finishes initialising, instead of
     * waiting for [requestConsent] to complete in the first Activity. Google documents this as the
     * intended startup pattern.
     */
    fun canRequestAds(): Boolean = runCatching { consentInformation.canRequestAds() }
        .onFailure { log.w("Cached consent check failed", it) }
        .getOrDefault(false)

    suspend fun requestConsent(activity: Activity): ConsentResult =
        withContext(Dispatchers.Main.immediate) {
            suspendCancellableCoroutine { continuation ->
                val params = ConsentRequestParameters.Builder()
                    .setTagForUnderAgeOfConsent(false)
                    .build()

                val information = consentInformation

                var resumed = false
                fun finish(result: ConsentResult) {
                    if (!resumed && continuation.isActive) {
                        resumed = true
                        continuation.resume(result)
                    }
                }

                information.requestConsentInfoUpdate(
                    activity,
                    params,
                    {
                        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                            if (formError != null) {
                                log.w("Consent form error ${formError.errorCode}: ${formError.message}")
                            }
                            finish(
                                if (information.canRequestAds()) ConsentResult.CanRequestAds
                                else ConsentResult.CannotRequestAds
                            )
                        }
                    },
                    { requestError ->
                        log.w("Consent update failed ${requestError.errorCode}: ${requestError.message}")
                        // A failed update is not fatal: cached consent may still permit requests.
                        finish(
                            if (information.canRequestAds()) ConsentResult.CanRequestAds
                            else ConsentResult.Error(requestError.message ?: "consent update failed")
                        )
                    },
                )
            }
        }
}
