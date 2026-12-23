package com.example.memories.core.domain.model

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import java.util.UUID
import java.time.LocalDate

data class MemoryModel(
    val memoryId : String = UUID.randomUUID().toString(),
    val title : String,
    val content : String,
    val hidden : Boolean = false,
    val favourite : Boolean = false,
    val timeStamp : Long = System.currentTimeMillis(),
    val memoryForTimeStamp : LocalDate? = null,
    val syncStatus : SyncStatus = SyncStatus.CREATE_SYNC_PENDING,
)

@Stable
data class MemoryWithMediaModel(
    val memory : MemoryModel = MemoryModel(title = "Just A Title", content = "Content about a title"),
    val mediaList : List<MediaModel> = emptyList(),
    val tagsList : List<TagModel> = emptyList()
)

@Stable
data class TagsWithMemoryModel(
    val tag : TagModel = TagModel(label = "Memory"),
    val memoryList : List<MemoryModel> = emptyList(),
//    val mediaList : List<MediaModel> = emptyList()
)

data class MemoryTagCrossRefModel(
    val memoryId : String,
    val tagId : String
)