package com.example.spacextestapp.presentation.favsscreen

import com.example.spacextestapp.domain.Launch


data class FavsState(
    val items: List<Launch> = emptyList()
)

sealed interface FavsIntent {
    data object Refresh : FavsIntent
    data class ToggleFavorite(val id: String, val toFav: Boolean) : FavsIntent
    data class OpenDetails(val id: String) : FavsIntent
}

sealed interface FavsEvent {
    data class NavigateToDetails(val id: String) : FavsEvent
}