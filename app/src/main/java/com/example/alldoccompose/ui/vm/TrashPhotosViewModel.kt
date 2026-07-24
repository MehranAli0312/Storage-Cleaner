package com.example.alldoccompose.ui.vm

import com.example.alldoccompose.domain.models.PhotoGroupScanKind
import com.example.alldoccompose.domain.repo.PhotoGroupScanRepository

class TrashPhotosViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.TRASH_PHOTOS)
