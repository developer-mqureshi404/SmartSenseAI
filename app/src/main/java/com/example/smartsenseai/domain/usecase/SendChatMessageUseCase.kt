package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.ChatMessage
import com.example.smartsenseai.domain.repository.AiRepository
import com.example.smartsenseai.utils.Result
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(message: String): Result<ChatMessage> =
        repository.sendMessage(message)
}
