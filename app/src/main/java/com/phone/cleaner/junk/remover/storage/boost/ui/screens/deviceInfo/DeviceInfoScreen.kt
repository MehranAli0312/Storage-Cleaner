package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.BatteryInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.CameraInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.DeviceInfoTabs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.DeviceSpecsTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.DisplayInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.NetworkInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components.ProcessorInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DeviceInfoViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

/**
 * Six views of the hardware the app is running on, every value read from the platform.
 *
 * Each tab is read the first time it is opened, and only the tab on screen keeps its live
 * readings running — nothing is sampled for a page nobody is looking at.
 */
@Composable
fun DeviceInfoScreen(
    navController: NavHostController,
    viewModel: DeviceInfoViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val tabs = DeviceInfoTab.ordered
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val selectedTab = pagerState.currentPage

    LaunchedEffect(selectedTab) {
        viewModel.selectTab(tabs[selectedTab])
    }

    // Brightness, screen timeout and the current network are all changed outside the app,
    // so what the tab shows can be stale by the time the user comes back to it.
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppTheme.extendedColors.mutedBackground)
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.tool_device_info),
            // The design runs one page colour behind the bar, the tabs and the content.
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        DeviceInfoTabs(
            tabs = tabs,
            selectedTab = selectedTab,
            onTabSelected = { index ->
                scope.launch { pagerState.animateScrollToPage(index) }
            },
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { page ->
            when (tabs[page]) {
                DeviceInfoTab.DEVICE -> DeviceSpecsTab(content = state.device)

                DeviceInfoTab.PROCESSOR -> ProcessorInfoTab(
                    content = state.processor,
                    load = state.processorLoad,
                )

                DeviceInfoTab.BATTERY -> BatteryInfoTab(content = state.battery)

                DeviceInfoTab.CAMERA -> CameraInfoTab(content = state.cameras)

                DeviceInfoTab.DISPLAY -> DisplayInfoTab(content = state.display)

                DeviceInfoTab.NETWORK -> NetworkInfoTab(
                    content = state.network,
                    throughput = state.networkThroughput,
                )
            }
        }
    }
}
