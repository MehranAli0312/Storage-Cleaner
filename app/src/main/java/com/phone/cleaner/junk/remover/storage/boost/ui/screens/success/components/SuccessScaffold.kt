package com.phone.cleaner.junk.remover.storage.boost.ui.screens.success.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.models.CleanerSuccessItem
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private const val HALO_ALPHA = 0.18f

@Composable
internal fun SuccessScaffold(
    nextItems: List<CleanerSuccessItem>,
    onLeave: () -> Unit,
    onNextItemClick: (CleanerSuccessItem) -> Unit,
    headerContent: LazyListScope.() -> Unit,
) {
    val halo = AppTheme.extendedColors.accentGreen.copy(alpha = HALO_ALPHA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(halo, Color.Transparent), endY = 1200f))
            .navigationBarsPadding(),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.back),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = 30.dp, start = 20.dp)
                .size(26.dp)
                .bounceClick { onLeave() },
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            headerContent()

            if (nextItems.isNotEmpty()) {
                item(key = "success_next_title") {
                    Text(
                        text = stringResource(R.string.success_next_title),
                        modifier = Modifier.padding(top = 6.dp),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                }
                item(key = "success_next") {
                    SuccessNextCard(items = nextItems, onItemClick = onNextItemClick)
                }
            }
        }

        AnimatedButton(horizontal = 16.dp, onClick = onLeave) {
            Text(
                text = stringResource(R.string.done),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                ),
            )
        }
    }
}
