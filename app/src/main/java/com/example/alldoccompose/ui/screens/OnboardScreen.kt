package com.example.alldoccompose.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppButton
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.common.Constants
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

private enum class OnboardPageType {
    Content,
    Ad,
}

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
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(pages.size) { index ->
                    val selected = index == currentPage
                    Box(
                        modifier = Modifier
                            .size(if (selected) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) AppMainColor
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!isAdPage) {
                AppButton(
                    text = if (isLastPage) {
                        stringResource(R.string.get_started)
                    } else {
                        stringResource(R.string.next)
                    },
                    onClick = {
                        if (isLastPage) {
                            finishOnboarding()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AppMainColor,
                    cornerRadius = 14.dp,
                )
            } else {
                // Keep bottom spacing so dots don't jump when ad page hides the button
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

private fun buildOnboardPages(showAdPage: Boolean): List<OnboardPageType> {
    return if (showAdPage) {
        listOf(
            OnboardPageType.Content,
            OnboardPageType.Content,
            OnboardPageType.Ad,
            OnboardPageType.Content,
        )
    } else {
        listOf(
            OnboardPageType.Content,
            OnboardPageType.Content,
            OnboardPageType.Content,
        )
    }
}

@Composable
private fun OnboardContentPage() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
        )
    }
}

@Composable
private fun OnboardAdPage() {
    // Reserved for full-screen native ad; intentionally empty for now.
    Box(modifier = Modifier.fillMaxSize())
}
