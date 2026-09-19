package com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon

import coil.ImageLoader
import coil.decode.DataSource
import coil.fetch.DrawableResult
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.request.Options

class AppIconFetcher(
    private val model: AppIconModel,
    private val options: Options,
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        if (model.packageName.isBlank()) return null

        val packageManager = options.context.packageManager
        val icon = runCatching {
            packageManager.getApplicationInfo(model.packageName, 0).loadIcon(packageManager)
        }.getOrNull() ?: return null

        return DrawableResult(
            drawable = icon,
            isSampled = false,
            dataSource = DataSource.DISK,
        )
    }

    class Factory : Fetcher.Factory<AppIconModel> {
        override fun create(
            data: AppIconModel,
            options: Options,
            imageLoader: ImageLoader,
        ): Fetcher = AppIconFetcher(data, options)
    }
}
