package com.example.alldoccompose.ui.common.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.ui.animation.staggeredEnter
import com.example.alldoccompose.ui.models.FeatureCardModel

@Composable
fun FeatureCardGrid(
    items: List<FeatureCardModel>,
    modifier: Modifier = Modifier,
    columns: Int = 2,
    onItemClick: (FeatureCardModel) -> Unit = {},
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(items) { index, item ->
            FeatureCard(
                item = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEnter(index = index),
                onClick = { onItemClick(item) },
            )
        }
    }
}
