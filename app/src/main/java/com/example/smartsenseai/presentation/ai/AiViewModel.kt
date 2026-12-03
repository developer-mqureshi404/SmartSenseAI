package com.example.smartsenseai.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.model.ChatMessage
import com.example.smartsenseai.domain.repository.AiRepository
import com.example.smartsenseai.domain.usecase.GetAiInsightsUseCase
import com.example.smartsenseai.domain.usecase.SendChatMessageUseCase
import com.example.smartsenseai.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AiUiState(
    val isLoadingInsights: Boolean = true,
    val isSendingMessage: Boolean = false,
    val insights: List<AiInsight> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val error: String? = null
)

@HiltViewModel
class AiViewModel @Inject constructor(
    private val getInsights: GetAiInsightsUseCase,
    private val sendMessage: SendChatMessageUseCase,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    init {
        loadInsights()
        collectChatHistory()
    }

    private fun loadInsights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInsights = true) }
            when (val result = getInsights()) {
                is Result.Success -> _uiState.update {
                    it.copy(insights = result.data, isLoadingInsights = false)
                }
                is Result.Error -> _uiState.update {
                    it.copy(
                        error = "Could not load insights: ${result.message}",
                        isLoadingInsights = false
                    )
                }
                else -> Unit
            }
        }
    }

    private fun collectChatHistory() {
        viewModelScope.launch {
            aiRepository.observeChatHistory().collect { messages ->
                _uiState.update { it.copy(chatMessages = messages) }
            }
        }
    }

    fun onInputChanged(text: String) = _uiState.update { it.copy(inputText = text) }

    fun refresh() = loadInsights()

    fun clearError() = _uiState.update { it.copy(error = null) }

    fun sendChat() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSendingMessage = true, inputText = "") }
            // Error is shown inline in chat by AiRepositoryImpl — no need to handle here
            sendMessage(text)
            _uiState.update { it.copy(isSendingMessage = false) }
        }
    }
}
