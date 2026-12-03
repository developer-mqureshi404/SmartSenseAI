package com.example.smartsenseai.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.usecase.ObserveSensorsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SensorsUiState(
    val isLoading: Boolean = true,
    val sensors: List<Sensor> = emptyList(),
    val searchQuery: String = "",
    val error: String? = null
) {
    val filtered get() = if (searchQuery.isBlank()) sensors
    else sensors.filter { it.name.contains(searchQuery, ignoreCase = true) }
}

@HiltViewModel
class SensorsViewModel @Inject constructor(
    private val observeSensors: ObserveSensorsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorsUiState())
    val uiState: StateFlow<SensorsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeSensors().collect { sensors ->
                _uiState.update { it.copy(sensors = sensors, isLoading = false) }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}
