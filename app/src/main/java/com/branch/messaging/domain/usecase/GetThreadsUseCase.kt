package com.branch.messaging.domain.usecase

import com.branch.messaging.domain.model.Message
import com.branch.messaging.domain.model.SenderType
import com.branch.messaging.domain.model.ThreadSummary
import javax.inject.Inject

class GetThreadsUseCase @Inject constructor() {
    
    operator fun invoke(messages: List<Message>): List<ThreadSummary> {
        return messages
            .groupBy { it.threadId }
            .mapNotNull { (threadId, threadMessages) ->
                val latestMessage = threadMessages.maxByOrNull { it.timestamp }
                latestMessage?.let { latest ->
                    ThreadSummary(
                        threadId = threadId,
                        userId = latest.userId,
                        lastMessage = latest.body,
                        lastSenderType = if (latest.isFromAgent) SenderType.AGENT else SenderType.CUSTOMER,
                        lastTimestamp = latest.timestamp
                    )
                }
            }
            .sortedByDescending { it.lastTimestamp }
    }
}