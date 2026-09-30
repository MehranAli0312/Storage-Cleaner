package com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.StatusHero
import com.phone.cleaner.junk.remover.storage.boost.ui.common.StatusTag
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.topRound

private val OfflineBadgeBrush = Brush.linearGradient(
    colors = listOf(Icon3DPalette.Rose.start, Icon3DPalette.Rose.end),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoInternetBottomSheet(
    onDismissRequest: () -> Unit,
    onLaterClick: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = topRound,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StatusHero(
                iconRes = R.drawable.ic_fix_glyph_wifi,
                badgeIconRes = R.drawable.ic_hero_glyph_cross,
                badgeBrush = OfflineBadgeBrush,
                glyphFit = Icon3DGlyphFit.FullFace,
            )

            StatusTag(
                iconRes = R.drawable.ic_wifi_off_small,
                text = stringResource(R.string.status_offline),
                modifier = Modifier.padding(top = 12.dp),
            )

            Text(
                text = stringResource(R.string.no_network_connection),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )

            Text(
                text = stringResource(R.string.no_network_connection_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, start = 12.dp, end = 12.dp),
            )

            AppButton(
                text = stringResource(R.string.connect_to_internet),
                onClick = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                cornerRadius = 28.dp,
                verticalPadding = 16.dp,
            )

            Text(
                text = stringResource(R.string.later),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .bounceClick(onClick = onLaterClick)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            )
        }
    }
}
