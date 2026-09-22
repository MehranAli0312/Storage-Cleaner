package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository

class ScreenRecordingsViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.SCREEN_RECORDINGS)
