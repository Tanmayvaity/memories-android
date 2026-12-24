package com.example.memories.feature.feature_camera.domain.model

enum class LensFacing{
    BACK,
    FRONT
}

enum class AspectRatio(val ratio : Float, val label: String){
    RATIO_4_3(3f/4f, "4:3"),
    RATIO_16_9(9f/16f, "16:9")
}

enum class CaptureTimer(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    THREE_SECONDS(3, "3s"),
    TEN_SECONDS(10, "10s")
}

enum class CameraMode{
    PHOTO,
    PORTRAIT,
    VIDEO
}