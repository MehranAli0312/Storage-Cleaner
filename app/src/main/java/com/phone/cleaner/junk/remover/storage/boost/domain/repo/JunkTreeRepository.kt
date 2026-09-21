package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkTreeScan

interface JunkTreeRepository {
    fun scanJunkTree(): JunkTreeScan
}
