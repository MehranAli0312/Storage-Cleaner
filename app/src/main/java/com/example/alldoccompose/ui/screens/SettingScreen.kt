package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.BuildConfig
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.models.widgetItems
import com.example.alldoccompose.ui.screens.bottomSheet.ExitPopUp
import com.example.alldoccompose.ui.screens.components.WidgetCard
import com.example.alldoccompose.ui.screens.dialog.RateUsDialog
import com.example.alldoccompose.ui.theme.brandGradientBackground
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.ui.vm.ThemeViewModel
import com.example.alldoccompose.util.PRIVACY_POLICY
import com.example.alldoccompose.util.contact
import com.example.alldoccompose.util.getAppLink
import com.example.alldoccompose.util.shareApp
import com.example.alldoccompose.widget.WidgetPinHelper
import com.example.common.showToast
import kotlinx.coroutines.launch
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
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.item_settings),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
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

            SettingSectionLabel(text = stringResource(R.string.settings_add_widgets))

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                widgetItems.forEach { item ->
                    WidgetCard(
                        item = item,
                        onActionClick = {
                            when (item.id) {
                                "phone_cleaner" -> {
                                    scope.launch {
                                        when (
                                            WidgetPinHelper.handlePhoneCleanerWidgetPin(
                                                context = context,
                                                junkSizeBytes = junkUiState.totalSelectedSizeBytes,
                                            )
                                        ) {
                                            WidgetPinHelper.PinResult.PinRequested,
                                            WidgetPinHelper.PinResult.AlreadyPinned,
                                            WidgetPinHelper.PinResult.NotSupported -> Unit
                                        }
                                    }
                                }
                            }
                        },
                    )
                }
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

@Composable
private fun ThemeModeSelector(
    isDarkTheme: Boolean,
    onThemeSelected: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_theme),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.surface,
            ),
        )
        Text(
            text = stringResource(R.string.settings_theme_desc),
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                fontSize = 11.sp,
            ),
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ThemeOptionChip(
                label = stringResource(R.string.light_theme),
                selected = !isDarkTheme,
                onClick = { onThemeSelected(false) },
                modifier = Modifier.weight(1f),
            )
            ThemeOptionChip(
                label = stringResource(R.string.dark_theme),
                selected = isDarkTheme,
                onClick = { onThemeSelected(true) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val background = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.background
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    }

    Text(
        text = label,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 14.sp,
            color = contentColor,
        ),
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .bounceClick(onClick = onClick)
            .padding(vertical = 12.dp),
    )
}

@Composable
private fun RemoveAdsBanner(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .clip(RoundedCornerShape(15.dp))
            .brandGradientBackground(RoundedCornerShape(15.dp))
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LottieView(
            animationRes = R.raw.diamond, modifier = Modifier.size(60.dp)
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_remove_ads),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
            )
            Text(
                text = stringResource(R.string.settings_remove_ads_desc),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                ),
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun SettingGroupCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
    ) {
        content()
    }
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
        thickness = 0.8.dp,
    )
}

@Composable
private fun SettingItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    showChevron: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.wrapContentSize(),
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.surface,
                ),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                ),
            )
        }

        if (showChevron) {
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                modifier = Modifier.wrapContentSize(),
            )
        }
    }
}
