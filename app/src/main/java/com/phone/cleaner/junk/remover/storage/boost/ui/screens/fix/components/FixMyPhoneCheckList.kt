package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneCheck
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.glyphRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.labelRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.palette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green

private val CheckListShape = RoundedCornerShape(24.dp)
private val CheckIconSize = 36.dp
private val CheckIconSpacing = 12.dp
private val CheckHorizontalPadding = 14.dp

@Composable
fun FixMyPhoneCheckList(
    checks: List<FixMyPhoneCheck>,
    completedChecks: Set<FixMyPhoneCheck>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CheckListShape)
            .padding(vertical = 4.dp),
    ) {
        checks.forEachIndexed { index, check ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        start = CheckHorizontalPadding + CheckIconSize + CheckIconSpacing,
                        end = CheckHorizontalPadding,
                    ),
                    thickness = 1.dp,
                    color = AppTheme.extendedColors.stroke,
                )
            }
            CheckRow(check = check, isDone = check in completedChecks)
        }
    }
}

@Composable
private fun CheckRow(check: FixMyPhoneCheck, isDone: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CheckHorizontalPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = check.glyphRes,
            palette = check.palette,
            size = CheckIconSize,
            glyphFit = Icon3DGlyphFit.FullFace,
        )
        Spacer(Modifier.width(CheckIconSpacing))
        Text(
            text = stringResource(check.labelRes),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = if (isDone) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            ),
        )
        Spacer(Modifier.width(8.dp))
        AnimatedContent(
            targetState = isDone,
            transitionSpec = { (fadeIn() + scaleIn()) togetherWith fadeOut() },
            label = "checkStatus",
        ) { done ->
            if (done) DoneBadge() else RunningIndicator()
        }
    }
}

@Composable
private fun DoneBadge() {
    Box(
        modifier = Modifier
            .size(26.dp)
            .background(Green, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check_mark),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun RunningIndicator() {
    Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = AppMainColor,
            trackColor = AppTheme.extendedColors.stroke,
            strokeWidth = 3.dp,
        )
    }
}
