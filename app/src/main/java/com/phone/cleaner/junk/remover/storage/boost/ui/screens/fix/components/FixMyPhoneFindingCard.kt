package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneConfidence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFinding
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.detailText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.label
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.titleText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.whyText
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GrayGeneric
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd

private val FindingShape = RoundedCornerShape(22.dp)
private val WhyShape = RoundedCornerShape(14.dp)
private const val CHEVRON_EXPANDED_DEGREES = 180f

@Composable
fun FixMyPhoneFindingCard(
    finding: FixMyPhoneFinding,
    modifier: Modifier = Modifier,
) {
    var showWhy by remember(finding.id) { mutableStateOf(false) }
    val detail = finding.detailText()
    val tint = finding.confidence.tint()
    val accent = fixAccentColor()
    val chevronRotation by animateFloatAsState(
        targetValue = if (showWhy) CHEVRON_EXPANDED_DEGREES else 0f,
        label = "whyChevron",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .tileCardSurface(FindingShape),
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 18.dp)
                .width(4.dp)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(tint),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, end = 18.dp, top = 16.dp, bottom = 14.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FindingPill(
                    text = finding.confidence.label(),
                    textColor = tint,
                    background = tint.copy(alpha = 0.12f),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                )
                if (detail != null) {
                    FindingPill(
                        text = detail,
                        textColor = MaterialTheme.colorScheme.onBackground,
                        background = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                    )
                }
            }

            Text(
                text = finding.titleText(),
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            Row(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .click { showWhy = !showWhy },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(if (showWhy) R.string.fix_why_hide else R.string.fix_why_show),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = accent,
                    ),
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_down),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronRotation),
                )
            }

            AnimatedVisibility(visible = showWhy) {
                Text(
                    text = finding.whyText(),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .clip(WhyShape)
                        .background(accent.copy(alpha = 0.07f))
                        .padding(12.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
private fun FindingPill(
    text: String,
    textColor: Color,
    background: Color,
    fontWeight: FontWeight,
    fontSize: TextUnit,
) {
    Text(
        text = text,
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = fontWeight,
            fontSize = fontSize,
            color = textColor,
        ),
    )
}

private fun FixMyPhoneConfidence.tint(): Color = when (this) {
    FixMyPhoneConfidence.HIGH -> Icon3DRoseEnd
    FixMyPhoneConfidence.POSSIBLE -> AppMainColor
    FixMyPhoneConfidence.INFO -> GrayGeneric
}
