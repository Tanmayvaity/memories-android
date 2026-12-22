package com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase

import androidx.core.net.toUri
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.repository.MediaRepository
import com.example.memories.core.domain.repository.MemoryRepository

class DeleteAllHiddenMemoriesUseCase(
    private val memoryRepository: MemoryRepository,
    private val mediaRepository: MediaRepository
) {
    suspend operator fun invoke(): Result<String> {
        // read first: deleting a memory also deletes its media rows
        val uris = memoryRepository.getHiddenMediaUris()
        memoryRepository.deleteAllHiddenMemories()
        return mediaRepository.deleteMedia(uris.map { it.toUri() })
    }
}
