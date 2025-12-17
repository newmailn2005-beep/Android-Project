package com.branch.messaging.ui.screen.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.branch.messaging.domain.model.AppError
import com.branch.messaging.domain.repository.MessagesRepository
import com.branch.messaging.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val messagesRepository: MessagesRepository,
    private val sendMessageUseCase: SendMessageUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()
    
    private var currentThreadId: Int = 0
    
    fun loadThread(threadId: Int) {
        currentThreadId = threadId
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            println("[LOAD] Loading thread $threadId (cache-first)")
            
            // Load from cache first (instant display)
            val cacheResult = messagesRepository.getAllMessages(forceRefresh = false)
            cacheResult.fold(
                onSuccess = { cachedMessages ->
                    val threadMessages = cachedMessages
                        .filter { it.threadId == threadId }
                        .sortedBy { it.timestamp }
                    
                    println("[LOAD]   Loaded ${threadMessages.size} messages from cache")
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        messages = threadMessages
                    )
                },
                onFailure = {
                    println("[LOAD]   WARNING: Cache load failed, showing empty state")
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            )
            
            // Then sync with server in background
            println("[LOAD]   Background sync with server...")
            val serverResult = messagesRepository.getAllMessages(forceRefresh = true)
            
            serverResult.fold(
                onSuccess = { allMessages ->
                    val threadMessages = allMessages
                        .filter { it.threadId == threadId }
                        .sortedBy { it.timestamp }
                    
                    println("[LOAD]   Synced ${threadMessages.size} messages from server")
                    
                    _uiState.value = _uiState.value.copy(
                        messages = threadMessages
                    )
                },
                onFailure = { error ->
                    println("[LOAD]   WARNING: Background sync failed: $error")
                    // Keep cached data, don't show error since we have cache
                    if (_uiState.value.messages.isEmpty()) {
                        val errorMessage = when (error) {
                            is AppError.NetworkError -> "Network error. Please check your connection."
                            is AppError.AuthError -> "Authentication error. Please login again."
                            else -> "Something went wrong. Please try again."
                        }
                        _uiState.value = _uiState.value.copy(errorMessage = errorMessage)
                    }
                }
            )
        }
    }
    
    fun onInputChanged(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }
    
    fun onSendClick() {
        println("[CLICK] Send button clicked")
        val currentState = _uiState.value
        val messageText = currentState.inputText.trim()
        
        println("[CLICK]   Input text: '$messageText'")
        println("[CLICK]   Is blank: ${messageText.isBlank()}")
        println("[CLICK]   Is sending: ${currentState.isSending}")
        println("[CLICK]   Thread ID: $currentThreadId")
        println("[CLICK]   Current messages count: ${currentState.messages.size}")
        
        if (messageText.isBlank()) {
            println("[CLICK]   WARNING: Message is blank, ignoring")
            return
        }
        
        if (currentState.isSending) {
            println("[CLICK]   WARNING: Already sending, ignoring")
            return
        }
        
        println("[CLICK]   Updating state to sending...")
        _uiState.value = currentState.copy(
            isSending = true,
            inputText = "",
            errorMessage = null
        )
        println("[CLICK]   State updated: isSending=${_uiState.value.isSending}, inputText='${_uiState.value.inputText}'")
        
        viewModelScope.launch {
            println("[CLICK]   Launching coroutine to send message...")
            val result = sendMessageUseCase.execute(currentThreadId, messageText)
            
            result.fold(
                onSuccess = { newMessage ->
                    println("[ViewModel] Message sent successfully")
                    println("[ViewModel]   New message: ID=${newMessage.id}, Thread=${newMessage.threadId}, Body='${newMessage.body}'")
                    println("[ViewModel]   Current UI messages before add: ${_uiState.value.messages.size}")
                    
                    // Add message to UI immediately
                    val currentMessages = _uiState.value.messages
                    val updatedMessages = (currentMessages + newMessage).sortedBy { it.timestamp }
                    
                    println("[ViewModel]   Updated messages count: ${updatedMessages.size}")
                    println("[ViewModel]   Updating UI state...")
                    
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        messages = updatedMessages
                    )
                    
                    println("[ViewModel]   UI State updated")
                    println("[ViewModel]   Current UI messages after update: ${_uiState.value.messages.size}")
                    println("[ViewModel]   Last message in list: '${_uiState.value.messages.lastOrNull()?.body}'")
                    
                    // Poll for customer responses (doesn't overwrite our message)
                    pollForNewMessages()
                },
                onFailure = { error ->
                    println("[ViewModel] ERROR: Message send failed")
                    println("[ViewModel]   Error: $error")
                    val errorMessage = when (error) {
                        is AppError.NetworkError -> "Failed to send message. Please check your connection."
                        is AppError.AuthError -> "Authentication error. Please login again."
                        else -> "Failed to send message. Please try again."
                    }
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        inputText = messageText, // Restore the message text
                        errorMessage = errorMessage
                    )
                    println("[ViewModel]   State updated with error")
                }
            )
        }
    }
    
    private fun pollForNewMessages() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPollingForResponses = true)
            
            // Small delay before polling
            kotlinx.coroutines.delay(1000)
            
            val result = sendMessageUseCase.pollForResponses(currentThreadId)
            
            result.fold(
                onSuccess = { threadMessages ->
                    val currentMessages = _uiState.value.messages
                    if (threadMessages.size > currentMessages.size) {
                        // New messages found (customer responses)
                        println("[POLL] Found ${threadMessages.size - currentMessages.size} new messages")
                        _uiState.value = _uiState.value.copy(
                            messages = threadMessages,
                            isPollingForResponses = false
                        )
                    } else {
                        println("[POLL] No new messages during polling")
                        _uiState.value = _uiState.value.copy(isPollingForResponses = false)
                    }
                },
                onFailure = { error ->
                    println("[POLL] WARNING: Polling failed: $error")
                    // Ignore polling errors, don't disrupt the user experience
                    _uiState.value = _uiState.value.copy(isPollingForResponses = false)
                }
            )
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun refreshMessages() {
        if (_uiState.value.isLoading) return
        
        _uiState.value = _uiState.value.copy(isRefreshing = true, errorMessage = null)
        
        viewModelScope.launch {
            val result = messagesRepository.getAllMessages(forceRefresh = true)
            
            result.fold(
                onSuccess = { allMessages ->
                    val threadMessages = allMessages
                        .filter { it.threadId == currentThreadId }
                        .sortedBy { it.timestamp }
                    
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        messages = threadMessages
                    )
                },
                onFailure = { error ->
                    val errorMessage = when (error) {
                        is AppError.NetworkError -> "Failed to refresh. Please check your connection."
                        is AppError.AuthError -> "Authentication error. Please login again."
                        else -> "Failed to refresh. Please try again."
                    }
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        errorMessage = errorMessage
                    )
                }
            )
        }
    }
}
