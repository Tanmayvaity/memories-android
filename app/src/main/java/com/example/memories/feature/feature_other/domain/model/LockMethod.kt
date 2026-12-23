package com.example.memories.feature.feature_other.domain.model

import com.example.memories.R

enum class LockMethod(
    val title: String,
    val description: String,
    val icon: Int
) {
    DEVICE_BIOMETRIC(title = "Device biometrics","Fingerprint or face unlock",R.drawable.ic_biometric),
    DEVICE_PATTERN("Device credentials","PIN, pattern or password",R.drawable.ic_pattern),
    CUSTOM_PIN("Custom PIN","Set your own PIN",R.drawable.ic_custom_app_pin),
    NONE("None","Anyone using this phone can open them",R.drawable.ic_none)
}

enum class LockDuration(
    val title : String,
    val millis: Long
){
    IMMEDIATELY("Immediately", 0L),
    ONE_MINUTE("After 1 minute", 60_000L),
    THIRTY_MINUTES("After 30 minutes", 30 * 60_000L)
}
