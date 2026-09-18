package com.phone.cleaner.junk.remover.storage.boost.ui.screens.internetspeed.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LtrLayout
import com.phone.cleaner.junk.remover.storage.boost.util.SpeedDisplay

@Composable
internal fun SpeedDisplayText(
    display: SpeedDisplay,
    valueStyle: TextStyle,
    unitStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    LtrLayout {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = display.value,
                style = valueStyle,
            )
            if (display.unit.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = display.unit,
                    style = unitStyle,
                )
            }
        }
    }
}
