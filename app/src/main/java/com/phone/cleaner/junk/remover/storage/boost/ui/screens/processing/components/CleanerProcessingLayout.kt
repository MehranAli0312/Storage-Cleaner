package com.phone.cleaner.junk.remover.storage.boost.ui.screens.processing.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.CleaningOrb

@Composable
internal fun CleanerProcessingLayout(
    progress: Float,
    orbHeadline: String,
    orbCaption: String,
    title: String,
    subtitle: String,
    isFinished: Boolean,
    extraContent: @Composable ColumnScope.() -> Unit = {},
) {
    CleanerProcessingSurface(
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.junk_clean_caption).uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        Spacer(modifier = Modifier.height(30.dp))
        CleaningOrb(
            progress = progress,
            headline = orbHeadline,
            caption = orbCaption,
            isFinished = isFinished,
        )
        AnimatedContent(
            targetState = isFinished,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "processingTitle",
        ) { finished ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (finished) stringResource(R.string.junk_clean_done_title) else title,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    ),
                )
                Text(
                    text = if (finished) stringResource(R.string.junk_clean_done_subtitle) else subtitle,
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
        }
        extraContent()
    }
}
