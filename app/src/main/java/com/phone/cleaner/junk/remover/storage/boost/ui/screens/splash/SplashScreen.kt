package com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash

import android.annotation.SuppressLint
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.ads.AdPlacement
import com.example.common.Constants.splashEnd
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ads.ScreenAds
import com.phone.cleaner.junk.remover.storage.boost.ads.SplashAdTiming
import com.phone.cleaner.junk.remover.storage.boost.ads.SplashFullscreen
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberScreenAds
import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.components.SplashAmbientBackground
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.components.SplashTagline
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SplashViewModel
import com.phone.cleaner.junk.remover.storage.boost.widget.WidgetNavigation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(), navParentController: NavHostController
) {
    val progress = remember { Animatable(0f) }
    val colorScheme = MaterialTheme.colorScheme
    val ads = rememberScreenAds()
    val appFirebaseRemote: AppFirebaseRemote = koinInject()
    val network: NetworkConnectivityChecker = koinInject()

    LaunchedEffect(Unit) {
        val skipSplash = WidgetNavigation.hasPendingDestination()
        if (skipSplash) {
            // A widget or notification tap already named a destination. The user asked for that
            // screen, not for the app's front door, so nothing is interposed in front of it.
            progress.snapTo(1f)
            goToHome(navParentController)
            return@LaunchedEffect
        }

        val startedAt = SystemClock.elapsedRealtime()

        // The bar creeps towards - never to - full for as long as work is outstanding, so it can
        // only read as complete at the moment the screen actually changes. Runs alongside the wait
        // rather than before it: the old fixed one-second tween finished while the ad was still
        // loading, which is what left the user looking at a full bar on a still screen.
        val creep = launch {
            progress.animateTo(
                targetValue = SplashAdTiming.PROGRESS_CREEP_TARGET,
                animationSpec = tween(
                    durationMillis = SplashAdTiming.MAX_TOTAL_WAIT_MS.toInt(),
                    easing = LinearEasing,
                ),
            )
        }

        val isFirstSession = viewModel.getSplashStatus().first()

        withTimeoutOrNull(SplashAdTiming.MAX_TOTAL_WAIT_MS.milliseconds) {
            prepareSplashAd(ads, appFirebaseRemote, network)
        }

        // Hold the brand for its minimum even when everything resolved instantly.
        val elapsed = SystemClock.elapsedRealtime() - startedAt
        if (elapsed < SplashAdTiming.MIN_SPLASH_MS) {
            delay((SplashAdTiming.MIN_SPLASH_MS - elapsed).milliseconds)
        }

        creep.cancel()
        progress.animateTo(1f, tween(SplashAdTiming.PROGRESS_FINISH_MS))

        // Continue as soon as the interstitial is on screen so dismiss never briefly reveals the
        // splash underneath. If nothing is shown, onDone still fires once when the attempt settles.
        ads.fullscreen(AdPlacement.SplashFullscreen, continueWhenShown = true) {
            if (isFirstSession) {
                goToLanguage(navParentController)
            } else {
                goToHome(navParentController)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SplashAmbientBackground(modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val logoSize = 200.dp
            val logoToTextSpacing = 80.dp
            val logoVerticalOffset = (-100).dp

            Image(
                painter = painterResource(R.drawable.splash_logo),
                contentDescription = stringResource(R.string.splash_logo_content_description),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = logoVerticalOffset)
                    .size(logoSize)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = logoSize / 2 + logoToTextSpacing + logoVerticalOffset)
                    .padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                        ) {
                            append(stringResource(R.string.splash_brand_smart))
                        }
                        append(" ")
                        withStyle(
                            SpanStyle(
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        ) {
                            append(stringResource(R.string.phone))
                        }
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 32.sp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                SplashTagline(
                    mutedColor = colorScheme.onSurfaceVariant,
                    accentColor = colorScheme.primary,
                )
            }

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(vertical = 40.dp, horizontal = 30.dp),
                color = colorScheme.primary,
                trackColor = colorScheme.onSurfaceVariant.copy(alpha = 0.12f),
            )
        }
    }
}

/**
 * Waits until the splash interstitial can be shown, or until it is certain it cannot.
 *
 * The caller caps the whole thing with [SplashAdTiming.MAX_TOTAL_WAIT_MS], so no step here needs a
 * timeout of its own; each simply waits for the thing it is waiting for. That is the point. The
 * chain a first launch has to walk is genuinely sequential -
 *
 * ```
 * billing answers ─┐
 * consent + SDK ───┼─> Remote Config says the placement is on ─> preload starts ─> ad arrives
 * ```
 *
 * - and slicing a fixed 2.5s off the front for Remote Config used to leave too little at the back,
 * so the splash gave up while the ad was still in flight. One shared budget spends the time
 * wherever the delay actually is.
 *
 * Just as important is what does *not* wait. Each early return below is a case where no ad can
 * arrive however long we stand here, and standing there anyway is pure cost to the user:
 *
 * - a pro user, who has paid for exactly this not to happen
 * - an offline device, where every request fails before it is made
 * - a placement the console has switched off
 */
private suspend fun prepareSplashAd(
    ads: ScreenAds,
    appFirebaseRemote: AppFirebaseRemote,
    network: NetworkConnectivityChecker,
) {
    // Billing first: it is usually the quickest to answer and it is the one answer that can rule
    // out everything downstream.
    if (!ads.awaitAdsAllowed()) return

    if (!network.hasActiveInternet()) return

    // A device that has fetched before can act on pass 1 immediately. A first-ever install's pass 1
    // is only the bundled defaults - off by design - so it waits for the fetch to settle.
    appFirebaseRemote.resolution.first { resolution ->
        resolution.isEnoughToDecide(appFirebaseRemote.hasEverActivatedRemoteConfig)
    }

    if (ads.styleFor(AdPlacement.SplashFullscreen).format == null) return

    // The preload cannot even begin until consent resolves and the SDK is up. On a cold first
    // launch this is by far the longest link - the UMP round trip measured over five seconds on a
    // slow connection - which is exactly why it must not be charged to a fixed ad-only timeout.
    ads.awaitReady()

    // Whatever is left of the budget belongs to the ad.
    while (!ads.isAvailable(AdPlacement.SplashFullscreen)) {
        delay(SplashAdTiming.AD_READY_POLL_INTERVAL_MS)
    }
}

fun goToLanguage(navController: NavHostController) {
    splashEnd = true
    navController.navigate(NavRoute.LanguageScreenRoute.route) {
        popUpTo(NavRoute.SplashScreenRoute.route) { inclusive = true }
    }
}

fun goToHome(navController: NavHostController) {
    splashEnd = true
    navController.navigate(NavRoute.DashboardScreenRoute.route) {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

fun goToOnboard(navController: NavHostController) {
    navController.navigate(NavRoute.OnboardScreenRoute.route) {
        popUpTo(NavRoute.LanguageScreenRoute.route) { inclusive = true }
    }
}

