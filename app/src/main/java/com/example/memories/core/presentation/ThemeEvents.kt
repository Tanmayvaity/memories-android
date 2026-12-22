package com.example.memories.core.presentation

import com.example.memories.feature.feature_other.presentation.ThemeTypes

sealed class ThemeEvents {
    data class SetTheme(val themeType: ThemeTypes) : ThemeEvents()
    object  GetTheme : ThemeEvents()
}
