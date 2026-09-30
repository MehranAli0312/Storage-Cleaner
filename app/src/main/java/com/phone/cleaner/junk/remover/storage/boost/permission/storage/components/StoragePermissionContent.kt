package com.phone.cleaner.junk.remover.storage.boost.permission.storage.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.storage.models.storageAccessBenefits
import com.phone.cleaner.junk.remover.storage.boost.permission.storage.models.storageAccessEndChip
import com.phone.cleaner.junk.remover.storage.boost.permission.storage.models.storageAccessHeroBadge
import com.phone.cleaner.junk.remover.storage.boost.permission.storage.models.storageAccessStartChip
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AccessBenefitsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AccessHero
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PrivacyNote
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardSkipPill

@Composable
fun StoragePermissionContent(
    onSkipClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val illustrationDescription = stringResource(R.string.storage_access_illustration_cd)
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardSkipPill(onSkip = onSkipClick)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.storage_access_greeting),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.storage_access_message),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )

            Spacer(modifier = Modifier.height(8.dp))

            AccessHero(
                mainIconRes = R.drawable.ic_hero_glyph_storage,
                mainPalette = Icon3DPalette.Teal,
                badge = storageAccessHeroBadge,
                startChip = storageAccessStartChip,
                endChip = storageAccessEndChip,
                modifier = Modifier.semantics { contentDescription = illustrationDescription },
            )

            Spacer(modifier = Modifier.height(16.dp))

            AccessBenefitsCard(benefits = storageAccessBenefits)

            Spacer(modifier = Modifier.height(8.dp))
        }

        PrivacyNote(
            text = stringResource(R.string.contact_access_privacy_note),
            modifier = Modifier.padding(vertical = 12.dp),
        )

        StorageContinueButton(
            onClick = onContinueClick,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        )
    }
}
