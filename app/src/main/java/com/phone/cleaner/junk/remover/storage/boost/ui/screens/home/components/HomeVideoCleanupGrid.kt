package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState

private const val TILES_PER_ROW = 2

private data class HomeVideoTile(
    @param:StringRes val titleRes: Int,
    val route: String,
    val cardState: HomeFeatureCardState,
)

@Composable
fun HomeVideoCleanupGrid(
    allVideosCardState: HomeFeatureCardState,
    duplicateVideoCardState: HomeFeatureCardState,
    screenRecordingCardState: HomeFeatureCardState,
    similarVideoCardState: HomeFeatureCardState,
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tiles = remember(
        allVideosCardState,
        duplicateVideoCardState,
        screenRecordingCardState,
        similarVideoCardState,
    ) {
        listOf(
            HomeVideoTile(
                titleRes = R.string.all_videos,
                route = NavRoute.AllVideosScreenRoute.route,
                cardState = allVideosCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.dup_videos,
                route = NavRoute.DuplicateVideoScreenRoute.route,
                cardState = duplicateVideoCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.screen_recordings,
                route = NavRoute.ScreenRecordingsScreenRoute.route,
                cardState = screenRecordingCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.similar_videos,
                route = NavRoute.SimilarVideoScreenRoute.route,
                cardState = similarVideoCardState,
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(HomeGridItemSpacing),
    ) {
        tiles.chunked(TILES_PER_ROW).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(HomeGridItemSpacing),
            ) {
                rowTiles.forEach { tile ->
                    HomeFeatureTile(
                        modifier = Modifier.weight(1f),
                        title = stringResource(tile.titleRes),
                        cardState = tile.cardState,
                        onClick = { onFeatureClick(tile.route) },
                    )
                }
            }
        }
    }
}
