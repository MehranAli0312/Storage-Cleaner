package com.example.alldoccompose.ui.screens.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.compress.components.CompressHighlightedSummary
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.util.toStorageSizeDisplay

@Composable
fun HomeJunkCard(
    totalSizeBytes: Long = 0L,
    onClick: () -> Unit,
) {
    val storageDisplay = totalSizeBytes.toStorageSizeDisplay()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            LottieView(
                animationRes = R.raw.rocket_loop,
                modifier = Modifier.size(100.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.scan_for_junk),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                )

                CompressHighlightedSummary(
                    text = stringResource(
                        R.string.reclaim,
                        storageDisplay.value,
                        storageDisplay.unit
                    ),
                    highlights = listOf(storageDisplay.value, storageDisplay.unit),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }

            Icon(
                painter = painterResource(R.drawable.ic_setting_chevron),
                contentDescription = null,
                tint = AppMainColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}