package com.example.spacextestapp.network.http

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val error: String? = null,
    val message: String? = null,
    val code: Int? = null
) {
    val readable: String get() = message ?: error ?: "Unknown API error"
}