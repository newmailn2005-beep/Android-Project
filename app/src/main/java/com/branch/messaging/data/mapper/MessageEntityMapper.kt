package com.branch.messaging.data.mapper

import com.branch.messaging.data.local.entity.MessageEntity
import com.branch.messaging.domain.model.Message
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

fun MessageEntity.toDomain(): Message = Message(
    id = id,
    threadId = threadId,
    userId = userId,
    agentId = agentId,
    body = body,
    timestamp = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
)

fun Message.toEntity(): MessageEntity = MessageEntity(
    id = id,
    threadId = threadId,
    userId = userId,
    agentId = agentId,
    body = body,
    timestamp = timestamp.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
)