package com.example.spacextestapp.presentation.detailsscreen

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.spacextestapp.utils.formatUtc
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.spacextestapp.presentation.ErrorBox
import com.example.spacextestapp.presentation.FullscreenLoading

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchDetailsScreen(
    id: String,
    onBack: () -> Unit,
    vm: LaunchDetailsVm = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { pad ->
        when {
            state.isLoading -> Box(Modifier
                .fillMaxSize()
                .padding(pad)) { FullscreenLoading() }
            state.error != null -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(pad)
            ) { ErrorBox(state.error!!) }

            state.data != null -> DetailsContent(
                st = state,
                onToggleFavorite = {
                    vm.send(
                        DetailsIntent.ToggleFavorite(
                            state.data!!.launch.id,
                            it
                        )
                    )
                },
                modifier = Modifier.padding(pad)
            )
        }
    }

    LaunchedEffect(id) {
        vm.send(DetailsIntent.Load(id))
    }
}

@Composable
private fun DetailsContent(
    st: DetailsState,
    onToggleFavorite: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val d = st.data!!
    val ctx = LocalContext.current

    LazyColumn(modifier
        .fillMaxSize()
        .padding(16.dp)) {
        item {
            st.youtubeId?.let { videoId ->
                YouTubePlayerComposable(videoId = videoId)
                Spacer(Modifier.height(12.dp))
            } ?: run {
                d.launch.webcast?.let { link ->
                    Button(
                        onClick = { ctx.startActivity(Intent(Intent.ACTION_VIEW, link.toUri())) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Смотреть на YouTube") }
                    Spacer(Modifier.height(12.dp))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = d.launch.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        d.launch.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(formatUtc(d.launch.dateUtc), style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { onToggleFavorite(!d.launch.isFavorite) }) {
                    Icon(
                        if (d.launch.isFavorite) Icons.Filled.Star else Icons.Outlined.CheckCircle,
                        contentDescription = null
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (!d.launch.details.isNullOrBlank()) {
                Text(d.launch.details, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
            }

            Text("Rocket: ${d.rocketName ?: "—"}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Payload mass: ${"%.0f".format(d.payloadMassKg)} kg",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(16.dp))

            d.launch.wikipedia?.let { link ->
                OutlinedButton(onClick = {
                    ctx.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            link.toUri()
                        )
                    )
                }) {
                    Text("Wikipedia")
                }
            }
        }
    }
}

@Composable
private fun YouTubePlayerComposable(
    videoId: String,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var player by remember { mutableStateOf<YouTubePlayer?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
    ) {
        AndroidView(
            modifier = Modifier.matchParentSize(),
            factory = { context ->
                YouTubePlayerView(context).apply {
                    lifecycleOwner.lifecycle.addObserver(this)

                    enableAutomaticInitialization = false
                    val options = IFramePlayerOptions.Builder()
                        .controls(1)
                        .build()

                    initialize(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            player = youTubePlayer
                            youTubePlayer.cueVideo(videoId, 0f)
                        }
                    }, options)
                }
            },
            update = { view -> }
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                player?.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}