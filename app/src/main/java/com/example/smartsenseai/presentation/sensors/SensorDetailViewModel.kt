package com.example.smartsenseai.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.usecase.GetSensorByIdUseCase
import com.example.smartsenseai.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SensorDetailUiState(
    val isLoading: Boolean = true,
    val sensor: Sensor? = null,
    val error: String? = null
)

@HiltViewModel
class SensorDetailViewModel @Inject constructor(
    private val getSensorById: GetSensorByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorDetailUiState())
    val uiState: StateFlow<SensorDetailUiState> = _uiState.asStateFlow()

    fun load(sensorId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getSensorById(sensorId)) {
                is Result.Success -> _uiState.update { it.copy(sensor = result.data, isLoading = false) }
                is Result.Error -> _uiState.update { it.copy(error = result.message, isLoading = false) }
                else -> Unit
            }
        }
    }
}
