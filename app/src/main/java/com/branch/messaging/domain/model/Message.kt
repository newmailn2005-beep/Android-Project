package com.branch.messaging.domain.model

import java.time.LocalDateTime

data class Message(
    val id: Int,
    val threadId: Int,
    val userId: String,
    val agentId: String?,
    val body: String,
    val timestamp: LocalDateTime,
    val source: MessageSource = MessageSource.SERVER
) {
    val isFromAgent: Boolean get() = agentId != null
    val isCacheOnly: Boolean get() = source == MessageSource.CACHE_ONLY
}
