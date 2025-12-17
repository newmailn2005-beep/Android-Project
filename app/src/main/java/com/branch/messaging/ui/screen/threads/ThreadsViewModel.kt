package com.branch.messaging.ui.screen.threads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.branch.messaging.domain.model.AppError
import com.branch.messaging.domain.repository.MessagesRepository
import com.branch.messaging.domain.usecase.GetThreadsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThreadsViewModel @Inject constructor(
    private val messagesRepository: MessagesRepository,
    private val getThreadsUseCase: GetThreadsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ThreadsUiState())
    val uiState: StateFlow<ThreadsUiState> = _uiState.asStateFlow()
    
    init {
        loadThreads(initial = true)
    }
    
    fun loadThreads(initial: Boolean) {
        val currentState = _uiState.value
        
        _uiState.value = if (initial) {
            currentState.copy(isLoading = true, errorMessage = null)
        } else {
            currentState.copy(isRefreshing = true, errorMessage = null)
        }
        
        viewModelScope.launch {
            println("[THREADS] Loading threads list (cache-first)")
            
            // Load from cache first (instant display)
            if (initial) {
                val cacheResult = messagesRepository.getAllMessages(forceRefresh = false)
                cacheResult.fold(
                    onSuccess = { cachedMessages ->
                        val threads = getThreadsUseCase(cachedMessages)
                        println("[THREADS]   Loaded ${threads.size} threads from cache")
                        
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            threads = threads
                        )
                    },
                    onFailure = {
                        println("[THREADS]   WARNING: Cache load failed, showing empty state")
                        _uiState.value = _uiState.value.copy(isLoading = false)
                    }
                )
            }
            
            // Sync with server (background for initial, foreground for refresh)
            println("[THREADS]   ${if (initial) "Background sync" else "Force refresh"} with server...")
            val serverResult = messagesRepository.getAllMessages(forceRefresh = true)
            
            serverResult.fold(
                onSuccess = { messages ->
                    val threads = getThreadsUseCase(messages)
                    println("[THREADS]   Synced ${threads.size} threads from server")
                    
                    _uiState.value = ThreadsUiState(
                        isLoading = false,
                        isRefreshing = false,
                        threads = threads
                    )
                },
                onFailure = { error ->
                    println("[THREADS]   WARNING: Server sync failed: $error")
                    val errorMessage = when (error) {
                        is AppError.NetworkError -> "Network error. Please check your connection."
                        is AppError.AuthError -> "Authentication error. Please login again."
                        else -> "Something went wrong. Please try again."
                    }
                    
                    // Keep cached data if available, show error if no cache
                    _uiState.value = ThreadsUiState(
                        isLoading = false,
                        isRefreshing = false,
                        threads = currentState.threads,
                        errorMessage = if (currentState.threads.isEmpty()) errorMessage else null
                    )
                }
            )
        }
    }
    
    fun onRefresh() {
        loadThreads(initial = false)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
