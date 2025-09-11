package com.example.spacextestapp.presentation.listscreen

import com.example.spacextestapp.domain.Launch


data class ListState(
    val isLoading: Boolean = true,
    val items: List<Launch> = emptyList(),
    val error: String? = null
)

sealed interface ListIntent {
    data object Refresh : ListIntent
    data class ToggleFavorite(val id: String, val toFav: Boolean) : ListIntent
    data class OpenDetails(val id: String) : ListIntent
}

sealed interface ListEvent {
    data class NavigateToDetails(val id: String) : ListEvent
}