package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.data

import android.content.Intent
import android.net.Uri

private const val PACKAGE_SCHEME = "package"

internal fun uninstallIntent(packageName: String): Intent =
    Intent(Intent.ACTION_DELETE, Uri.fromParts(PACKAGE_SCHEME, packageName, null))
