package com.branch.messaging.data.network

import com.branch.messaging.data.local.AuthTokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val authTokenStore: AuthTokenStore
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Skip auth for login endpoint
        if (originalRequest.url.encodedPath.contains("/api/login")) {
            return chain.proceed(originalRequest)
        }
        
        val token = runBlocking {
            authTokenStore.authToken.first()
        }
        
        val newRequest = if (token != null) {
            originalRequest.newBuilder()
                .addHeader("X-Branch-Auth-Token", token)
                .build()
        } else {
            originalRequest
        }
        
        return chain.proceed(newRequest)
    }
}