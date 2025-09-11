package com.example.spacextestapp.network.http

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

suspend inline fun <T> safeApiCall(
    json: Json,
    crossinline block: suspend () -> T
): NetworkResult<T> = try {
    val data = block()
    when (data) {
        is Collection<*> -> if (data.isEmpty()) NetworkResult.Empty else NetworkResult.Success(data as T)
        else -> NetworkResult.Success(data)
    }
} catch (ce: CancellationException) {
    throw ce
} catch (he: HttpException) {
    val parser = ErrorParser(json)
    val apiError = parser.parse(he.response()?.errorBody())
    NetworkResult.HttpFailure(he.code(), apiError)
} catch (io: IOException) {
    NetworkResult.NetworkFailure(io)
} catch (t: Throwable) {
    NetworkResult.NetworkFailure(t)
}