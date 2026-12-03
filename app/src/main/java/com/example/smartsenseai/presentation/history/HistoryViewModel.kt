package com.example.smartsenseai.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.domain.model.ChartPoint
import com.example.smartsenseai.domain.model.SensorHistory
import com.example.smartsenseai.domain.model.SensorType
import com.example.smartsenseai.domain.usecase.ObserveHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class HistoryUiState(
    val isLoading: Boolean = true,
    val history: List<SensorHistory> = emptyList(),
    val chartPoints: List<ChartPoint> = emptyList(),
    val selectedSensorId: String = "",
    val selectedRange: TimeRange = TimeRange.LAST_1H,
    val error: String? = null
)

enum class TimeRange(val label: String, val millis: Long) {
    LAST_1H("1H",  TimeUnit.HOURS.toMillis(1)),
    LAST_6H("6H",  TimeUnit.HOURS.toMillis(6)),
    LAST_24H("24H", TimeUnit.HOURS.toMillis(24)),
    LAST_7D("7D",  TimeUnit.DAYS.toMillis(7))
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observeHistory: ObserveHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun loadForSensor(sensorId: String) {
        _uiState.update { it.copy(selectedSensorId = sensorId, isLoading = true) }
        collectHistory(sensorId, _uiState.value.selectedRange)
    }

    fun onRangeSelected(range: TimeRange) {
        _uiState.update { it.copy(selectedRange = range) }
        val sensorId = _uiState.value.selectedSensorId
        if (sensorId.isNotBlank()) collectHistory(sensorId, range)
    }

    private fun collectHistory(sensorId: String, range: TimeRange) {
        val since = System.currentTimeMillis() - range.millis
        viewModelScope.launch {
            observeHistory.forSensor(sensorId).collect { history ->
                _uiState.update { it.copy(history = history, isLoading = false) }
            }
        }
        viewModelScope.launch {
            observeHistory.asChartPoints(sensorId, since).collect { points ->
                _uiState.update { it.copy(chartPoints = points) }
            }
        }
    }
}
