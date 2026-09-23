package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.fixMyPhoneProblemItems

@Composable
fun FixMyPhoneProblemPicker(
    onSelect: (FixMyPhoneProblem) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "intro_hero") {
            FixMyPhoneIntroHero(modifier = Modifier.padding(bottom = 14.dp))
        }

        items(
            items = fixMyPhoneProblemItems,
            key = { it.problem.name },
            contentType = { "fix_problem" },
        ) { item ->
            FixMyPhoneProblemCard(item = item, onClick = { onSelect(item.problem) })
        }
    }
}
