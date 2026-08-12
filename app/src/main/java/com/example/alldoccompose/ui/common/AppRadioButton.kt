package com.example.alldoccompose.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom radio with full control over outer size, stroke width, and inner dot size.
 * Material3 [androidx.compose.material3.RadioButton] only exposes colors — not stroke/dot metrics.
 */
@Composable
fun AppRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    strokeWidth: Dp = 1.5.dp,
    innerDotSize: Dp = 9.dp,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    unselectedColor: Color = MaterialTheme.colorScheme.outline,
) {
    val ringColor = if (selected) selectedColor else unselectedColor

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(width = strokeWidth, color = ringColor, shape = CircleShape)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(innerDotSize)
                    .background(color = selectedColor, shape = CircleShape),
            )
        }
    }
}
