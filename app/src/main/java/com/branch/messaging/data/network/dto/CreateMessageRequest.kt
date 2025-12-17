package com.branch.messaging.data.network.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CreateMessageRequest(
    val thread_id: Int,
    val body: String
)