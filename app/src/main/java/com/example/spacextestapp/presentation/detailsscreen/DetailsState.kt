package com.example.spacextestapp.presentation.detailsscreen

import com.example.spacextestapp.domain.LaunchDetails


data class DetailsState(
    val isLoading: Boolean = true,
    val data: LaunchDetails? = null,
    val error: String? = null,
    val youtubeId: String? = null
)

sealed interface DetailsIntent {
    data class Load(val id: String) : DetailsIntent
    data class ToggleFavorite(val id: String, val toFav: Boolean) : DetailsIntent
    data object PlayVideo : DetailsIntent
}
