package com.example.memories.feature.feature_feed.domain.usecase.search_usecase

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.time.LocalDate

class FetchOnThisDayUseCase(
    private val repository: MemoryRepository
) {
    @RequiresApi(Build.VERSION_CODES.O)
    operator fun invoke(): Flow<List<MemoryWithMediaModel>> = flow {
        val today = LocalDate.now()

        val earliestDate = repository.getEarliestMemoryDate()
            ?: run {
                emit(emptyList())
                return@flow
            }

        val dates = buildList {
            for (weeks in 1L..3L) add(today.minusWeeks(weeks))
            for (months in listOf(1L, 2L, 3L, 6L)) add(today.minusMonths(months))
            for (years in 1L..(today.year - earliestDate.year)) add(today.minusYears(years))
        }

        emitAll(repository.getMemoriesForDates(dates))
    }
}
