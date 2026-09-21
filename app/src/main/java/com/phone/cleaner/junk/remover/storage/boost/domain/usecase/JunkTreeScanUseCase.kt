package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkTreeRepository

class JunkTreeScanUseCase(
    private val junkTreeRepository: JunkTreeRepository,
) {
    fun scanJunkTree() = junkTreeRepository.scanJunkTree()
}
