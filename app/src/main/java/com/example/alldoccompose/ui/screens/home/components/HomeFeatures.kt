package com.example.alldoccompose.ui.screens.home.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.home.models.HomeFeatureCardState

@Composable
fun HomeFeatures(
    modifier: Modifier = Modifier,
    title: String,
    cardState: HomeFeatureCardState,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val clickModifier = if (onClick != null) {
        Modifier.bounceClick(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .height(200.dp)
            .clip(shape)
            .then(clickModifier),
    ) {
        when (cardState) {
            HomeFeatureCardState.Loading -> HomeFeatureLoadingBackground()
            is HomeFeatureCardState.Empty -> HomeFeatureEmptyBackground(type = cardState.type)
            is HomeFeatureCardState.Ready -> HomeFeatureReadyBackground(
                thumbnailPath = cardState.thumbnailPath,
                iconRes = cardState.iconRes,
            )
        }

        HomeFeatureCardOverlay()

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                ),
            )

            when (cardState) {
                HomeFeatureCardState.Loading -> Unit
                is HomeFeatureCardState.Empty -> {
                    Text(
                        text = "0 GB",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 24.sp,
                        ),
                    )
                }

                is HomeFeatureCardState.Ready -> {
                    Text(
                        text = cardState.sizeLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            fontSize = 30.sp,
                        ),
                    )
                }
            }
        }
    }
}
