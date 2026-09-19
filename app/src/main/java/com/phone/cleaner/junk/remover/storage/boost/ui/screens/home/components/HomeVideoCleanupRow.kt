package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeVideoCardAccent

@Composable
fun HomeVideoCleanupRow(
    allVideosCardState: HomeFeatureCardState,
    duplicateVideoCardState: HomeFeatureCardState,
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        HomeVideoCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.all_videos),
            cardState = allVideosCardState,
            accent = HomeVideoCardAccent.Primary,
            onClick = { onFeatureClick(NavRoute.AllVideosScreenRoute.route) },
        )

        Spacer(modifier = Modifier.width(8.dp))

        HomeVideoCard(
            modifier = Modifier.weight(1f),
            title = stringResource(R.string.home_tile_duplicates),
            cardState = duplicateVideoCardState,
            accent = HomeVideoCardAccent.Secondary,
            onClick = { onFeatureClick(NavRoute.DuplicateVideoScreenRoute.route) },
        )
    }
}
