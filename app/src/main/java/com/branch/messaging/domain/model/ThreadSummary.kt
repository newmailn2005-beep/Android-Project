package com.branch.messaging.domain.model

import java.time.LocalDateTime

data class ThreadSummary(
    val threadId: Int,
    val userId: String,
    val lastMessage: String,
    val lastSenderType: SenderType,
    val lastTimestamp: LocalDateTime
)

enum class SenderType {
    CUSTOMER, AGENT
}