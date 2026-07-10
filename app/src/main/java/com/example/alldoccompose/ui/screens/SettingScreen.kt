package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppTheme

@Composable
fun SettingScreen(navController: NavHostController) {

    val splashColors = AppTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        splashColors.splashGradientTop,
                        splashColors.splashGradientBottom
                    )
                )
            )
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.item_settings),
            mContainerColor = Color.Transparent,
            navItem = {},
            menuItems = {
                LottieView(
                    animationRes = R.raw.pro_anim,
                    modifier = Modifier
                        .size(52.dp)
                        .bounceClick {
                            navController.navigate(NavRoute.UpgradeScreenRoute.route)
                        },
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            RemoveAdsBanner(
                onClick = { navController.navigate(NavRoute.UpgradeScreenRoute.route) },
            )

            Spacer(Modifier.height(18.dp))

            SettingSectionLabel(text = stringResource(R.string.settings_general))

            Spacer(Modifier.height(8.dp))

            SettingGroupCard {
                SettingItem(
                    iconRes = R.drawable.ic_add_widget,
                    title = stringResource(R.string.settings_add_widgets),
                    subtitle = stringResource(R.string.settings_add_widgets_desc),
                    showChevron = true,
                    onClick = {},
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_language,
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_value),
                    showChevron = true,
                    onClick = {},
                )
            }

            Spacer(Modifier.height(18.dp))

            SettingSectionLabel(text = stringResource(R.string.settings_more))

            Spacer(Modifier.height(8.dp))

            SettingGroupCard {
                SettingItem(
                    iconRes = R.drawable.app_version,
                    title = stringResource(R.string.settings_app_version),
                    subtitle = stringResource(R.string.settings_app_version_value),
                    showChevron = false,
                    onClick = {},
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_rate_us,
                    title = stringResource(R.string.settings_rate_us),
                    subtitle = stringResource(R.string.settings_rate_us_desc),
                    showChevron = true,
                    onClick = {},
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_privacy_policy,
                    title = stringResource(R.string.settings_privacy_policy),
                    subtitle = stringResource(R.string.settings_privacy_policy_desc),
                    showChevron = true,
                    onClick = {},
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_share_app,
                    title = stringResource(R.string.settings_share_app),
                    subtitle = stringResource(R.string.settings_share_app_desc),
                    showChevron = true,
                    onClick = {},
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_exit,
                    title = stringResource(R.string.settings_exit),
                    subtitle = stringResource(R.string.settings_exit_desc),
                    showChevron = true,
                    onClick = {},
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun RemoveAdsBanner(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(AppMainColor)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Image(
            painter = painterResource(R.drawable.ic_add_widget),
            contentDescription = null,
            modifier = Modifier.wrapContentSize(),
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_remove_ads),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
            )
            Text(
                text = stringResource(R.string.settings_remove_ads_desc),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.85f),
                ),
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_setting_chevron),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold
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
            .background(MaterialTheme.colorScheme.background),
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
                painter = painterResource(R.drawable.ic_setting_chevron),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                modifier = Modifier.wrapContentSize(),
            )
        }
    }
}
