package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardAdPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardBottomAction
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardContentPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardPagerIndicator
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.data.buildOnboardPages
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardPageType
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.goToHome
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SplashViewModel
import com.example.common.Constants
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardScreen(
    navController: NavHostController,
    splashViewModel: SplashViewModel = koinViewModel(),
) {
    val pages = remember {
        buildOnboardPages(Constants.SHOW_ONBOARD_AD_PAGE)
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == pages.lastIndex
    val isAdPage = pages.getOrNull(currentPage) == OnboardPageType.Ad

    /**
     * Onboarding hands straight over to Home.
     *
     * The notification permission is deliberately *not* asked for here. Onboarding runs once
     * and only for a first install, so an ask placed here never reaches anyone who already
     * had the app — and on a build where onboarding is skipped it never reaches anyone at
     * all. The dashboard asks instead, which every user passes through.
     */
    fun finishOnboarding() {
        splashViewModel.writeSplashStatus()
        goToHome(navController)
    }

    BackHandler {
        if (currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(currentPage - 1) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.skip),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = AppMainColor,
                    textDecoration = TextDecoration.Underline,
                ),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .bounceClick { finishOnboarding() }
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            userScrollEnabled = true,
        ) { page ->
            when (pages[page]) {
                OnboardPageType.Content -> OnboardContentPage()
                OnboardPageType.Ad -> OnboardAdPage()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OnboardPagerIndicator(
                totalPages = pages.size,
                currentPage = currentPage,
            )
            OnboardBottomAction(
                isAdPage = isAdPage,
                isLastPage = isLastPage,
                buttonText = if (isLastPage) {
                    stringResource(R.string.get_started)
                } else {
                    stringResource(R.string.next)
                },
                onFinish = ::finishOnboarding,
                onNext = {
                    scope.launch {
                        pagerState.animateScrollToPage(currentPage + 1)
                    }
                },
            )
        }
    }
}

