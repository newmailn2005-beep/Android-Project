package com.branch.messaging.domain.usecase

import com.branch.messaging.domain.model.Message
import com.branch.messaging.domain.model.SenderType
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime

class GetThreadsUseCaseTest {
    
    private lateinit var getThreadsUseCase: GetThreadsUseCase
    
    @Before
    fun setup() {
        getThreadsUseCase = GetThreadsUseCase()
    }
    
    @Test
    fun `invoke should group messages by thread and return latest message per thread`() {
        // Given
        val now = LocalDateTime.now()
        val messages = listOf(
            Message(1, 1, "user1", null, "First message", now.minusHours(2)),
            Message(2, 1, "user1", "agent1", "Agent reply", now.minusHours(1)),
            Message(3, 2, "user2", null, "Another thread", now.minusMinutes(30)),
            Message(4, 1, "user1", null, "Latest in thread 1", now)
        )
        
        // When
        val result = getThreadsUseCase(messages)
        
        // Then
        assertEquals(2, result.size)
        
        // Thread 1 should have the latest message
        val thread1 = result.find { it.threadId == 1 }
        assertEquals("Latest in thread 1", thread1?.lastMessage)
        assertEquals(SenderType.CUSTOMER, thread1?.lastSenderType)
        
        // Thread 2
        val thread2 = result.find { it.threadId == 2 }
        assertEquals("Another thread", thread2?.lastMessage)
        assertEquals(SenderType.CUSTOMER, thread2?.lastSenderType)
        
        // Should be sorted by timestamp descending (thread 1 first)
        assertEquals(1, result[0].threadId)
        assertEquals(2, result[1].threadId)
    }
    
    @Test
    fun `invoke should handle empty message list`() {
        // Given
        val messages = emptyList<Message>()
        
        // When
        val result = getThreadsUseCase(messages)
        
        // Then
        assertEquals(0, result.size)
    }
    
    @Test
    fun `invoke should correctly identify agent messages`() {
        // Given
        val now = LocalDateTime.now()
        val messages = listOf(
            Message(1, 1, "user1", "agent1", "Agent message", now)
        )
        
        // When
        val result = getThreadsUseCase(messages)
        
        // Then
        assertEquals(1, result.size)
        assertEquals(SenderType.AGENT, result[0].lastSenderType)
    }
}