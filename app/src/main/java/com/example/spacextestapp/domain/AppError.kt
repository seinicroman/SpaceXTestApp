package com.example.spacextestapp.domain

sealed class AppError(val message: String? = null, val cause: Throwable? = null) {
    class Network(msg: String? = null, cause: Throwable? = null) : AppError(msg, cause)
    class Http(val code: Int, msg: String? = null) : AppError(msg)
    class NotFound(msg: String? = null) : AppError(msg)
    class Unknown(msg: String? = null, cause: Throwable? = null) : AppError(msg, cause)
}