package com.example.alldoccompose.ui.vm

import com.example.alldoccompose.domain.models.PhotoGroupScanKind
import com.example.alldoccompose.domain.repo.PhotoGroupScanRepository

class DuplicateVideoViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.DUPLICATE_VIDEO)
