package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import com.example.alldoccompose.domain.usecase.GetVideoMediaUseCase

class VideoMediaVM(
    private val getVideoMediaUseCase: GetVideoMediaUseCase
) : ViewModel() {

    fun loadVideos() {
    }
}
