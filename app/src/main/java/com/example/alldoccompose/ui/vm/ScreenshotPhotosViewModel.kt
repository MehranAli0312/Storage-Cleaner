package com.example.alldoccompose.ui.vm

import com.example.alldoccompose.domain.models.PhotoGroupScanKind
import com.example.alldoccompose.domain.repo.PhotoGroupScanRepository

class ScreenshotPhotosViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.SCREENSHOT_PHOTOS)
