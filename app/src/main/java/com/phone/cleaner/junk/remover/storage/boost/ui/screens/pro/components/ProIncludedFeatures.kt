package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AccessBenefitsCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.models.proIncludedFeatures

@Composable
internal fun ProIncludedFeatures(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SectionTitle(title = stringResource(R.string.pro_whats_included))
        AccessBenefitsCard(benefits = proIncludedFeatures)
    }
}
