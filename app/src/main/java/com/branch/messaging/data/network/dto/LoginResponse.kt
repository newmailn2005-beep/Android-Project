package com.branch.messaging.data.network.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val auth_token: String
)