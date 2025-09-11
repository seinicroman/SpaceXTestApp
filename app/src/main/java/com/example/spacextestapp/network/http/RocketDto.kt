package com.example.spacextestapp.network.http

import kotlinx.serialization.Serializable

@Serializable
data class RocketDto(
    val id: String,
    val name: String
)