package com.example.memories.feature.feature_feed.domain.usecase.hidden_usecase

import com.example.memories.core.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow

class GetHiddenMemoryCountUseCase(
    private val repository: MemoryRepository
) {
    operator fun invoke(): Flow<Int> = repository.getHiddenMemoryCount()
}
