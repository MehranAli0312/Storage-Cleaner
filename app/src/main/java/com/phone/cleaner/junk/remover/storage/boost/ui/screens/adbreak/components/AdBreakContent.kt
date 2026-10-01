package com.phone.cleaner.junk.remover.storage.boost.ui.screens.adbreak.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import java.util.concurrent.TimeUnit

private const val COUNTDOWN_SECONDS = 3
private val CountdownDurationNanos = TimeUnit.SECONDS.toNanos(COUNTDOWN_SECONDS.toLong())
private const val TOP_SPACE_WEIGHT = 4f
private const val BOTTOM_SPACE_WEIGHT = 5f
private val ScreenHorizontalPadding = 24.dp
private val ScreenBottomPadding = 48.dp
private val RemoveAdsButtonHeight = 52.dp
private val RemoveAdsButtonCornerRadius = 16.dp
private val RemoveAdsIconSize = 22.dp

@Composable
fun AdBreakContent(
    onCountdownFinished: () -> Unit,
    onRemoveAdsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnCountdownFinished by rememberUpdatedState(onCountdownFinished)
    var progress by remember { mutableFloatStateOf(0f) }
    val secondsLeft by remember {
        derivedStateOf {
            (COUNTDOWN_SECONDS - (progress * COUNTDOWN_SECONDS).toInt())
                .coerceIn(1, COUNTDOWN_SECONDS)
        }
    }

    LaunchedEffect(Unit) {
        val startedAtNanos = withFrameNanos { frameTimeNanos -> frameTimeNanos }
        while (progress < 1f) {
            val elapsedNanos = withFrameNanos { frameTimeNanos -> frameTimeNanos } - startedAtNanos
            progress = (elapsedNanos.toFloat() / CountdownDurationNanos).coerceIn(0f, 1f)
        }
        currentOnCountdownFinished()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = ScreenHorizontalPadding)
            .padding(bottom = ScreenBottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.weight(TOP_SPACE_WEIGHT))

        AdCountdownRing(
            progress = { progress },
            secondsLeft = secondsLeft,
        )

        Text(
            text = stringResource(R.string.ad_break_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 40.dp),
        )

        Text(
            text = stringResource(R.string.ad_break_message),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )

        Spacer(modifier = Modifier.weight(BOTTOM_SPACE_WEIGHT))

        Text(
            text = stringResource(R.string.ad_break_premium_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        AppButton(
            text = stringResource(R.string.pro_feature_remove_ads),
            onClick = onRemoveAdsClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(RemoveAdsButtonHeight),
            iconRes = R.drawable.ic_pro_glyph_crown,
            cornerRadius = RemoveAdsButtonCornerRadius,
            iconSize = RemoveAdsIconSize,
            textStyle = MaterialTheme.typography.titleMedium,
        )
    }
}
