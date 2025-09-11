package com.example.spacextestapp.presentation.favsscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spacextestapp.domain.usecase.ObservePastLaunchesUseCase
import com.example.spacextestapp.domain.usecase.SetFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavsVm @Inject constructor(
    observeLaunches: ObservePastLaunchesUseCase,
    private val setFavorite: SetFavoriteUseCase
) : ViewModel() {

    private val intents = MutableSharedFlow<FavsIntent>(extraBufferCapacity = 32)

    private val _state = MutableStateFlow(FavsState())
    val state: StateFlow<FavsState> = _state.asStateFlow()

    private val _events = Channel<FavsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        observeLaunches().map { res -> res.getOrElse { emptyList() }.filter { it.isFavorite } }
            .onEach { favs -> _state.update { it.copy(items = favs) } }
            .launchIn(viewModelScope)

        intents.onEach { intent ->
            when (intent) {
                FavsIntent.Refresh -> {}
                is FavsIntent.ToggleFavorite -> toggle(intent.id, intent.toFav)
                is FavsIntent.OpenDetails -> _events.send(FavsEvent.NavigateToDetails(intent.id))
            }
        }.launchIn(viewModelScope)
    }

    fun send(i: FavsIntent) { intents.tryEmit(i) }

    private fun toggle(id: String, toFav: Boolean) = viewModelScope.launch {
        setFavorite(id, toFav)
    }
}