package com.example.alldoccompose.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.R

@Composable
fun AppCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 17.dp,
    cornerRadius: Dp = 5.dp,
    borderWidth: Dp = 1.5.dp,
    enabled: Boolean = true,
    checkedColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedColor: Color = MaterialTheme.colorScheme.outline,
    checkmarkColor: Color = Color.White,
) {
    val borderColor = if (checked) checkedColor else uncheckedColor

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                if (checked) checkedColor else Color.Transparent,
                RoundedCornerShape(cornerRadius)
            )
            .border(
                borderWidth,
                borderColor,
                RoundedCornerShape(cornerRadius)
            )
            .then(
                if (enabled) Modifier.bounceClick { onCheckedChange() } else Modifier,
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(checked) {
            Icon(
                painter = painterResource(R.drawable.ic_tick),
                contentDescription = null,
                tint = checkmarkColor,
            )
        }
    }
}