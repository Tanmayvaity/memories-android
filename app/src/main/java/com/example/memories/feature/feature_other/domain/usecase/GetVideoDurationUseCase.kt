package com.example.memories.feature.feature_other.domain.usecase

import android.net.Uri
import com.example.memories.core.domain.repository.MediaRepository

class GetVideoDurationUseCase(
    private val repository: MediaRepository
) {
    suspend operator fun invoke(uri: Uri): Long? = repository.getVideoDuration(uri)
}
