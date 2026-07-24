package com.example.alldoccompose.ui.vm

import com.example.alldoccompose.domain.models.PhotoGroupScanKind
import com.example.alldoccompose.domain.repo.PhotoGroupScanRepository

class AllVideosViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.ALL_VIDEOS)
