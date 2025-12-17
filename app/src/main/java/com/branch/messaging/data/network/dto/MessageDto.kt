package com.branch.messaging.data.network.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MessageDto(
    val id: Int,
    val thread_id: Int,
    val user_id: String,
    val agent_id: String?,
    val body: String,
    val timestamp: String
)