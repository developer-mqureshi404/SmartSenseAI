package com.example.smartsenseai.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.data.repository.ThemePreferenceRepository
import com.example.smartsenseai.domain.model.GeminiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val notificationsEnabled: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val mqttConnected: Boolean = false,
    val mqttBrokerUrl: String = "ssl://your-broker.hivemq.cloud:8883",
    val selectedModel: GeminiModel = GeminiModel.default,
    val showModelPicker: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val themeRepo: ThemePreferenceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            themeRepo.isDarkMode.collect { dark ->
                _uiState.update { it.copy(darkModeEnabled = dark) }
            }
        }
        viewModelScope.launch {
            themeRepo.isNotificationsEnabled.collect { enabled ->
                _uiState.update { it.copy(notificationsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            themeRepo.selectedModel.collect { model ->
                _uiState.update { it.copy(selectedModel = model) }
            }
        }
    }

    fun onDarkModeToggled(enabled: Boolean) {
        viewModelScope.launch { themeRepo.setDarkMode(enabled) }
    }

    fun onNotificationsToggled(enabled: Boolean) {
        viewModelScope.launch { themeRepo.setNotificationsEnabled(enabled) }
    }

    fun onModelSelected(model: GeminiModel) {
        viewModelScope.launch {
            themeRepo.setSelectedModel(model)
            _uiState.update { it.copy(showModelPicker = false) }
        }
    }

    fun onShowModelPicker() = _uiState.update { it.copy(showModelPicker = true) }
    fun onDismissModelPicker() = _uiState.update { it.copy(showModelPicker = false) }
}
