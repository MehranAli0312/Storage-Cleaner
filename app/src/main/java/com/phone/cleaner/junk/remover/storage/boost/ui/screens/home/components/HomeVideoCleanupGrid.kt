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
import androidx.compose.ui.unit.dp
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
                titleRes = R.string.home_tile_duplicates,
                route = NavRoute.DuplicateVideoScreenRoute.route,
                cardState = duplicateVideoCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.home_tile_recordings,
                route = NavRoute.ScreenRecordingsScreenRoute.route,
                cardState = screenRecordingCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.home_tile_similar,
                route = NavRoute.SimilarVideoScreenRoute.route,
                cardState = similarVideoCardState,
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tiles.chunked(TILES_PER_ROW).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                rowTiles.forEach { tile ->
                    HomeFeatureTile(
                        modifier = Modifier.weight(1f),
                        title = stringResource(tile.titleRes),
                        cardState = tile.cardState,
                        countSizeRes = R.string.home_tile_video_count_size,
                        onClick = { onFeatureClick(tile.route) },
                    )
                }
            }
        }
    }
}
