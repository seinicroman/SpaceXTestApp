package com.example.spacextestapp.presentation.detailsscreen


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spacextestapp.domain.usecase.GetLaunchDetailsUseCase
import com.example.spacextestapp.domain.usecase.SetFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LaunchDetailsVm @Inject constructor(
    private val getDetails: GetLaunchDetailsUseCase,
    private val setFavorite: SetFavoriteUseCase
) : ViewModel() {

    private val intents = MutableSharedFlow<DetailsIntent>(extraBufferCapacity = 32)

    private val _state = MutableStateFlow(DetailsState())
    val state: StateFlow<DetailsState> = _state.asStateFlow()

    init {
        intents.onEach { intent ->
            when (intent) {
                is DetailsIntent.Load -> load(intent.id)
                is DetailsIntent.ToggleFavorite -> toggle(intent.id, intent.toFav)
                DetailsIntent.PlayVideo -> { }
            }
        }.launchIn(viewModelScope)
    }

    fun send(intent: DetailsIntent) { intents.tryEmit(intent) }

    private fun load(id: String) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        val res = getDetails(id)
        _state.update { st ->
            res.fold(
                onSuccess = { details ->
                    st.copy(
                        isLoading = false,
                        data = details,
                        youtubeId = extractYouTubeId(details.launch.webcast)
                    )
                },
                onFailure = { err ->
                    st.copy(isLoading = false, error = err.message ?: "Ошибка")
                }
            )
        }
    }

    private fun toggle(id: String, toFav: Boolean) = viewModelScope.launch {
        setFavorite(id, toFav)
        _state.update { st ->
            val d = st.data ?: return@update st
            st.copy(data = d.copy(launch = d.launch.copy(isFavorite = toFav)))
        }
    }
}
private fun extractYouTubeId(webcastUrl: String?): String? {
    if (webcastUrl.isNullOrBlank()) return null
    val url = webcastUrl.trim()

    Regex("""youtu\.be/([A-Za-z0-9_\-]{6,})""").find(url)?.let { return it.groupValues[1] }

    Regex("""[?&]v=([A-Za-z0-9_\-]{6,})""").find(url)?.let { return it.groupValues[1] }

    Regex("""/embed/([A-Za-z0-9_\-]{6,})""").find(url)?.let { return it.groupValues[1] }

    return null
}