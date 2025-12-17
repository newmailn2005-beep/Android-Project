package com.branch.messaging.data.mapper

import com.branch.messaging.data.network.dto.MessageDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class MessageMapperTest {
    
    @Test
    fun `toDomain should correctly map MessageDto to Message`() {
        // Given
        val dto = MessageDto(
            id = 1,
            thread_id = 123,
            user_id = "user456",
            agent_id = "agent789",
            body = "Test message",
            timestamp = "2023-12-10T10:30:00"
        )
        
        // When
        val result = MessageMapper.toDomain(dto)
        
        // Then
        assertEquals(1, result.id)
        assertEquals(123, result.threadId)
        assertEquals("user456", result.userId)
        assertEquals("agent789", result.agentId)
        assertEquals("Test message", result.body)
        assertTrue(result.isFromAgent)
    }
    
    @Test
    fun `toDomain should handle null agent_id`() {
        // Given
        val dto = MessageDto(
            id = 1,
            thread_id = 123,
            user_id = "user456",
            agent_id = null,
            body = "Customer message",
            timestamp = "2023-12-10T10:30:00"
        )
        
        // When
        val result = MessageMapper.toDomain(dto)
        
        // Then
        assertEquals(null, result.agentId)
        assertFalse(result.isFromAgent)
    }
    
    @Test
    fun `toDomain should handle invalid timestamp gracefully`() {
        // Given
        val dto = MessageDto(
            id = 1,
            thread_id = 123,
            user_id = "user456",
            agent_id = null,
            body = "Test message",
            timestamp = "invalid-timestamp"
        )
        
        // When
        val result = MessageMapper.toDomain(dto)
        
        // Then
        // Should not throw exception and should have a valid timestamp
        assertTrue(result.timestamp.isBefore(LocalDateTime.now().plusMinutes(1)))
    }
    
    @Test
    fun `toDomainList should map list of DTOs correctly`() {
        // Given
        val dtos = listOf(
            MessageDto(1, 123, "user1", null, "Message 1", "2023-12-10T10:30:00"),
            MessageDto(2, 124, "user2", "agent1", "Message 2", "2023-12-10T10:31:00")
        )
        
        // When
        val result = MessageMapper.toDomainList(dtos)
        
        // Then
        assertEquals(2, result.size)
        assertEquals(1, result[0].id)
        assertEquals(2, result[1].id)
        assertFalse(result[0].isFromAgent)
        assertTrue(result[1].isFromAgent)
    }
}