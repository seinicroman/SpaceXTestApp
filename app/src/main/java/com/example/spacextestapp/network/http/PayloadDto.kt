package com.example.spacextestapp.network.http

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PayloadDto(
    val id: String,
    @SerialName("mass_kg") val massKg: Double? = null
)