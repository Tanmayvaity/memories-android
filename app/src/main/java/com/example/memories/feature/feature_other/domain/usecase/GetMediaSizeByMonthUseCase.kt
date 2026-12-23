package com.example.memories.feature.feature_other.domain.usecase

import com.example.memories.core.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

class GetMediaSizeByMonthUseCase(
    private val repository: MemoryRepository
) {
    operator fun invoke(hidden: Boolean): Flow<Map<YearMonth, Long>> {
        return repository.getMediaSizeByMonth(hidden)
    }
}
