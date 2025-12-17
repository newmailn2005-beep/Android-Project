package com.branch.messaging.domain.repository

import com.branch.messaging.domain.model.AuthState
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun logout()
    fun observeAuthState(): Flow<AuthState>
}