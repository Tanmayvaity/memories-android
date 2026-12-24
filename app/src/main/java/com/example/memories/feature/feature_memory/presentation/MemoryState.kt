package com.example.memories.feature.feature_memory.presentation

import com.example.memories.core.domain.model.MediaActionType
import com.example.memories.core.domain.model.MediaModel
import com.example.memories.core.domain.model.MediaType
import com.example.memories.core.domain.model.MemoryWithMediaModel
import com.example.memories.core.domain.model.TagModel
import com.example.memories.core.domain.model.UriType
import java.time.LocalDate

data class MemoryState(
    val creationState: CreationState = CreationState.CREATE,
    val title: String = "",
    val content: String = "",
    val isTitleHintVisible: Boolean = true,
    val titleHintContent: String = "Title",
    val contentHintContent: String = "Write your story...",
    val isContentHintVisible: Boolean = true,
    val totalNumberOfTags: List<TagModel> = emptyList(),
    val tagsSelectedForThisMemory: List<TagModel> = emptyList(),
    val recommendedTags: List<String> = emptyList(),
    val isSuggestingTags: Boolean = false,
    val tagTextFieldValue: String = "",
    val uriMap: Map<Int, UriType> = emptyMap(),
    val downloadingPositions: Set<Int> = emptySet(),
    val memoryForTimeStamp: LocalDate? = null,
    val timeStamp: Long? = null,
    val memory: MemoryWithMediaModel? = null,
    val originalMediaList: List<MediaModel> = emptyList(),
    val isLoading: Boolean = false,
    // Taps on Create or Save while the title or the text was empty.
    val failedSaveAttempts: Int = 0,
    val tempMediaUri : String? = null,
    val currentPosition : Int? = null,
    val type : MediaActionType? = null,
    val mediaType: MediaType = MediaType.NONE
) {
    val isTitleMissing: Boolean get() = failedSaveAttempts > 0 && title.isBlank()
    val isContentMissing: Boolean get() = failedSaveAttempts > 0 && content.isBlank()
}


enum class CreationState {
    CREATE,
    UPDATE
}