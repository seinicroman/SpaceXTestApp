package com.example.spacextestapp.network.http

import java.util.concurrent.TimeUnit

object HttpConfig {
    const val BASE_URL = "https://api.spacexdata.com/"
    const val HEADER_ACCEPT = "Accept"
    const val MIME_JSON = "application/json"

    val CONNECT_TIMEOUT = 15L to TimeUnit.SECONDS
    val READ_TIMEOUT = 30L to TimeUnit.SECONDS
    val WRITE_TIMEOUT = 30L to TimeUnit.SECONDS
}