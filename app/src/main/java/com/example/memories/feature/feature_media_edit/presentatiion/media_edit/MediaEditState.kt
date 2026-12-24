package com.example.memories.feature.feature_media_edit.presentatiion.media_edit

import android.net.Uri
import com.example.memories.feature.feature_media_edit.domain.model.ShaderStep
import com.example.memories.core.domain.model.MediaActionType
import com.example.memories.core.domain.model.MediaType
import com.example.memories.core.domain.model.UriType
import com.example.memories.feature.feature_media_edit.data.OriginalStep
import com.example.memories.feature.feature_media_edit.domain.model.AdjustType
import com.example.memories.feature.feature_media_edit.domain.model.FilterType

//data class MediaEditState(
//    val activeTool: EditTool = EditTool.FILTER,
//)

enum class EditTool(val label: String) {
    FILTER("Filters"),
    ADJUST("Adjust"),
    CROP("Crop")
}

enum class RotationDirection {
    LEFT,
    RIGHT
}

data class AdjustState(
    val filterType : FilterType = FilterType.ORIGINAL,
    val adjustTypeValues: Map<AdjustType, Float> = mapOf(
        AdjustType.BRIGHTNESS to 0f,
        AdjustType.BLUR to 0f,
        AdjustType.CONTRAST to 0f,
        AdjustType.SATURATION to 0f,
        AdjustType.TEMPERATURE to 0f
    ),
    val currentAdjustType : AdjustType = AdjustType.BRIGHTNESS,
    val rotationDegrees : Float = 0f,

    val shaderStep : ShaderStep = OriginalStep()
)

data class EditorState(
    val initialActiveTool: EditTool = EditTool.FILTER,
    val initialPreviousTool: EditTool = EditTool.FILTER,
    val adjustStateMap : Map<Int,AdjustState> = emptyMap(),

//    val filterType: FilterType = FilterType.ORIGINAL,
//    val activeAdjustType: AdjustType = AdjustType.BRIGHTNESS,
//    val adjustValues: Map<AdjustType, Float> = emptyMap(),
//    val originalBitmapList: List<Bitmap?> = MutableList(size = 5) { null }.toList(),
//    val filteredBitmapList: List<Bitmap?> = emptyList(),
//
//    val shaderList: List<String?> = MutableList(5) { null }.toList(),
//    val adjustShaderList: List<String?> = MutableList(5) { null }.toList(),
//    val filterTypeList: List<FilterType> = MutableList(5) { FilterType.ORIGINAL }.toList(),
//    val adjustValuesList: List<Map<AdjustType, Float>> = MutableList(5) { emptyMap() },
//    val currentAdjustTypeList: List<AdjustType> = MutableList(AdjustType.entries.size) { AdjustType.BRIGHTNESS }.toList(),
//    val imageDegreeList: List<Float> = MutableList(5) { 0f }.toList(),

    val isDownloading: Boolean = false,
    val isSharing: Boolean = false,
    val isDownloadingForNavigation: Boolean = false,

    val uriMap: Map<Int, UriType> = emptyMap(),
    val downloadingPositions: Set<Int> = emptySet(),
    val tempMediaUri: String? = null,
    val currentPosition: Int? = null,
    val mediaActionType: MediaActionType? = null,
    val mediaType: MediaType = MediaType.NONE
) {
    fun getAdjustmentValue(type: AdjustType, index: Int): Float {
//        return adjustValues[type] ?: 0f
        return adjustStateMap[index]?.adjustTypeValues[type] ?: 0f
    }

    fun hasMediaAt(page: Int): Boolean = uriMap[page]?.uri != null
    fun isVideoAt(page: Int): Boolean = uriMap[page]?.type?.isVideoFile() == true
}


sealed class MediaEditOneTimeEvents {
    data class ShowSnackBar(val value: String) : MediaEditOneTimeEvents()
    data class ShowShareChooser(val value: Uri?) : MediaEditOneTimeEvents()

    data class NavigateToMemory(val value: List<UriType>) : MediaEditOneTimeEvents()

}


//) {
//    var brightness by  mutableFloatStateOf(initialBrightness)
//    var blur by mutableFloatStateOf(initialBlur)
//    var contrast by mutableFloatStateOf(initialContrast)
//    var structure by mutableFloatStateOf(initialStructure)
//    var warmth by mutableFloatStateOf(initialWarmth)
//    var saturation by mutableFloatStateOf(initialSaturation)
//    var color by mutableFloatStateOf(initialColor)
//    var fade by mutableFloatStateOf(initialFade)
//    var highlights by mutableFloatStateOf(initialHighlights)
//    var shadows by mutableFloatStateOf(initialShadows)
//    var vignette by mutableFloatStateOf(initialVignette)
//    var sharpen by mutableFloatStateOf(initialSharpen)
//    private var _previousTool by mutableStateOf(initialPreviousTool)
//    private var _activeTool by mutableStateOf(initialActiveTool)
//    var activeTool: EditTool
//        get() = _activeTool
//        set(value) {
//            if (_activeTool != value) {
//                _previousTool = _activeTool
//                _activeTool = value
//            }
//        }
//    val previousTool: EditTool
//        get() = _previousTool
//
//    fun revertToPreviousTool() {
//        activeTool = _previousTool
//    }
//
//    fun resetAdjustments() {
//        brightness = 0f
//        blur = 0f
//        contrast = 0f
//        structure = 0f
//        warmth = 0f
//        saturation = 0f
//        color = 0f
//        fade = 0f
//        highlights = 0f
//        shadows = 0f
//        vignette = 0f
//        sharpen = 0f
//    }
//
//    companion object {
//        val Saver: Saver<EditorState, *> = Saver(
//            save = { state ->
//                listOf(
//                    state.brightness,
//                    state.blur,
//                    state.contrast,
//                    state.structure,
//                    state.warmth,
//                    state.saturation,
//                    state.color,
//                    state.fade,
//                    state.highlights,
//                    state.shadows,
//                    state.vignette,
//                    state.sharpen,
//                    state.activeTool.ordinal,
//                    state.previousTool.ordinal
//                )
//            },
//            restore = { list ->
//                EditorState(
//                    initialBrightness = list[0] as Float,
//                    initialBlur = list[1] as Float,
//                    initialContrast = list[2] as Float,
//                    initialStructure = list[3] as Float,
//                    initialWarmth = list[4] as Float,
//                    initialSaturation = list[5] as Float,
//                    initialColor = list[6] as Float,
//                    initialFade = list[7] as Float,
//                    initialHighlights = list[8] as Float,
//                    initialShadows = list[9] as Float,
//                    initialVignette = list[10] as Float,
//                    initialSharpen = list[11] as Float,
//                    initialActiveTool = EditTool.entries[list[12] as Int],
//                    initialPreviousTool = EditTool.entries[list[13] as Int]
//                )
//            }
//        )
//    }
//}
//
//@Composable
//fun rememberEditorState(
//    key: String? = null,
//    initialBrightness: Float = 0f,
//    initialBlur: Float = 0f,
//    initialContrast: Float = 0f,
//    initialStructure: Float = 0f,
//    initialWarmth: Float = 0f,
//    initialSaturation: Float = 0f,
//    initialColor: Float = 0f,
//    initialFade: Float = 0f,
//    initialHighlights: Float = 0f,
//    initialShadows: Float = 0f,
//    initialVignette: Float = 0f,
//    initialSharpen: Float = 0f,
//    initialActiveTool: EditTool = EditTool.ADJUST
//): EditorState {
//    return rememberSaveable(
//        saver = EditorState.Saver
//    ) {
//        EditorState(
//            initialBrightness = initialBrightness,
//            initialBlur = initialBlur,
//            initialContrast = initialContrast,
//            initialStructure = initialStructure,
//            initialWarmth = initialWarmth,
//            initialSaturation = initialSaturation,
//            initialColor = initialColor,
//            initialFade = initialFade,
//            initialHighlights = initialHighlights,
//            initialShadows = initialShadows,
//            initialVignette = initialVignette,
//            initialSharpen = initialSharpen,
//            initialActiveTool = initialActiveTool
//        )
//    }
//}