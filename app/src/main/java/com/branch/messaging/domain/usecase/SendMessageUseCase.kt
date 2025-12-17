package com.branch.messaging.domain.usecase

import com.branch.messaging.domain.model.Message
import com.branch.messaging.domain.repository.MessagesRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Use case for sending a message and optionally polling for responses.
 * Follows Single Responsibility Principle by encapsulating the business logic
 * for message sending and response polling.
 */
class SendMessageUseCase @Inject constructor(
    private val messagesRepository: MessagesRepository
) {
    /**
     * Sends a message to a thread.
     * 
     * @param threadId The ID of the thread to send the message to
     * @param body The message content
     * @return Result containing the sent message or an error
     */
    suspend fun execute(threadId: Int, body: String): Result<Message> {
        return messagesRepository.sendMessage(threadId, body)
    }
    
    /**
     * Polls for new messages in a thread after a brief delay.
     * This is useful after sending a message to check for agent/customer responses.
     * 
     * @param threadId The thread ID to poll
     * @param maxAttempts Maximum number of polling attempts (default: 3)
     * @param initialDelay Initial delay before first poll in milliseconds (default: 1000ms)
     * @return Result containing updated list of messages or an error
     */
    suspend fun pollForResponses(
        threadId: Int,
        maxAttempts: Int = 3,
        initialDelay: Long = 1000L
    ): Result<List<Message>> {
        // Wait a bit for the server to process
        delay(initialDelay)
        
        // Poll for new messages with increasing delays
        repeat(maxAttempts) { attempt ->
            delay(2000L * (attempt + 1)) // 2s, 4s, 6s
            
            val result = messagesRepository.getAllMessages(forceRefresh = true)
            if (result.isSuccess) {
                return result.map { messages ->
                    messages.filter { it.threadId == threadId }
                        .sortedBy { it.timestamp }
                }
            }
        }
        
        // Return empty success if polling didn't work
        return Result.success(emptyList())
    }
}
