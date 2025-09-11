package com.example.spacextestapp.network.http

sealed class NetworkResult<out T> {
    data class Success<T>(val data: T, val code: Int = 200) : NetworkResult<T>()
    data class HttpFailure(val code: Int, val error: ApiError?) : NetworkResult<Nothing>()
    data class NetworkFailure(val throwable: Throwable) : NetworkResult<Nothing>()
    data object Empty : NetworkResult<Nothing>()
}