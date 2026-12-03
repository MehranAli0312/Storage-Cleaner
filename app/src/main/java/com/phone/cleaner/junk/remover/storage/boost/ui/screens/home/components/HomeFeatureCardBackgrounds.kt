package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PlaceHolder
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import kotlinx.coroutines.delay
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

private val BadgeSize = 16.dp
private val BadgePadding = 9.dp
private const val ScanSpinnerTimeoutMillis = 15_000L

internal fun getPlaceHolder(type: HomeFeatureEmptyType): Int = type.placeholderRes

@Composable
internal fun HomeFeatureLoadingBackground(type: HomeFeatureEmptyType) {
    var spinnerVisible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(ScanSpinnerTimeoutMillis.milliseconds)
        spinnerVisible = false
    }

    BoxCard(
        showProg = spinnerVisible,
        modifier = Modifier.fillMaxSize(),
    ) {
        PlaceHolder(getPlaceHolder(type))
    }
}

@Composable
internal fun HomeFeatureEmptyBackground(type: HomeFeatureEmptyType) {
    BoxCard(
        showProg = false,
        modifier = Modifier.fillMaxSize()

    ) {
        PlaceHolder(getPlaceHolder(type))
    }
}

@Composable
internal fun HomeFeatureBadgeBackground(
    type: HomeFeatureEmptyType,
    @DrawableRes badgeRes: Int,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        PlaceHolder(getPlaceHolder(type))

        Icon(
            painter = painterResource(badgeRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(BadgePadding)
                .size(BadgeSize),
        )
    }
}

@Composable
internal fun HomeFeatureReadyBackground(
    thumbnailPath: String?,
    iconRes: Int?,
) {
    BoxCard(
        showProg = false,
        modifier = Modifier.fillMaxSize()

    ) {
        if (thumbnailPath != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(File(thumbnailPath))
                    .crossfade(true).build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else if (iconRes != null) {
            PlaceHolder(iconRes)
        }
    }
}
