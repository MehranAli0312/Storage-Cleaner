package com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import coil.size.Size
import com.phone.cleaner.junk.remover.storage.boost.R

@Composable
fun AppIcon(
    packageName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    @DrawableRes fallbackRes: Int = R.drawable.ic_junk_installed_apk,
) {
    val context = LocalContext.current
    val request = remember(packageName) {
        ImageRequest.Builder(context)
            .data(AppIconModel(packageName))
            .size(Size.ORIGINAL)
            .crossfade(false)
            .build()
    }
    val painter = rememberAsyncImagePainter(model = request)

    if (painter.state is AsyncImagePainter.State.Success) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = modifier,
        )
    } else {
        Icon(
            painter = painterResource(fallbackRes),
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.primary,
            modifier = modifier,
        )
    }
}
