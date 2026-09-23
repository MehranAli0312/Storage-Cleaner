package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.problemItemOf
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneUiState

@Composable
fun FixMyPhoneScanContent(
    state: FixMyPhoneUiState.Diagnosing,
    modifier: Modifier = Modifier,
) {
    val item = problemItemOf(state.problem)
    val accent = fixAccentColor()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(item.palette.end.copy(alpha = 0.1f))
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(item.palette.end, CircleShape),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(item.title),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = item.palette.end,
                ),
            )
        }

        FixMyPhoneScanner(
            item = item,
            progress = state.progress,
            modifier = Modifier.padding(top = 8.dp),
        )

        Text(
            text = stringResource(R.string.fix_scan_title),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Text(
            text = stringResource(R.string.fix_scan_subtitle),
            modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        Text(
            text = stringResource(R.string.fix_scan_progress, state.completedCount, state.checks.size),
            modifier = Modifier
                .padding(top = 14.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.1f))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = accent,
            ),
        )
        Spacer(Modifier.height(16.dp))
        FixMyPhoneCheckList(
            checks = state.checks,
            completedChecks = state.completedChecks,
        )
    }
}
