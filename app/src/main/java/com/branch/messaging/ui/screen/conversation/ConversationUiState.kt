package com.branch.messaging.ui.screen.conversation

import com.branch.messaging.domain.model.Message

data class ConversationUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isPollingForResponses: Boolean = false,
    val messages: List<Message> = emptyList(),
    val inputText: String = "",
    val errorMessage: String? = null,
    val isSending: Boolean = false
)