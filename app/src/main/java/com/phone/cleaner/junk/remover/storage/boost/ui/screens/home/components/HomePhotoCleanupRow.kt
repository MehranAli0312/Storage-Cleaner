package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState

private data class HomePhotoTile(
    @param:StringRes val titleRes: Int,
    val route: String,
    val cardState: HomeFeatureCardState,
)

@Composable
fun HomePhotoCleanupRow(
    similarCardState: HomeFeatureCardState,
    duplicatePhotoCardState: HomeFeatureCardState,
    screenshotCardState: HomeFeatureCardState,
    trashCardState: HomeFeatureCardState,
    blurCardState: HomeFeatureCardState,
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tiles = remember(
        similarCardState,
        duplicatePhotoCardState,
        screenshotCardState,
        trashCardState,
        blurCardState,
    ) {
        listOf(
            HomePhotoTile(
                titleRes = R.string.home_tile_similar,
                route = NavRoute.SimilarPhotoScreenRoute.route,
                cardState = similarCardState,
            ),
            HomePhotoTile(
                titleRes = R.string.home_tile_duplicates,
                route = NavRoute.DuplicatePhotoScreenRoute.route,
                cardState = duplicatePhotoCardState,
            ),
            HomePhotoTile(
                titleRes = R.string.screenshot,
                route = NavRoute.ScreenshotPhotosScreenRoute.route,
                cardState = screenshotCardState,
            ),
            HomePhotoTile(
                titleRes = R.string.home_tile_trash,
                route = NavRoute.TrashPhotosScreenRoute.route,
                cardState = trashCardState,
            ),
            HomePhotoTile(
                titleRes = R.string.home_tile_blur,
                route = NavRoute.BlurPhotosScreenRoute.route,
                cardState = blurCardState,
            ),
        )
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(
            items = tiles,
            key = { it.route },
            contentType = { "home_photo_tile" },
        ) { tile ->
            HomeFeatureTile(
                title = stringResource(tile.titleRes),
                cardState = tile.cardState,
                onClick = { onFeatureClick(tile.route) },
            )
        }
    }
}
