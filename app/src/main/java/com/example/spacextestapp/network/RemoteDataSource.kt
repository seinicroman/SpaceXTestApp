package com.example.spacextestapp.network

import com.example.spacextestapp.network.http.SpaceXApi
import com.example.spacextestapp.network.http.safeApiCall
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteDataSource @Inject constructor(
    private val api: SpaceXApi,
    private val json: Json
) {
    suspend fun launches() = safeApiCall(json) { api.getAllLaunches() }
    suspend fun rocket(id: String) = safeApiCall(json) { api.getRocket(id) }
    suspend fun payload(id: String) = safeApiCall(json) { api.getPayload(id) }
}