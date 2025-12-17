package com.branch.messaging.data.mapper

import com.branch.messaging.data.local.entity.ThreadEntity
import com.branch.messaging.domain.model.ThreadSummary
import com.branch.messaging.domain.model.SenderType
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

fun ThreadEntity.toDomain(): ThreadSummary = ThreadSummary(
    threadId = threadId,
    userId = userId,
    lastMessage = lastMessage,
    lastSenderType = SenderType.valueOf(lastSenderType),
    lastTimestamp = LocalDateTime.ofInstant(Instant.ofEpochMilli(lastTimestamp), ZoneId.systemDefault())
)

fun ThreadSummary.toEntity(): ThreadEntity = ThreadEntity(
    threadId = threadId,
    userId = userId,
    lastMessage = lastMessage,
    lastSenderType = lastSenderType.name,
    lastTimestamp = lastTimestamp.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
    isRead = false
)