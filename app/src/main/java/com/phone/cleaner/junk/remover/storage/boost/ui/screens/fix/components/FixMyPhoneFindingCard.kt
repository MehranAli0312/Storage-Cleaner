package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneConfidence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFinding
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.detailText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.label
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.titleText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.whyText
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Red

/**
 * What was found, and how far that goes.
 *
 * The confidence chip is the first thing on the card because it changes how everything under
 * it should be read, and the explanation behind "why am I seeing this?" is one tap away rather
 * than buried — a claim about someone's phone should always be able to show its working.
 */
@Composable
fun FixMyPhoneFindingCard(
    finding: FixMyPhoneFinding,
    modifier: Modifier = Modifier,
) {
    var showWhy by remember(finding.id) { mutableStateOf(false) }
    val detail = finding.detailText()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ConfidenceChip(finding.confidence)

                if (detail != null) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = finding.titleText(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(
                    if (showWhy) R.string.fix_why_hide else R.string.fix_why_show,
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.click { showWhy = !showWhy },
            )

            AnimatedVisibility(visible = showWhy) {
                Text(
                    text = finding.whyText(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                    ),
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

/**
 * The confidence, colour-coded.
 *
 * Only a measured cause gets the alarming colour; a proxy is tinted with the brand accent and
 * an explanation stays neutral, so the palette itself never overstates the finding.
 */
@Composable
private fun ConfidenceChip(confidence: FixMyPhoneConfidence) {
    val tint: Color = when (confidence) {
        FixMyPhoneConfidence.HIGH -> Red
        FixMyPhoneConfidence.POSSIBLE -> MaterialTheme.colorScheme.primary
        FixMyPhoneConfidence.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Text(
        text = confidence.label(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = tint,
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
