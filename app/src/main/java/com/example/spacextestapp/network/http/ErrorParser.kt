package com.example.spacextestapp.network.http

import kotlinx.serialization.json.Json
import okhttp3.ResponseBody


class ErrorParser(private val json: Json) {
    fun parse(body: ResponseBody?): ApiError? =
        try {
            body?.use { json.decodeFromString(ApiError.serializer(), it.string()) }
        } catch (_: Throwable) {
            null
        }
}