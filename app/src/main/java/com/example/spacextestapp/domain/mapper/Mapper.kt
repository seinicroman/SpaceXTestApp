package com.example.spacextestapp.domain.mapper

import com.example.spacextestapp.domain.Launch
import com.example.spacextestapp.network.http.LaunchDto

private fun LaunchDto.bestImage(): String? =
    links.flickr?.original?.firstOrNull()
        ?: links.patch?.large
        ?: links.patch?.small

fun LaunchDto.toDomain(isFavorite: Boolean): Launch =
    Launch(
        id = id,
        name = name,
        dateUtc = dateUtc,
        imageUrl = bestImage(),
        details = details,
        webcast = links.webcast,
        wikipedia = links.wikipedia,
        isFavorite = isFavorite
    )