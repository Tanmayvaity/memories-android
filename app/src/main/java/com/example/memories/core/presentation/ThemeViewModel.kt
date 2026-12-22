package com.example.memories.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memories.core.domain.usecase.ThemeUseCase
import com.example.memories.feature.feature_other.presentation.ThemeTypes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    val themeUseCase: ThemeUseCase
) : ViewModel(){
    private val _isDarkModeEnabled = MutableStateFlow<ThemeTypes>(ThemeTypes.SYSTEM)
    val isDarkModeEnabled = _isDarkModeEnabled.asStateFlow()

    init {
        onEvent(ThemeEvents.GetTheme)
    }

    fun onEvent(event: ThemeEvents) {
        when(event){
            ThemeEvents.GetTheme ->{
                viewModelScope.launch {
                    themeUseCase.getThemeUseCase().collectLatest { value ->
                        _isDarkModeEnabled.update {
                            when (value) {
                                true -> ThemeTypes.DARK
                                false -> ThemeTypes.LIGHT
                                null -> ThemeTypes.SYSTEM
                            }
                        }
                    }

                }
            }
            is ThemeEvents.SetTheme -> {
                viewModelScope.launch {
                    themeUseCase.setThemeUseCase(
                        when (event.themeType) {
                            ThemeTypes.DARK -> true
                            ThemeTypes.LIGHT -> false
                            ThemeTypes.SYSTEM -> null
                        }
                    )
                }

            }
        }

    }


}