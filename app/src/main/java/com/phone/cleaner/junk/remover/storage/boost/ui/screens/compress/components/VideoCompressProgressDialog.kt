package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val COMPLETE_PERCENT = 100
private const val PROGRESS_ANIMATION_MS = 350
private const val COMPLETE_HOLD_MS = 450L
private val CANCEL_ICON_SIZE = 20.dp
private val CANCEL_ICON_PADDING = 12.dp

@Composable
fun VideoCompressProgressDialog(
    progress: Int,
    onCompleted: () -> Unit,
    onCancel: () -> Unit,
) {
    val animatedProgress = remember { Animatable(0f) }
    val currentOnCompleted by rememberUpdatedState(onCompleted)
    val displayedPercent = (animatedProgress.value * COMPLETE_PERCENT).roundToInt()
    val isComplete = displayedPercent >= COMPLETE_PERCENT

    LaunchedEffect(progress) {
        val target = progress.coerceIn(0, COMPLETE_PERCENT)
        animatedProgress.animateTo(
            targetValue = target / COMPLETE_PERCENT.toFloat(),
            animationSpec = tween(durationMillis = PROGRESS_ANIMATION_MS, easing = LinearEasing),
        )
        if (target == COMPLETE_PERCENT) {
            delay(COMPLETE_HOLD_MS)
            currentOnCompleted()
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LottieView(
                    animationRes = if (isComplete) R.raw.cleaner_success else R.raw.compress,
                    modifier = Modifier.size(80.dp),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(
                        if (isComplete) R.string.compression_complete else R.string.compressing_video
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(
                        if (isComplete) R.string.compression_ready_hint else R.string.compressing_video_hint
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
                    ),
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LinearProgressIndicator(
                        progress = { animatedProgress.value },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                    )

                    Text(
                        text = stringResource(R.string.percent_label, displayedPercent),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            if (!isComplete) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.close),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(CANCEL_ICON_PADDING)
                        .size(CANCEL_ICON_SIZE)
                        .bounceClick(onClick = onCancel),
                )
            }
        }
    }
}
