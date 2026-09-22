package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GrayGeneric

@Composable
fun MediaEmptyHint(
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.no_media_found, ""),
    @DrawableRes imageRes: Int = R.drawable.no_data,
    title: String = stringResource(R.string.no_data),
    imageModifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = null,
                modifier = imageModifier,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(4.dp)
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = GrayGeneric
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun MediaCleanEmptyHint(
    modifier: Modifier = Modifier,
    message: String,
) {
    MediaEmptyHint(
        modifier = modifier,
        message = message,
        imageRes = R.drawable.happy_emoji,
        title = stringResource(R.string.looking_good),
        imageModifier = Modifier.size(120.dp),
    )
}
