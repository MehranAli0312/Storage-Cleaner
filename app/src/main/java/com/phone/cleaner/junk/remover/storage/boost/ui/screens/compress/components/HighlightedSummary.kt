package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor

@Composable
fun HighlightedSummary(
    text: String,
    highlights: List<String>,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
) {
    Text(
        text = remember(text, highlights) {
            buildAnnotatedString {
                append(text)
                var searchFrom = 0
                highlights.forEach { highlight ->
                    if (highlight.isEmpty()) return@forEach
                    val start = text.indexOf(highlight, searchFrom)
                    if (start >= 0) {
                        val end = start + highlight.length
                        addStyle(
                            style = SpanStyle(
                                color = AppSecondaryColor,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            start = start,
                            end = end,
                        )
                        searchFrom = end
                    }
                }
            }
        },
        style = MaterialTheme.typography.titleSmall.copy(
            color = MaterialTheme.colorScheme.onBackground,
        ),
        textAlign = textAlign,
        modifier = modifier,
    )
}
