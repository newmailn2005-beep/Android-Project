package com.branch.messaging.data.network

import com.branch.messaging.data.network.dto.CreateMessageRequest
import com.branch.messaging.data.network.dto.LoginRequest
import com.branch.messaging.data.network.dto.LoginResponse
import com.branch.messaging.data.network.dto.MessageDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface MessagingApi {
    
    @POST("/api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
    
    @GET("/api/messages")
    suspend fun getMessages(): List<MessageDto>
    
    @POST("/api/messages")
    suspend fun createMessage(@Body request: CreateMessageRequest): MessageDto
    
    @POST("/api/reset")
    suspend fun reset()
}