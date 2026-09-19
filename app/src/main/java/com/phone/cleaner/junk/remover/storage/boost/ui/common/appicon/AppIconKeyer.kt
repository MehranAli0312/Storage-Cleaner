package com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon

import coil.key.Keyer
import coil.request.Options

class AppIconKeyer : Keyer<AppIconModel> {

    override fun key(data: AppIconModel, options: Options): String = data.packageName
}
