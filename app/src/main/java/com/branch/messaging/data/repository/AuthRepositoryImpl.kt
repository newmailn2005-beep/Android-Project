package com.branch.messaging.data.repository

import com.branch.messaging.data.local.AuthTokenStore
import com.branch.messaging.data.network.MessagingApi
import com.branch.messaging.data.network.dto.LoginRequest
import com.branch.messaging.domain.model.AppError
import com.branch.messaging.domain.model.AuthState
import com.branch.messaging.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: MessagingApi,
    private val authTokenStore: AuthTokenStore,
    private val messageDao: com.branch.messaging.data.local.dao.MessageDao,
    private val threadDao: com.branch.messaging.data.local.dao.ThreadDao
) : AuthRepository {
    
    override suspend fun login(username: String, password: String): Result<Unit> {
        return try {
            val response = api.login(LoginRequest(username, password))
            authTokenStore.saveToken(response.auth_token)
            Result.success(Unit)
        } catch (e: HttpException) {
            when (e.code()) {
                401, 403 -> Result.failure(AppError.AuthError)
                else -> Result.failure(AppError.ServerError)
            }
        } catch (e: IOException) {
            Result.failure(AppError.NetworkError)
        } catch (e: Exception) {
            Result.failure(AppError.UnknownError(e))
        }
    }
    
    override suspend fun logout() {
        println("[LOGOUT] Clearing auth token (keeping Room cache for message persistence)")
        
        // Clear auth token
        authTokenStore.clearToken()
        
        // DO NOT clear Room cache - this preserves agent messages across sessions
        // When fetching messages after relogin, the repository will merge:
        // - Messages from server (new agent ID)
        // - Messages from cache (old agent ID) marked as CACHE_ONLY
        
        println("[LOGOUT]   Logout complete (cache preserved)")
    }
    
    override fun observeAuthState(): Flow<AuthState> {
        return authTokenStore.authToken.map { token ->
            if (token != null) AuthState.Authenticated else AuthState.Unauthenticated
        }
    }
}
