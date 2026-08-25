package com.jasonjustman.claudesmartwatch.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jasonjustman.claudesmartwatch.data.ApiKeyStore
import com.jasonjustman.claudesmartwatch.data.ChatMessage
import com.jasonjustman.claudesmartwatch.data.ClaudeError
import com.jasonjustman.claudesmartwatch.data.ClaudeModel
import com.jasonjustman.claudesmartwatch.data.ClaudeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isStreaming: Boolean = false,
    val error: String? = null,
    val hasApiKey: Boolean = false,
    val model: ClaudeModel = ClaudeModel.DEFAULT,
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ApiKeyStore(application)
    private val repository = ClaudeRepository(store)

    private val _uiState = MutableStateFlow(
        ChatUiState(hasApiKey = store.hasApiKey, model = store.model),
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var streamJob: Job? = null

    fun send(prompt: String) {
        val text = prompt.trim()
        if (text.isEmpty() || _uiState.value.isStreaming) return

        streamJob?.cancel()
        _uiState.update {
            it.copy(
                messages = it.messages +
                    ChatMessage(ChatMessage.Role.USER, text) +
                    ChatMessage(ChatMessage.Role.ASSISTANT, ""),
                isStreaming = true,
                error = null,
            )
        }

        streamJob = viewModelScope.launch {
            try {
                // The trailing empty assistant bubble is the one being filled in,
                // so the request carries everything before it.
                val history = _uiState.value.messages.dropLast(1)
                repository.streamReply(history).collect { delta ->
                    _uiState.update { state -> state.copy(messages = state.messages.appendToLast(delta)) }
                }
                _uiState.update { it.copy(isStreaming = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = (e as? ClaudeError)?.message ?: "Something went wrong."
                _uiState.update { state ->
                    state.copy(
                        // Drop the half-written bubble; the error replaces it.
                        messages = state.messages.dropLastIf { it.role == ChatMessage.Role.ASSISTANT && it.text.isBlank() },
                        isStreaming = false,
                        error = message,
                    )
                }
            }
        }
    }

    fun stopStreaming() {
        streamJob?.cancel()
        streamJob = null
        _uiState.update { state ->
            state.copy(
                messages = state.messages.dropLastIf { it.role == ChatMessage.Role.ASSISTANT && it.text.isBlank() },
                isStreaming = false,
            )
        }
    }

    fun newConversation() {
        streamJob?.cancel()
        streamJob = null
        _uiState.update { it.copy(messages = emptyList(), isStreaming = false, error = null) }
    }

    fun dismissError() = _uiState.update { it.copy(error = null) }

    fun saveApiKey(key: String) {
        store.apiKey = key.trim()
        _uiState.update { it.copy(hasApiKey = store.hasApiKey, error = null) }
    }

    fun clearApiKey() {
        store.apiKey = null
        _uiState.update { it.copy(hasApiKey = false) }
    }

    fun selectModel(model: ClaudeModel) {
        store.model = model
        _uiState.update { it.copy(model = model) }
    }

    private fun List<ChatMessage>.appendToLast(delta: String): List<ChatMessage> {
        if (isEmpty()) return this
        val last = last()
        return dropLast(1) + last.copy(text = last.text + delta)
    }

    private fun List<ChatMessage>.dropLastIf(predicate: (ChatMessage) -> Boolean): List<ChatMessage> =
        if (isNotEmpty() && predicate(last())) dropLast(1) else this
}
