package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup

@Composable
fun JunkSectionHeader(
    group: JunkCategoryGroup,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = stringResource(group.titleRes),
        textAlign = TextAlign.Start,
        style = MaterialTheme.typography.labelLarge.copy(
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        ),
    )
}
