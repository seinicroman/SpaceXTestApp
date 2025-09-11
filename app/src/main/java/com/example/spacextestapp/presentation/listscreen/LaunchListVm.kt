package com.example.spacextestapp.presentation.listscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spacextestapp.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.spacextestapp.domain.usecase.ObservePastLaunchesUseCase
import com.example.spacextestapp.domain.usecase.SetFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LaunchListVm @Inject constructor(
    private val observeLaunches: ObservePastLaunchesUseCase,
    private val setFavorite: SetFavoriteUseCase,
    private val observeFavIds: ObserveFavoriteIdsUseCase
) : ViewModel() {

    private val intents = MutableSharedFlow<ListIntent>(extraBufferCapacity = 64)

    private val _state = MutableStateFlow(ListState())
    val state: StateFlow<ListState> = _state.asStateFlow()

    private val _events = Channel<ListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        observeLaunches().onEach { res ->
            _state.update { state ->
                res.fold(
                    onSuccess = { it1 -> state.copy(isLoading = false, items = it1, error = null) },
                    onFailure = { state.copy(isLoading = false, error = it.message ?: "Ошибка") }
                )
            }
        }.launchIn(viewModelScope)

        observeFavIds().launchIn(viewModelScope)

        intents.onEach { intent ->
            when (intent) {
                ListIntent.Refresh -> refresh()
                is ListIntent.ToggleFavorite -> toggle(intent.id, intent.toFav)
                is ListIntent.OpenDetails -> _events.send(ListEvent.NavigateToDetails(intent.id))
            }
        }.launchIn(viewModelScope)
    }

    fun send(intent: ListIntent) { intents.tryEmit(intent) }

    private fun refresh() {
        _state.update { it.copy(isLoading = true, error = null) }
    }

    private fun toggle(id: String, toFav: Boolean) = viewModelScope.launch {
        setFavorite(id, toFav)
    }
}