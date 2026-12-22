package com.example.memories.core.domain.model

data class CameraSettingsState(
    val shutterSound: Boolean = true,
    val saveLocation : Boolean = false,
    val mirrorImage : Boolean = false,
    val gridLines : Boolean = false,
    val flipCameraUsingSwipe : Boolean = true,
    val watermark : Boolean = false,
    val heifPictures : Boolean = false,
    val hevcVideos : Boolean = false
)