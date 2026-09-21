package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.JunkTreeScanner
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkTreeScan
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkTreeRepository

class JunkTreeRepositoryImpl(
    private val junkTreeScanner: JunkTreeScanner,
) : JunkTreeRepository {
    override fun scanJunkTree(): JunkTreeScan = junkTreeScanner.scan()
}
