package com.branch.messaging.domain.repository

import com.branch.messaging.domain.model.Message

interface MessagesRepository {
    suspend fun getAllMessages(forceRefresh: Boolean = false): Result<List<Message>>
    suspend fun sendMessage(threadId: Int, body: String): Result<Message>
}