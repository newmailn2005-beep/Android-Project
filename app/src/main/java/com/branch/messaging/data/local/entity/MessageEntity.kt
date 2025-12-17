package com.branch.messaging.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "messages",
    indices = [Index(value = ["threadId"])]
)
data class MessageEntity(
    @PrimaryKey
    val id: Int,
    val threadId: Int,
    val userId: String,
    val agentId: String?,
    val body: String,
    val timestamp: Long
)