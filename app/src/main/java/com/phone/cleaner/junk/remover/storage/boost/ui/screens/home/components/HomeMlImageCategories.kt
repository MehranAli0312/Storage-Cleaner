package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SortByAiCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PlaceHolder
import com.phone.cleaner.junk.remover.storage.boost.util.states.SortByAiUiState

@Composable
fun HomeMlImageCategories(
    uiState: SortByAiUiState,
    onCategoryClick: (SortByAiCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    HomeSection(
        modifier = modifier,
        title = stringResource(R.string.home_section_categories),
        subtitle = stringResource(R.string.home_section_categories_desc),
    ) {
        when (uiState) {
            is SortByAiUiState.Idle,
            is SortByAiUiState.Loading -> {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 4.dp),
                ) {
                    items(5) {
                        HomeMlPlaceholder()
                    }
                }
            }

            is SortByAiUiState.PermissionRequired,
            is SortByAiUiState.Error -> Unit

            is SortByAiUiState.Content -> {
                if (uiState.categories.isEmpty()) {
                    BoxCard(
                        showProg = false,
                        modifier = Modifier
                            .width(120.dp)
                            .height(140.dp).clip(RoundedCornerShape(12.dp))
                    ) {
                        PlaceHolder(R.drawable.place_image)
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(end = 4.dp),
                    ) {
                        items(
                            items = uiState.categories,
                            key = { it.id },
                        ) { category ->
                            HomeImageCategoryCard(
                                category = category,
                                onClick = { onCategoryClick(category) },
                            )
                        }
                    }
                }
            }
        }
    }
}
