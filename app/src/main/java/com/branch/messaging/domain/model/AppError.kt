package com.branch.messaging.domain.model

sealed class AppError : Exception() {
    object NetworkError : AppError()
    object AuthError : AppError()
    object ServerError : AppError()
    data class UnknownError(val throwable: Throwable) : AppError()
}