package com.example.memories.feature.feature_feed.domain.usecase.history_usecase

import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class FetchTodayMemoriesUseCase (
    private val repository : MemoryRepository
){
    operator fun invoke(date: LocalDate): Flow<List<MemoryWithMediaModel>> =
        repository.getMemoriesForDates(listOf(date))
}
