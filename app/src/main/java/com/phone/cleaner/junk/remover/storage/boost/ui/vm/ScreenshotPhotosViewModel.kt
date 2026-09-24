package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession

class ScreenshotPhotosViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
    cleanerSession: CleanerSession,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.SCREENSHOT_PHOTOS, cleanerSession)
