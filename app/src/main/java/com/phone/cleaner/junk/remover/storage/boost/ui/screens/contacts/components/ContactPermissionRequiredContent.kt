package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AccessBenefitsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AccessHero
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PrivacyNote
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.contactAccessBenefits
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.contactAccessEndChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.contactAccessHeroBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.contactAccessStartChip

@Composable
fun ContactPermissionRequiredContent(
    onAllowAccessClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val illustrationDescription = stringResource(R.string.contact_access_illustration_cd)
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AccessHero(
                mainIconRes = R.drawable.ic_contact_access_person,
                mainPalette = Icon3DPalette.Sky,
                badge = contactAccessHeroBadge,
                startChip = contactAccessStartChip,
                endChip = contactAccessEndChip,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .semantics { contentDescription = illustrationDescription },
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.contact_need_access_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.contact_need_access_message),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp),
            )

            Spacer(modifier = Modifier.height(20.dp))

            AccessBenefitsCard(benefits = contactAccessBenefits)

            Spacer(modifier = Modifier.height(8.dp))
        }

        PrivacyNote(
            text = stringResource(R.string.contact_access_privacy_note),
            modifier = Modifier.padding(vertical = 12.dp),
        )

        AppButton(
            text = stringResource(R.string.allow_access),
            onClick = onAllowAccessClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            cornerRadius = 28.dp,
            verticalPadding = 16.dp,
        )
    }
}
