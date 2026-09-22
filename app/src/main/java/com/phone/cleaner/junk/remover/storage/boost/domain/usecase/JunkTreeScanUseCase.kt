package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkTreeScan
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkTreeRepository

class JunkTreeScanUseCase(
    private val junkTreeRepository: JunkTreeRepository,
) {
    suspend fun scanJunkTree(): JunkTreeScan = junkTreeRepository.scanJunkTree()

    fun invalidate() = junkTreeRepository.invalidate()
}
