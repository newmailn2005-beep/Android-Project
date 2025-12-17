package com.branch.messaging.ui.screen.threads

import com.branch.messaging.domain.model.ThreadSummary

data class ThreadsUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val threads: List<ThreadSummary> = emptyList(),
    val errorMessage: String? = null
)