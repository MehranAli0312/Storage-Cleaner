package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem

/**
 * The shape every Device Info tab shares: something to look at, then the values.
 *
 * The header differs per tab — artwork, a gauge, a live chart — but the spacing around it
 * and the card below do not, so each tab supplies only its own header and rows.
 */
@Composable
internal fun DeviceInfoTabContent(
    rows: List<DeviceInfoRowItem>,
    modifier: Modifier = Modifier,
    header: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))

        header()

        Spacer(Modifier.height(32.dp))

        DeviceInfoCard(
            rows = rows,
            modifier = Modifier.padding(horizontal = 10.dp),
        )

        Spacer(Modifier.height(24.dp))
    }
}
