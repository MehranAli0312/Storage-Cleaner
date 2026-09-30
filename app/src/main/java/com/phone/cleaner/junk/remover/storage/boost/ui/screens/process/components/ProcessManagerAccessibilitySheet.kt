package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PrivacyNote
import com.phone.cleaner.junk.remover.storage.boost.ui.common.StatusHero
import com.phone.cleaner.junk.remover.storage.boost.ui.common.StatusTag
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models.ProcessPermissionSheetType
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.topRound

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProcessManagerAccessibilitySheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    type: ProcessPermissionSheetType = ProcessPermissionSheetType.ACCESSIBILITY,
    message: String = stringResource(R.string.accessibility_permission_message),
    privacyNote: String? = stringResource(R.string.accessibility_privacy_note),
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = topRound,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StatusHero(
                iconRes = type.iconRes,
                badgeIconRes = R.drawable.ic_hero_glyph_check,
                badgeBrush = BrandGradient.brush,
            )

            StatusTag(
                iconRes = type.iconRes,
                text = stringResource(type.labelRes),
                modifier = Modifier.padding(top = 12.dp),
            )

            Text(
                text = stringResource(R.string.permission_needed),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp),
            )

            ProcessAccessibilityStepsCard(
                steps = type.steps,
                modifier = Modifier.padding(top = 20.dp),
            )

            if (privacyNote != null) {
                PrivacyNote(
                    text = privacyNote,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }

            AppButton(
                text = stringResource(R.string.go_to_settings),
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                cornerRadius = 28.dp,
                verticalPadding = 16.dp,
            )
        }
    }
}
