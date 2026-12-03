package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardBackdrop
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardBottomAction
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardContentPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardProgressIndicator
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardSlideText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.data.buildOnboardPages
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.goToHome
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SplashViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardScreen(
    navController: NavHostController,
    splashViewModel: SplashViewModel = koinViewModel(),
) {
    val pages = remember {
        buildOnboardPages()
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == pages.lastIndex
    val currentContent = pages.getOrNull(currentPage)
    var currentPageProgress by remember { mutableFloatStateOf(0f) }
    var navigationInProgress by remember { mutableStateOf(false) }
    var finishRequested by remember { mutableStateOf(false) }

    fun finishOnboarding() {
        if (finishRequested) return
        finishRequested = true
        scope.launch {
            splashViewModel.writeSplashStatus()
            goToHome(navController)
        }
    }

    fun advanceOnboarding() {
        if (navigationInProgress) return
        if (isLastPage) {
            finishOnboarding()
            return
        }
        navigationInProgress = true
        scope.launch {
            pagerState.animateScrollToPage(currentPage + 1)
            navigationInProgress = false
        }
    }

    LaunchedEffect(currentPage) {
        currentPageProgress = 0f
    }

    BackHandler {
        if (currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        OnboardBackdrop(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OnboardProgressIndicator(
                totalPages = pages.size,
                currentPage = currentPage,
                currentPageProgress = currentPageProgress,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            )
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = false,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { page ->
                OnboardContentPage(
                    slide = pages[page],
                    isActive = currentPage == page && !navigationInProgress,
                    onProgressChanged = { progress ->
                        if (currentPage == page) currentPageProgress = progress
                    },
                    onAnimationComplete = ::advanceOnboarding,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            OnboardSlideText(slide = currentContent)
            Spacer(modifier = Modifier.height(28.dp))
            Box(modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 20.dp)) {
                OnboardBottomAction(
                    isLastPage = isLastPage,
                    buttonText = if (isLastPage) {
                        stringResource(R.string.get_started)
                    } else {
                        stringResource(R.string.onboard_continue)
                    },
                    onFinish = ::finishOnboarding,
                    onNext = ::advanceOnboarding,
                )
            }
        }
    }
}
