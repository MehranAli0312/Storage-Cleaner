package com.example.alldoccompose.ui.screens.settings

import android.annotation.SuppressLint
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.BuildConfig
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.settings.components.SettingDivider
import com.example.alldoccompose.ui.screens.settings.components.SettingGroupCard
import com.example.alldoccompose.ui.screens.settings.components.SettingItem
import com.example.alldoccompose.ui.screens.settings.components.SettingSectionLabel
import com.example.alldoccompose.ui.screens.settings.components.ThemeModeSelector
import com.example.alldoccompose.ui.screens.bottomSheet.ExitPopUp
import com.example.alldoccompose.ui.screens.dialog.RateUsDialog
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.ui.vm.ThemeViewModel
import com.example.alldoccompose.util.PRIVACY_POLICY
import com.example.alldoccompose.util.contact
import com.example.alldoccompose.util.getAppLink
import com.example.alldoccompose.util.shareApp
import com.example.common.showToast
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@SuppressLint("LocalContextResourcesRead")
@Composable
fun SettingScreen(
    navController: NavHostController,
    junkCleanerViewModel: JunkCleanerViewModel = koinViewModel(),
    themeViewModel: ThemeViewModel = koinInject(),
) {
    val context = LocalContext.current
    val activity = getActivity()
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val junkUiState by junkCleanerViewModel.uiState.collectAsStateWithLifecycle()
    val isDarkTheme = themeViewModel.isDarkTheme

    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(
            Intent.EXTRA_TEXT, context.shareApp().trimIndent()
        )
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, stringResource(R.string.app_name))

    val showExitDialog = rememberSaveable {
        mutableStateOf(false)
    }

    ExitPopUp(showExitDialog) {
        showExitDialog.value = false
        activity?.finishAffinity()
    }

    val rateUsDialog = rememberSaveable {
        mutableStateOf(false)
    }
    var rating by remember { mutableFloatStateOf(0f) }

    RateUsDialog(maxStars = 5, rating = rating, rateUsDialog, onRatingChanged = {
        rating = it
    }, onRatingCallback = {
        if (rating >= 4f) {
            val appLink = context.getAppLink()
            if (appLink.isNotEmpty()) {
                rateUsDialog.value = false
                uriHandler.openUri(appLink)
            }
        } else if (rating > 0f) {
            rateUsDialog.value = false
            context.contact()
        } else {
            context.showToast(context.resources.getString(R.string.please_rate))
        }
    })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppBar(
            text = stringResource(R.string.item_settings),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        navController.popBackStack()
                    },
                )
            },
            menuItems = {},
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {

            SettingSectionLabel(text = stringResource(R.string.settings_appearance))

            Spacer(Modifier.height(8.dp))

            SettingGroupCard {
                ThemeModeSelector(
                    isDarkTheme = isDarkTheme,
                    onThemeSelected = { dark -> themeViewModel.updateDarkTheme(dark) },
                )
            }

            Spacer(Modifier.height(18.dp))

            SettingSectionLabel(text = stringResource(R.string.settings_more))

            Spacer(Modifier.height(8.dp))

            SettingGroupCard {
                SettingItem(
                    iconRes = R.drawable.ic_language,
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_value),
                    showChevron = true,
                    onClick = {
                        navController.navigate(NavRoute.LanguageScreenRoute.route)
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.app_version,
                    title = stringResource(R.string.settings_app_version),
                    subtitle = BuildConfig.VERSION_NAME,
                    showChevron = false,
                    onClick = {},
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_rate_us,
                    title = stringResource(R.string.settings_rate_us),
                    subtitle = stringResource(R.string.settings_rate_us_desc),
                    showChevron = true,
                    onClick = {
                        rateUsDialog.value = true
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_privacy_policy,
                    title = stringResource(R.string.settings_privacy_policy),
                    subtitle = stringResource(R.string.settings_privacy_policy_desc),
                    showChevron = true,
                    onClick = {
                        if (PRIVACY_POLICY.isNotEmpty()) {
                            uriHandler.openUri(PRIVACY_POLICY)
                        }
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_share_app,
                    title = stringResource(R.string.settings_share_app),
                    subtitle = stringResource(R.string.settings_share_app_desc),
                    showChevron = true,
                    onClick = {
                        val shareApp = context.shareApp()
                        if (shareApp.isNotEmpty()) {
                            context.startActivity(shareIntent)
                        }
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_exit,
                    title = stringResource(R.string.settings_exit),
                    subtitle = stringResource(R.string.settings_exit_desc),
                    showChevron = true,
                    onClick = {
                        showExitDialog.value = true
                    },
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

