package com.branch.messaging.data.mapper

import com.branch.messaging.data.network.dto.MessageDto
import com.branch.messaging.domain.model.Message
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object MessageMapper {
    
    // Support multiple timestamp formats
    private val formatters = listOf(
        DateTimeFormatter.ISO_DATE_TIME,           // Handles "2025-12-10T17:47:30.317Z"
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,     // Handles "2025-12-10T17:47:30"
        DateTimeFormatter.ISO_OFFSET_DATE_TIME     // Handles with timezone offsets
    )
    
    fun toDomain(dto: MessageDto): Message {
        try {
            println("[MAPPER] Converting DTO to Message")
            println("[MAPPER]   DTO: id=${dto.id}, thread_id=${dto.thread_id}, user_id=${dto.user_id}, agent_id=${dto.agent_id}")
            println("[MAPPER]   body='${dto.body}', timestamp='${dto.timestamp}'")
            
            val timestamp = try {
                // Try each formatter until one works
                var parsed: LocalDateTime? = null
                for (formatter in formatters) {
                    try {
                        // Parse with timezone info if present, then convert to LocalDateTime
                        parsed = if (dto.timestamp.contains('Z') || dto.timestamp.contains('+') || dto.timestamp.matches(Regex(".*[+-]\\d{2}:\\d{2}$"))) {
                            java.time.ZonedDateTime.parse(dto.timestamp, formatter).toLocalDateTime()
                        } else {
                            LocalDateTime.parse(dto.timestamp, formatter)
                        }
                        println("[MAPPER]   Parsed timestamp with formatter: $formatter")
                        break
                    } catch (e: Exception) {
                        // Try next formatter
                        continue
                    }
                }
                parsed ?: LocalDateTime.now().also { 
                    println("[MAPPER]   WARNING: All formatters failed, using current time")
                }
            } catch (e: Exception) {
                println("[MAPPER]   WARNING: Timestamp parsing failed: ${e.message}, using current time")
                LocalDateTime.now()
            }
            
            val message = Message(
                id = dto.id,
                threadId = dto.thread_id,
                userId = dto.user_id,
                agentId = dto.agent_id,
                body = dto.body,
                timestamp = timestamp
            )
            
            println("[MAPPER]   Mapped successfully")
            return message
        } catch (e: Exception) {
            println("[MAPPER] ERROR: ${e.message}")
            e.printStackTrace()
            throw e
        }
    }
    
    fun toDomainList(dtos: List<MessageDto>): List<Message> {
        return dtos.map { toDomain(it) }
    }
}
