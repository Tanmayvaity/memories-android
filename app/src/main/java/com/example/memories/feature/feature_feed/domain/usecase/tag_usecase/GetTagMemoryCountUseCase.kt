package com.example.memories.feature.feature_feed.domain.usecase.tag_usecase

import com.example.memories.core.domain.repository.TagRepository
import kotlinx.coroutines.flow.Flow

class GetTagMemoryCountUseCase(
    private val repository: TagRepository
) {
    operator fun invoke(tagId: String): Flow<Int> {
        return repository.getTagMemoryCount(tagId)
    }
}
