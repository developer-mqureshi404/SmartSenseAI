package com.example.smartsenseai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.data.repository.ThemePreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    themeRepo: ThemePreferenceRepository
) : ViewModel() {

    /** Observed by MainActivity to drive SmartSenseTheme(darkTheme = ...) */
    val isDarkMode: StateFlow<Boolean> = themeRepo.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false
        )
}
