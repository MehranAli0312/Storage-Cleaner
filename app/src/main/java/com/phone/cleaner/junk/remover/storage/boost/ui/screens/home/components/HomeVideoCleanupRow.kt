package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeVideoCardAccent

private const val TILES_PER_ROW = 2

private data class HomeVideoTile(
    @param:StringRes val titleRes: Int,
    val route: String,
    val accent: HomeVideoCardAccent,
    val cardState: HomeFeatureCardState,
)

@Composable
fun HomeVideoCleanupRow(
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
                accent = HomeVideoCardAccent.Primary,
                cardState = allVideosCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.home_tile_duplicates,
                route = NavRoute.DuplicateVideoScreenRoute.route,
                accent = HomeVideoCardAccent.Secondary,
                cardState = duplicateVideoCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.home_tile_recordings,
                route = NavRoute.ScreenRecordingsScreenRoute.route,
                accent = HomeVideoCardAccent.Tertiary,
                cardState = screenRecordingCardState,
            ),
            HomeVideoTile(
                titleRes = R.string.home_tile_similar,
                route = NavRoute.SimilarVideoScreenRoute.route,
                accent = HomeVideoCardAccent.Quaternary,
                cardState = similarVideoCardState,
            ),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tiles.chunked(TILES_PER_ROW).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowTiles.forEach { tile ->
                    HomeVideoCard(
                        modifier = Modifier.weight(1f),
                        title = stringResource(tile.titleRes),
                        cardState = tile.cardState,
                        accent = tile.accent,
                        onClick = { onFeatureClick(tile.route) },
                    )
                }

                repeat(TILES_PER_ROW - rowTiles.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
