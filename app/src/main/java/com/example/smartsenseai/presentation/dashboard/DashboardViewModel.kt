package com.example.smartsenseai.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.domain.model.AnalyticsSummary
import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.model.SensorType
import com.example.smartsenseai.domain.usecase.GetAiInsightsUseCase
import com.example.smartsenseai.domain.usecase.GetAnalyticsSummaryUseCase
import com.example.smartsenseai.domain.usecase.ObserveSensorsUseCase
import com.example.smartsenseai.utils.Result
import com.example.smartsenseai.utils.format
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val sensors: List<Sensor> = emptyList(),
    val summary: AnalyticsSummary? = null,
    val latestInsight: AiInsight? = null,
    val error: String? = null
) {
    // Per-type latest readings derived from sensors list
    val temperature: String
        get() = sensors.lastOrNull { it.type == SensorType.TEMPERATURE }
            ?.value?.format() ?: "--"

    val humidity: String
        get() = sensors.lastOrNull { it.type == SensorType.HUMIDITY }
            ?.value?.format() ?: "--"

    val gas: String
        get() = sensors.lastOrNull { it.type == SensorType.GAS }
            ?.value?.format() ?: "--"

    val gasStatus: String
        get() = sensors.lastOrNull { it.type == SensorType.GAS }
            ?.status?.value ?: ""

    val motionDetected: Boolean
        get() = sensors.lastOrNull { it.type == SensorType.DISTANCE }
            ?.value?.let { it < 50.0 } ?: false

    val aiPrediction: String
        get() = latestInsight?.title ?: "No prediction yet"

    val alertCount: Int
        get() = summary?.alertCount ?: 0
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val observeSensors: ObserveSensorsUseCase,
    private val getAnalyticsSummary: GetAnalyticsSummaryUseCase,
    private val getAiInsights: GetAiInsightsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        collectSensors()
        loadSummary()
        loadAiInsight()
    }

    private fun collectSensors() {
        viewModelScope.launch {
            observeSensors().collect { sensors ->
                _uiState.update { it.copy(sensors = sensors, isLoading = false) }
            }
        }
    }

    private fun loadSummary() {
        viewModelScope.launch {
            when (val result = getAnalyticsSummary()) {
                is Result.Success -> _uiState.update { it.copy(summary = result.data) }
                is Result.Error -> _uiState.update { it.copy(error = result.message) }
                else -> Unit
            }
        }
    }

    private fun loadAiInsight() {
        viewModelScope.launch {
            when (val result = getAiInsights()) {
                is Result.Success -> _uiState.update {
                    it.copy(latestInsight = result.data.firstOrNull())
                }
                else -> Unit
            }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(error = null) }
        loadSummary()
        loadAiInsight()
    }
}
