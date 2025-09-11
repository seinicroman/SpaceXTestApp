package com.example.spacextestapp.presentation.favsscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.spacextestapp.presentation.LaunchCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onOpenDetails: (String) -> Unit,
    vm: FavsVm = hiltViewModel()
) {
    val st by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorites") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                }
            )
        }
    ) { pad ->
        if (st.items.isEmpty()) Box(Modifier.fillMaxSize().padding(pad)) {
            Text("Пусто", modifier = Modifier.padding(24.dp))
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(pad)) {
                items(st.items, key = { it.id }) { item ->
                    LaunchCard(
                        title = item.name,
                        imageUrl = item.imageUrl.orEmpty(),
                        dateText = item.dateUtc,
                        modifier = Modifier,
                        onClick = {
                            vm.send(FavsIntent.OpenDetails(item.id))
                        },
                        onToggleFavorite = {
                            vm.send(FavsIntent.ToggleFavorite(item.id, false))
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
                is FavsEvent.NavigateToDetails -> onOpenDetails(ev.id)
            }
        }
    }
}