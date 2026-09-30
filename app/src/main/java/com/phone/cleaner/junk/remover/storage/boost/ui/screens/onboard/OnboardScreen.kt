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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.common.Constants
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardAdPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardBackdrop
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardBottomAction
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardContentPage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardPagerIndicator
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardSkipPill
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardSlideText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.data.buildOnboardPages
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardPageType
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.goToHome
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.goToStoragePermission
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SplashViewModel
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
    val context = LocalContext.current
    val currentPage = pagerState.currentPage
    val isLastPage = currentPage == pages.lastIndex
    val currentContent = pages.getOrNull(currentPage) as? OnboardPageType.Content
    val isAdPage = pages.getOrNull(currentPage) == OnboardPageType.Ad

    fun finishOnboarding() {
        scope.launch {
            splashViewModel.writeSplashStatus()
            if (StoragePermissionCompat.hasStorageAccess(context)) {
                goToHome(navController)
            } else {
                goToStoragePermission(navController)
            }
        }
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
            OnboardSkipPill(onSkip = ::finishOnboarding)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { page ->
                when (val pageType = pages[page]) {
                    is OnboardPageType.Content -> OnboardContentPage(
                        slide = pageType.slide,
                        pageOffset = {
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        },
                    )
                    OnboardPageType.Ad -> OnboardAdPage()
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            OnboardPagerIndicator(
                totalPages = pages.size,
                currentPage = currentPage,
            )
            Spacer(modifier = Modifier.height(24.dp))
            OnboardSlideText(slide = currentContent?.slide)
            Spacer(modifier = Modifier.height(28.dp))
            Box(modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 20.dp)) {
                OnboardBottomAction(
                    isAdPage = isAdPage,
                    isLastPage = isLastPage,
                    buttonText = if (isLastPage) {
                        stringResource(R.string.get_started)
                    } else {
                        stringResource(R.string.onboard_continue)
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
}
