package com.phone.cleaner.junk.remover.storage.boost.permission

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppRadioButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppSwitch

private val GuideScrimColor = Color.Black.copy(alpha = 0.75f)
private val GuideRowTextColor = Color.Black

@Composable
fun PermissionGuideOverlay(
    guide: PermissionGuide,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GuideScrimColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
        ) {
            Text(
                text = stringResource(guide.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                ),
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(guide.messageRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                ),
            )

            val numbered = guide.steps.size > 1
            guide.steps.forEachIndexed { index, step ->
                Spacer(modifier = Modifier.height(14.dp))
                PermissionGuideStepContent(
                    step = step,
                    stepNumber = if (numbered) index + 1 else null,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            AppButton(
                text = stringResource(R.string.permission_guide_ok),
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(),
                verticalPadding = 9.dp,
                horizontalPadding = 20.dp
            )
        }
    }
}

@Composable
private fun PermissionGuideStepContent(
    step: PermissionGuideStep,
    stepNumber: Int?,
) {
    val appName = stringResource(R.string.app_name)
    val instruction = when (step) {
        PermissionGuideStep.TurnOnApp ->
            stringResource(R.string.permission_guide_find_app, appName)

        PermissionGuideStep.FindAppInList ->
            stringResource(R.string.permission_guide_find_app_in_list, appName)

        PermissionGuideStep.TurnOnAppNotifications ->
            stringResource(R.string.permission_guide_turn_on_notifications, appName)

        PermissionGuideStep.OpenInstalledApps ->
            stringResource(R.string.permission_guide_open_installed_apps)

        PermissionGuideStep.SelectServiceAndTurnOn ->
            stringResource(R.string.permission_guide_select_service, appName)

        PermissionGuideStep.TurnOnService ->
            stringResource(R.string.permission_guide_turn_on_service, appName)

        is PermissionGuideStep.AllowInAppDetails ->
            stringResource(
                R.string.permission_guide_app_details,
                stringResource(step.permissionNameRes),
            )
    }

    Text(
        text = stepNumber?.let {
            stringResource(R.string.permission_guide_step, it, instruction)
        } ?: instruction,
        style = MaterialTheme.typography.labelSmall.copy(
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
        ),
    )

    Spacer(modifier = Modifier.height(12.dp))

    when (step) {
        PermissionGuideStep.TurnOnApp,
        PermissionGuideStep.FindAppInList,
        PermissionGuideStep.TurnOnAppNotifications -> PermissionGuideRow(
            label = appName,
            showAppIcon = true,
        ) {
            AppSwitch(checked = true, onCheckedChange = {})
        }

        PermissionGuideStep.OpenInstalledApps -> PermissionGuideRow(
            label = appName,
            showAppIcon = true,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_setting_chevron),
                contentDescription = null,
                tint = GuideRowTextColor,
                modifier = Modifier.size(18.dp),
            )
        }

        PermissionGuideStep.SelectServiceAndTurnOn,
        PermissionGuideStep.TurnOnService -> PermissionGuideRow(
            label = stringResource(R.string.permission_guide_use_app, appName),
            showAppIcon = false,
        ) {
            AppSwitch(checked = true, onCheckedChange = {})
        }

        is PermissionGuideStep.AllowInAppDetails -> PermissionGuideRow(
            label = stringResource(step.permissionNameRes),
            showAppIcon = false,
        ) {
            AppRadioButton(
                checked = true,
                onCheckedChange = {},
                enabled = false,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun PermissionGuideRow(
    label: String,
    showAppIcon: Boolean,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showAppIcon) {
            Image(
                painter = painterResource(R.drawable.app_icon),
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        }

        Text(
            text = label,
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium.copy(
                color = GuideRowTextColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            ),
            modifier = Modifier
                .weight(1f)
                .basicMarquee(),
        )

        trailing()
    }
}
