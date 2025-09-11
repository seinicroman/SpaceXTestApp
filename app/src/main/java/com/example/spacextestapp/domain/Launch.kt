package com.example.spacextestapp.domain


data class Launch(
    val id: String,
    val name: String,
    val dateUtc: String,
    val imageUrl: String?,
    val details: String?,
    val webcast: String?,
    val wikipedia: String?,
    val isFavorite: Boolean
)