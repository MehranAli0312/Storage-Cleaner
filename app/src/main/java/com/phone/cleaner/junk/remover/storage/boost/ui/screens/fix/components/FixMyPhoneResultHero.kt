package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneDiagnosis
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.problemItemOf
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixLuxuryGold

private val ResultHeroShape = RoundedCornerShape(28.dp)
private val StatShape = RoundedCornerShape(18.dp)

@Composable
fun FixMyPhoneResultHero(
    diagnosis: FixMyPhoneDiagnosis,
    modifier: Modifier = Modifier,
) {
    val item = problemItemOf(diagnosis.problem)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .fixHeroSurface(ResultHeroShape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = item.glyph,
                palette = item.palette,
                size = 64.dp,
                glyphFit = Icon3DGlyphFit.FullFace,
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                ReadyChip()
                Text(
                    text = stringResource(item.title),
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        color = Color.White,
                    ),
                )
            }
        }
        Text(
            text = stringResource(
                if (diagnosis.hasMeasuredCause) R.string.fix_result_measured else R.string.fix_result_unmeasured,
            ),
            modifier = Modifier.padding(top = 14.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = FixHeroMutedText,
            ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ResultStat(
                value = diagnosis.findings.size,
                label = stringResource(R.string.fix_result_findings),
                iconRes = R.drawable.ic_fix_stat_findings,
                modifier = Modifier.weight(1f),
            )
            ResultStat(
                value = diagnosis.plan.size,
                label = stringResource(R.string.fix_result_steps),
                iconRes = R.drawable.ic_fix_stat_steps,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ReadyChip() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(FixLuxuryGold.copy(alpha = 0.18f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_fix_sparkle),
            contentDescription = null,
            tint = FixLuxuryGold,
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = stringResource(R.string.fix_result_ready),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = FixLuxuryGold,
            ),
        )
    }
}

@Composable
private fun ResultStat(
    value: Int,
    label: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(StatShape)
            .background(Color.White.copy(alpha = 0.12f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = Color.White,
                ),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.75f),
                ),
            )
        }
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = FixLuxuryGold,
            modifier = Modifier
                .padding(top = 4.dp)
                .size(20.dp),
        )
    }
}
