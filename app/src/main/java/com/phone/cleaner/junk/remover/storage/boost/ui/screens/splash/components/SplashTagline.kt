package com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R

@Composable
internal fun SplashTagline(
    mutedColor: Color,
    accentColor: Color,
) {
    val taglineStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
    val words = listOf(
        stringResource(R.string.splash_tagline_boost),
        stringResource(R.string.splash_tagline_clean),
        stringResource(R.string.splash_tagline_protect),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        words.forEachIndexed { index, word ->
            if (index > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(accentColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = word,
                style = taglineStyle,
                color = mutedColor,
            )
        }
    }
}
