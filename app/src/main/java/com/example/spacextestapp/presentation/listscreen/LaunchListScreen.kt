package com.example.spacextestapp.presentation.listscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.spacextestapp.presentation.ErrorBox
import com.example.spacextestapp.presentation.FullscreenLoading
import com.example.spacextestapp.presentation.LaunchCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchListScreen(
    onOpenDetails: (String) -> Unit,
    onOpenFavorites: () -> Unit,
    vm: LaunchListVm = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SpaceX Launches") },
                actions = {
                    IconButton(onClick = onOpenFavorites) {
                        Icon(Icons.Filled.Star, contentDescription = "Favorites")
                    }
                }
            )
        }
    ) { pad ->
        when {
            state.isLoading -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(pad)
            ) { FullscreenLoading() }

            state.error != null -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentAlignment = Alignment.Center
            ) {
                ErrorBox(state.error!!) {
                    vm.send(
                        ListIntent.Refresh
                    )
                }
            }

            else -> LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(pad)
            ) {
                items(state.items, key = { it.id }) { item ->
                    LaunchCard(
                        title = item.name,
                        imageUrl = item.imageUrl.orEmpty(),
                        dateText = item.dateUtc,
                        modifier = Modifier,
                        onClick = {
                            vm.send(ListIntent.OpenDetails(item.id))
                        },
                        onToggleFavorite = {
                            vm.send(ListIntent.ToggleFavorite(item.id, !item.isFavorite))
                        },
                        isFavorite = item.isFavorite
                    )
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            when (ev) {
                is ListEvent.NavigateToDetails -> onOpenDetails(ev.id)
            }
        }
    }
}