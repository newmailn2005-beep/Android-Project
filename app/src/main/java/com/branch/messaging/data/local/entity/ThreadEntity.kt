package com.branch.messaging.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "threads")
data class ThreadEntity(
    @PrimaryKey
    val threadId: Int,
    val userId: String,
    val lastMessage: String,
    val lastSenderType: String, // "CUSTOMER" or "AGENT"
    val lastTimestamp: Long,
    val isRead: Boolean = false
)