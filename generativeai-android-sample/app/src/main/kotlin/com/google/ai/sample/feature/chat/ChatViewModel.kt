/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.sample.feature.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.sample.ai.AiClient
import com.google.ai.sample.ai.AiMessage
import com.google.ai.sample.ai.AiRole
import com.google.ai.sample.ai.AgentLanguage
import com.google.ai.sample.ai.UniversalAiAgent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val aiClient: AiClient
) : ViewModel() {
    private val history = mutableListOf(
        when (UniversalAiAgent.detectEnvironment().language) {
            AgentLanguage.UKRAINIAN -> AiMessage(
                AiRole.MODEL,
                "Привіт! Я допоможу налаштувати мережу, інтегрувати середовища та налагодити помилки."
            )
            AgentLanguage.ENGLISH -> AiMessage(
                AiRole.MODEL,
                "Hello! I can help with networking, environment integration, and debugging."
            )
        }
    )

    private val _uiState: MutableStateFlow<ChatUiState> =
        MutableStateFlow(ChatUiState(history.map { message ->
            ChatMessage(
                text = message.text,
                participant = if (message.role == AiRole.USER) {
                    Participant.USER
                } else {
                    Participant.MODEL
                },
                isPending = false,
            )
        }))
    val uiState: StateFlow<ChatUiState> =
        _uiState.asStateFlow()


    fun sendMessage(userMessage: String) {
        _uiState.value.addMessage(
            ChatMessage(
                text = userMessage,
                participant = Participant.USER,
                isPending = true
            )
        )
        history.add(AiMessage(AiRole.USER, userMessage))

        viewModelScope.launch {
            try {
                val preparedHistory = history.mapIndexed { index, message ->
                    if (index == history.lastIndex && message.role == AiRole.USER) {
                        message.copy(text = UniversalAiAgent.preparePrompt(message.text))
                    } else {
                        message
                    }
                }
                val response = aiClient.chat(preparedHistory)

                _uiState.value.replaceLastPendingMessage()
                history.add(AiMessage(AiRole.MODEL, response))
                _uiState.value.addMessage(
                    ChatMessage(
                        text = response,
                        participant = Participant.MODEL,
                        isPending = false
                    )
                )
            } catch (e: Exception) {
                _uiState.value.replaceLastPendingMessage()
                _uiState.value.addMessage(
                    ChatMessage(
                        text = UniversalAiAgent.diagnosticMessage(e),
                        participant = Participant.ERROR
                    )
                )
            }
        }
    }
}
