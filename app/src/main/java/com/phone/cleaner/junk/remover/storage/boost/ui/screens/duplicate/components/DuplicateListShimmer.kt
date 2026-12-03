package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private const val SKELETON_CARD_COUNT = 3
private const val SKELETON_THUMB_COUNT = 3
private const val SKELETON_COPY_ROW_COUNT = 2
private const val HERO_BLOCK_ALPHA = 0.22f
private const val HERO_CAPTION_ALPHA = 0.85f

@Composable
internal fun DuplicateListShimmer(
    cardSkeleton: @Composable (Shimmer) -> Unit,
    modifier: Modifier = Modifier,
    gradient: List<Color>? = null,
) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        userScrollEnabled = false,
    ) {
        if (gradient != null) {
            item(key = "hero") { HeroSkeleton(gradient = gradient, shimmer = shimmer) }
        }
        item(key = "smart") { SmartSelectSkeleton(shimmer = shimmer) }
        items(count = SKELETON_CARD_COUNT, key = { "card_$it" }) { cardSkeleton(shimmer) }
    }
}

@Composable
private fun HeroSkeleton(gradient: List<Color>, shimmer: Shimmer) {
    val block = Color.White.copy(alpha = HERO_BLOCK_ALPHA)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(gradient))
            .padding(horizontal = 18.dp, vertical = 20.dp),
    ) {
        Text(
            text = stringResource(R.string.media_group_scanning),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = HERO_CAPTION_ALPHA),
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Spacer(
            modifier = Modifier
                .size(width = 128.dp, height = 30.dp)
                .shimmer(shimmer)
                .clip(RoundedCornerShape(10.dp))
                .background(block),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Spacer(
            modifier = Modifier
                .size(width = 170.dp, height = 12.dp)
                .shimmer(shimmer)
                .clip(RoundedCornerShape(6.dp))
                .background(block),
        )
    }
}

@Composable
private fun SmartSelectSkeleton(shimmer: Shimmer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(18.dp))
            .padding(16.dp)
            .shimmer(shimmer),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShimmerBlock(modifier = Modifier.size(36.dp), corner = 18.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ShimmerBlock(modifier = Modifier.fillMaxWidth(0.7f).height(13.dp))
            ShimmerBlock(modifier = Modifier.fillMaxWidth(0.5f).height(10.dp))
        }
        ShimmerBlock(modifier = Modifier.size(width = 38.dp, height = 22.dp), corner = 11.dp)
    }
}

@Composable
internal fun MediaCardSkeleton(shimmer: Shimmer) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(22.dp))
            .padding(16.dp)
            .shimmer(shimmer),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBlock(modifier = Modifier.width(130.dp).height(14.dp))
                ShimmerBlock(modifier = Modifier.width(90.dp).height(10.dp))
            }
            ShimmerBlock(modifier = Modifier.size(width = 86.dp, height = 32.dp), corner = 16.dp)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShimmerBlock(modifier = Modifier.size(width = 142.dp, height = 114.dp), corner = 18.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ShimmerBlock(modifier = Modifier.fillMaxWidth(0.6f).height(10.dp))
                ShimmerBlock(modifier = Modifier.fillMaxWidth(0.9f).height(13.dp))
                ShimmerBlock(modifier = Modifier.fillMaxWidth(0.7f).height(10.dp))
                ShimmerBlock(modifier = Modifier.fillMaxWidth(0.75f).height(22.dp), corner = 8.dp)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(SKELETON_THUMB_COUNT) { ShimmerBlock(modifier = Modifier.size(56.dp), corner = 14.dp) }
        }
    }
}

@Composable
internal fun CopyCardSkeleton(shimmer: Shimmer) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(22.dp))
            .padding(16.dp)
            .shimmer(shimmer),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShimmerBlock(modifier = Modifier.size(44.dp), corner = 14.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ShimmerBlock(modifier = Modifier.width(150.dp).height(14.dp))
                ShimmerBlock(modifier = Modifier.width(96.dp).height(10.dp))
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        repeat(SKELETON_COPY_ROW_COUNT) {
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBlock(modifier = Modifier.size(30.dp), corner = 15.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    ShimmerBlock(modifier = Modifier.fillMaxWidth(0.5f).height(12.dp))
                    ShimmerBlock(modifier = Modifier.fillMaxWidth(0.35f).height(10.dp))
                }
                ShimmerBlock(modifier = Modifier.size(20.dp), corner = 10.dp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ShimmerBlock(modifier = Modifier.width(90.dp).height(18.dp))
            Spacer(modifier = Modifier.weight(1f))
            ShimmerBlock(modifier = Modifier.size(width = 86.dp, height = 32.dp), corner = 16.dp)
        }
    }
}
