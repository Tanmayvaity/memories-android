package com.example.memories.feature.feature_memory.presentation

import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.memories.core.domain.model.MediaType
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.presentation.MediaResult
import com.example.memories.core.presentation.MediaResult.*
import com.example.memories.core.util.TAG
import com.example.memories.feature.feature_media_edit.presentatiion.media_edit.MediaViewModel
import com.example.memories.feature.feature_memory.domain.usecase.MemoryUseCase
import com.example.memories.feature.feature_memory.presentation.MemoryEvents.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.collections.map

@HiltViewModel
class MemoryViewModel @Inject constructor(
    val memoryUseCase: MemoryUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val TAG = "MemoryViewModel"

    }


    private val _mediaResultChannel = Channel<MediaResult<CreationState>>()
    val mediaResultChannel = _mediaResultChannel.receiveAsFlow()

    private val _memoryState = MutableStateFlow<MemoryState>(MemoryState())

    val remoteImages = memoryUseCase.fetchRemoteImagesUseCase()
        .catch { e ->
            Log.e(TAG, "error : ${e}", )
        }
        .cachedIn(viewModelScope)
    val remoteVideos = memoryUseCase.fetchRemoteVideosUseCase()
        .catch { e ->
            Log.e(TAG, "error : ${e}", )
        }
        .cachedIn(viewModelScope)


    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val memoryState: StateFlow<MemoryState> = _memoryState.asStateFlow()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val searchedTags = memoryState
        .map { it.tagTextFieldValue }
        .debounce(300L)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            Log.d(TAG, "query fired with query content:${query.toString()} ")
            memoryUseCase.fetchTagsByLabelUseCase(query)
        }
        .onEach { tags ->
            _memoryState.update { it.copy(totalNumberOfTags = tags.reversed()) }
        }
        .launchIn(
            scope = viewModelScope,
        )


    init {
        val memoryId = savedStateHandle.get<String>("memoryId")
        if (memoryId != null) {
            onEvent(MemoryEvents.FetchMemory(memoryId))
        } else {
            _memoryState.update { it.copy(memoryForTimeStamp = LocalDate.now()) }
        }
    }


    fun onEvent(event: MemoryEvents) {
        when (event) {
            is TitleChanged -> {
                _memoryState.update {
                    _memoryState.value.copy(
                        title = event.value,
//                        titleHintContent = ""
                    )
                }
            }

            is TitleFocusChanged -> {
                _memoryState.update {
                    _memoryState.value.copy(
                        isTitleHintVisible = !event.focusState.isFocused && _memoryState.value.title.isBlank(),
                    )
                }
            }

            is ContentChanged -> {
                _memoryState.update {
                    _memoryState.value.copy(
                        content = event.value
                    )
                }
            }

            is ContentFocusChanged -> {
                _memoryState.update {
                    _memoryState.value.copy(
                        isContentHintVisible = !event.focusState.isFocused && _memoryState.value.content.isBlank(),
                    )
                }
            }

            is DateChanged -> {
                _memoryState.update { it.copy(memoryForTimeStamp = event.date) }
            }

            is TagDelete -> {
                viewModelScope.launch {
                    val result = memoryUseCase.tagDeleteTagUseCase(event.id)
                    if (result is Result.Error) {
                        _mediaResultChannel.send(Error(result.error.message.toString()))
                    }
                }
            }

            is CreateMemory -> {
                if (isTextMissing()) return
                viewModelScope.launch {
                    if (_memoryState.value.memoryForTimeStamp == null) {
                        _mediaResultChannel.send(Error("Memory timestamp cannot be empty"))
                        return@launch
                    }
                    _memoryState.update { it.copy(isLoading = true) }
                    val result = memoryUseCase.createMemoryUseCase(
                        uriList = event.uriList,
                        title = event.title,
                        content = event.content,
                        tagList = _memoryState.value.tagsSelectedForThisMemory,
                        memoryForTimeStamp = _memoryState.value.memoryForTimeStamp!!
                    )
                    when (result) {
                        is Result.Error -> {
                            Log.e(TAG, "onEvent: Create Memory  ${result.error.message}")
                            _mediaResultChannel.send(Error(result.error.message.toString()))
                            _memoryState.update { it.copy(isLoading = false) }
                        }

                        is Result.Success<String> -> {
                            _mediaResultChannel.send(Success(CreationState.CREATE))
                            _memoryState.update { it.copy(isLoading = false) }
                        }
                    }


                }
            }

            is UpdateMemory -> {
                if (isTextMissing()) return
                viewModelScope.launch {

                    if (_memoryState.value.memoryForTimeStamp == null) {
                        _mediaResultChannel.send(Error("Memory timestamp cannot be empty"))
                        return@launch
                    }

                    memoryState.value.memory?.let { memory ->
                        _memoryState.update { it.copy(isLoading = true) }
                        val result = memoryUseCase.updateMemoryUseCase(
                            memory = memory.copy(
                                memory = memory.memory.copy(
                                    title = _memoryState.value.title,
                                    content = _memoryState.value.content,
                                    memoryForTimeStamp = _memoryState.value.memoryForTimeStamp!!
                                ),
                                tagsList = _memoryState.value.tagsSelectedForThisMemory
                            ),
                            orderedMediaSlots = event.orderedMediaSlots
                        )

                        when (result) {
                            is Result.Error -> {
                                Log.e(TAG, "onEvent: Update Memory : ${result.error.message}")
                                _mediaResultChannel.send(Error(result.error.message.toString()))
                                _memoryState.update { it.copy(isLoading = false) }
                            }

                            is Result.Success<String> -> {
                                _mediaResultChannel.send(Success(CreationState.UPDATE))
                                _memoryState.update { it.copy(isLoading = false) }
                            }
                        }
                    }

                }
            }
//            is FetchTags -> {
//                viewModelScope.launch {
//                    val result = memoryUseCase.fetchTagUseCase()
//                    when (result) {
//                        is Result.Success -> {
//                            result.data?.collect { tags ->
//                                _memoryState.update { it.copy(totalNumberOfTags = tags) }
//                            }
//                        }
//
//                        else -> {}
//                    }
//
//                }
//            }

            is AddTag -> {
                viewModelScope.launch {
                    val isTagInsertSuccessful = memoryUseCase.addTagUseCase(event.tag)
                    if (isTagInsertSuccessful is Result.Success) {
                        onEvent(UpdateTagsInTextField(isTagInsertSuccessful.data!!))
                    }

                }
            }

            is AcceptRecommendedTag -> {
                viewModelScope.launch {
                    val result = memoryUseCase.addTagUseCase(event.label)
                    if (result is Result.Success && result.data != null) {
                        // Adds to selected tags and strips the matching suggestion (see below).
                        onEvent(UpdateTagsInTextField(result.data))
                    } else {
                        _memoryState.update {
                            it.copy(
                                recommendedTags = it.recommendedTags
                                    .filterNot { l -> l.equals(event.label, ignoreCase = true) }
                            )
                        }
                    }
                }
            }

            is UpdateTagsInTextField -> {
                if (_memoryState.value.tagsSelectedForThisMemory.contains(event.tag)) return

                _memoryState.update {
                    it.copy(
                        tagsSelectedForThisMemory = it.tagsSelectedForThisMemory + event.tag,
                        // an accepted/selected tag should no longer appear as a suggestion
                        recommendedTags = it.recommendedTags
                            .filterNot { l -> l.equals(event.tag.label, ignoreCase = true) }
                    )
                }
            }

            is RemoveTagsFromTextField -> {
                if (_memoryState.value.tagsSelectedForThisMemory.contains(event.tag)) {
                    _memoryState.update {
                        it.copy(
                            tagsSelectedForThisMemory = it.tagsSelectedForThisMemory - event.tag
                        )
                    }
                }
            }

            is TagsTextFieldContentChanged -> {
                _memoryState.update { it.copy(tagTextFieldValue = event.value) }
//                Log.d(TAG, "onEvent: ${tagInputText.value}")
            }

            is UpdateList -> {
                _memoryState.update {
                    it.copy(
                        uriMap = event.list.mapIndexed { index, type ->
                            index to type
                        }.toMap()
                    )
                }
                suggestTagsForUris(event.list)
            }

            is FetchMemory -> {
                viewModelScope.launch {
                    val result = memoryUseCase.fetchMemoryByIdUseCase(event.id).first()
                    result?.let { item ->
                        _memoryState.update {
                            it.copy(
                                creationState = CreationState.UPDATE,
                                title = item.memory.title,
                                isTitleHintVisible = false,
                                content = item.memory.content,
                                isContentHintVisible = false,

                                uriMap = item.mediaList.mapIndexed { index, media ->
                                    index to UriType(
                                        media.uri,
                                        media.type
                                    )
                                }.toMap(),
                                tagsSelectedForThisMemory = item.tagsList,
                                timeStamp = item.memory.timeStamp,
                                memory = item,
                                memoryForTimeStamp = item.memory.memoryForTimeStamp,


                                originalMediaList = item.mediaList
                            )
                        }

                        // UPDATE first pass: suggest tags from all existing images, once.
                        suggestTagsForUris(item.mediaList.map { UriType(it.uri, it.type) })
                    }
                }
            }

            Reset -> {
                _memoryState.update {
                    it.copy(
                        tagsSelectedForThisMemory = emptyList(),
                        tagTextFieldValue = ""
                    )
                }
            }

            is AddMediaUri -> {

                val providedMap = event.position to event.uriType
                _memoryState.update {
                    it.copy(
                        uriMap = (it.uriMap + providedMap)
                    )

                }
                suggestTagsForUris(listOf(event.uriType))
            }

            is SelectWebMedia -> {
                viewModelScope.launch {
                    _memoryState.update {
                        it.copy(downloadingPositions = it.downloadingPositions + event.position)
                    }
                    try {
                        val result = memoryUseCase.saveRemoteMediaUseCase(
                            url = event.url,
                            isImage = !event.isVideo
                        )
                        val uriType = result.getOrNull()
                        if (uriType != null) {
                            _memoryState.update {
                                it.copy(uriMap = it.uriMap + (event.position to uriType))
                            }
                            suggestTagsForUris(listOf(uriType))
                        }
                    } finally {
                        _memoryState.update {
                            it.copy(downloadingPositions = it.downloadingPositions - event.position)
                        }
                    }
                }
            }

            is RemoveMediaUri -> {
                _memoryState.update {
                    val newUriMap = it.uriMap - event.position
                    val hasImagesLeft = newUriMap.values.any { u -> u.type?.isImageFile() == true }
                    it.copy(
                        uriMap = newUriMap,
                        // No images left → drop all auto-generated suggestions (selected tags stay).
                        recommendedTags = if (hasImagesLeft) it.recommendedTags else emptyList()
                    )
                }
            }

            is OpenDeviceCamera -> {
                viewModelScope.launch {
                    val isImage = when (event.mediaType) {
                        MediaType.IMAGE -> {
                            true
                        }

                        MediaType.VIDEO -> {
                            false
                        }

                        else -> {
                            null
                        }
                    }
                    isImage?.let { isImage ->
                        val uriResult = memoryUseCase.generateSharableUriUseCase(isImage)

                        if (uriResult is Result.Success && uriResult.data != null) {
                            _memoryState.update {
                                it.copy(
                                    tempMediaUri = uriResult.data.toString()
                                )
                            }
                        }

                    }

                }
            }

            is UpdateCurrentPosition -> {
//                _position.update { event.position }
                _memoryState.update {
                    it.copy(
                        currentPosition = event.position
                    )
                }
            }

            is UpdateMediaActionType -> {
                _memoryState.update {
                    it.copy(
                        type = event.type
                    )
                }
            }

            is UpdateMediaType -> {
                _memoryState.update {
                    it.copy(
                        mediaType = event.mediaType
                    )
                }
            }
        }
    }

    /** True if the title or the text is empty; the screen then shows a message under that field. */
    private fun isTextMissing(): Boolean {
        val state = _memoryState.value
        val isMissing = state.title.isBlank() || state.content.isBlank()
        if (isMissing) {
            _memoryState.update { it.copy(failedSaveAttempts = it.failedSaveAttempts + 1) }
        }
        return isMissing
    }

    /** Runs ML Kit labeling on each image uri and merges the results into [MemoryState.recommendedTags]. */
    private fun suggestTagsForUris(uris: List<UriType>) {
        if (uris.isEmpty()) return
        val imageUris = uris.filter { it.type?.isImageFile() == true && it.uri != null }
        if (imageUris.isEmpty()) return
        viewModelScope.launch {
            _memoryState.update { it.copy(isSuggestingTags = true) }
            try {
                imageUris.forEach { uriType ->
                    val labels = memoryUseCase.suggestTagsUseCase(uriType.uri!!.toUri())
                    if (labels.isNotEmpty()) {
                        _memoryState.update { state ->
                            state.copy(recommendedTags = mergeRecommendations(state, labels))
                        }
                    }
                }
            } finally {
                _memoryState.update { it.copy(isSuggestingTags = false) }
            }
        }
    }

    /** Appends [newLabels] to existing recommendations, skipping duplicates and already-selected tags. */
    private fun mergeRecommendations(state: MemoryState, newLabels: List<String>): List<String> {
        val selected = state.tagsSelectedForThisMemory.map { it.label.lowercase() }.toSet()
        val merged = state.recommendedTags.toMutableList()
        val seen = merged.map { it.lowercase() }.toMutableSet()
        newLabels.forEach { label ->
            val lower = label.lowercase()
            if (lower !in selected && lower !in seen) {
                merged.add(label)
                seen.add(lower)
            }
        }
        return merged
    }
}