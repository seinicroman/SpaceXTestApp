package com.example.spacextestapp.network.http

import retrofit2.http.GET
import retrofit2.http.Path

interface SpaceXApi {
    @GET("v4/launches") suspend fun getAllLaunches(): List<LaunchDto>
    @GET("v4/rockets/{id}") suspend fun getRocket(@Path("id") id: String): RocketDto
    @GET("v4/payloads/{id}") suspend fun getPayload(@Path("id") id: String): PayloadDto
}