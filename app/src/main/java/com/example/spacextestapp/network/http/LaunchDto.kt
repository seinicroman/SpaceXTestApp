package com.example.spacextestapp.network.http

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LaunchDto(
    val id: String,
    val name: String,
    @SerialName("date_utc") val dateUtc: String,
    val details: String? = null,
    val links: LinksDto = LinksDto(),
    val rocket: String? = null,
    val payloads: List<String> = emptyList(),
    val upcoming: Boolean = false
)

@Serializable
data class LinksDto(
    val patch: PatchDto? = null,
    val flickr: FlickrDto? = null,
    val webcast: String? = null,
    val wikipedia: String? = null
)

@Serializable data class PatchDto(val small: String? = null, val large: String? = null)
@Serializable data class FlickrDto(val original: List<String> = emptyList())