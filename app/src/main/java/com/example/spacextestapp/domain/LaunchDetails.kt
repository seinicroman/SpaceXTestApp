package com.example.spacextestapp.domain

data class LaunchDetails(
    val launch: Launch,
    val rocketName: String?,
    val payloadMassKg: Double
)