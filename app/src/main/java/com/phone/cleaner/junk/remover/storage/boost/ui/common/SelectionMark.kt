package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val MarkSize = 22.dp

@Composable
fun SelectionMark(isSelected: Boolean, modifier: Modifier = Modifier) {
    SelectionMark(
        state = if (isSelected) ToggleableState.On else ToggleableState.Off,
        modifier = modifier,
    )
}

@Composable
fun SelectionMark(state: ToggleableState, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = {
            scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) togetherWith scaleOut()
        },
        label = "selectionMark",
    ) { target ->
        when (target) {
            ToggleableState.On -> FilledMark {
                Icon(
                    painter = painterResource(R.drawable.ic_check_mark),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }

            ToggleableState.Indeterminate -> FilledMark {
                Box(
                    modifier = Modifier
                        .size(width = 10.dp, height = 2.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White),
                )
            }

            ToggleableState.Off -> Box(
                modifier = Modifier
                    .size(MarkSize)
                    .border(1.8.dp, AppTheme.extendedColors.checkboxUnchecked, CircleShape),
            )
        }
    }
}

@Composable
private fun FilledMark(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(MarkSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
