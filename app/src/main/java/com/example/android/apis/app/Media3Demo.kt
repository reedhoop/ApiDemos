/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.apis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.apis.R
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Demonstrates Media3/ExoPlayer - the modern media playback library.
 *
 * Key APIs demonstrated:
 * - ExoPlayer creation and lifecycle management
 * - MediaItem for defining media sources
 * - Playback controls: play, pause, seek, skip
 * - Volume and speed control
 * - Player state observation
 * - Progress tracking
 */
class Media3Demo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            Media3DemoScreen(onBack = { finish() })
        }
    }
}

// ── Player State ───────────────────────────────────────────────────────

enum class PlayerState { IDLE, BUFFERING, READY, ENDED }

data class MediaUiState(
    val playerState: PlayerState = PlayerState.IDLE,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val volume: Float = 1f,
    val playbackSpeed: Float = 1f,
    val errorMessage: String? = null,
)

// ── Composable UI ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Media3DemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Create ExoPlayer
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = false
        }
    }

    // Player state
    var uiState by remember { mutableStateOf(MediaUiState()) }

    // Update player state periodically
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                val state = when (playbackState) {
                    Player.STATE_IDLE -> PlayerState.IDLE
                    Player.STATE_BUFFERING -> PlayerState.BUFFERING
                    Player.STATE_READY -> PlayerState.READY
                    Player.STATE_ENDED -> PlayerState.ENDED
                    else -> PlayerState.IDLE
                }
                uiState = uiState.copy(playerState = state)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                uiState = uiState.copy(isPlaying = isPlaying)
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                uiState = uiState.copy(
                    errorMessage = error.message ?: "Unknown error",
                    playerState = PlayerState.IDLE,
                )
            }
        }
        player.addListener(listener)

        // Position update coroutine
        val updateRunnable = object : Runnable {
            override fun run() {
                if (player.playbackState == Player.STATE_READY || player.playbackState == Player.STATE_BUFFERING) {
                    uiState = uiState.copy(
                        currentPosition = player.currentPosition,
                        duration = player.duration.coerceAtLeast(0L),
                    )
                }
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this, 200)
            }
        }
        android.os.Handler(android.os.Looper.getMainLooper()).post(updateRunnable)

        onDispose {
            player.removeListener(listener)
            android.os.Handler(android.os.Looper.getMainLooper()).removeCallbacks(updateRunnable)
        }
    }

    // Lifecycle management
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> player.pause()
                Lifecycle.Event.ON_RESUME -> { /* Don't auto-resume */ }
                Lifecycle.Event.ON_DESTROY -> player.release()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.release()
        }
    }

    // Sample audio tracks
    val tracks = remember {
        listOf(
            "SoundHelix Song 1" to "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            "SoundHelix Song 2" to "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            "SoundHelix Song 3" to "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
        )
    }
    var currentTrackIndex by remember { mutableStateOf(0) }

    fun loadTrack(index: Int) {
        currentTrackIndex = index.coerceIn(0, tracks.size - 1)
        val (name, url) = tracks[currentTrackIndex]
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        uiState = uiState.copy(errorMessage = null, playerState = PlayerState.BUFFERING)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_media3_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.app_back_cd),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Overview Card
            item { Media3OverviewCard() }

            // Now Playing Card
            item {
                NowPlayingCard(
                    trackName = tracks[currentTrackIndex].first,
                    uiState = uiState,
                    onPlayPause = {
                        if (player.playbackState == Player.STATE_IDLE) {
                            loadTrack(currentTrackIndex)
                            player.playWhenReady = true
                        } else if (player.isPlaying) {
                            player.pause()
                        } else {
                            player.play()
                        }
                    },
                    onSeekBack = {
                        player.seekTo((player.currentPosition - 10000).coerceAtLeast(0))
                    },
                    onSeekForward = {
                        player.seekTo(player.currentPosition + 10000)
                    },
                    onPrevious = {
                        loadTrack((currentTrackIndex - 1).coerceAtLeast(0))
                        player.playWhenReady = true
                    },
                    onNext = {
                        loadTrack((currentTrackIndex + 1).coerceIn(0, tracks.size - 1))
                        player.playWhenReady = true
                    },
                    onSeekTo = { position ->
                        player.seekTo(position)
                    },
                )
            }

            // Volume Control
            item {
                VolumeControlCard(
                    volume = uiState.volume,
                    onVolumeChange = { vol ->
                        uiState = uiState.copy(volume = vol)
                        player.volume = vol
                    },
                )
            }

            // Speed Control
            item {
                SpeedControlCard(
                    speed = uiState.playbackSpeed,
                    onSpeedChange = { speed ->
                        uiState = uiState.copy(playbackSpeed = speed)
                        player.setPlaybackSpeed(speed)
                    },
                )
            }

            // Player State Display
            item {
                PlayerStateCard(playerState = uiState.playerState)
            }

            // Track List
            item {
                TrackListCard(
                    tracks = tracks,
                    currentIndex = currentTrackIndex,
                    onTrackSelect = { index ->
                        loadTrack(index)
                        player.playWhenReady = true
                    },
                )
            }

            // Error Display
            if (uiState.errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.app_media3_playback_error),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiState.errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = { loadTrack(currentTrackIndex) }) {
                                Text(stringResource(R.string.app_media3_retry))
                            }
                        }
                    }
                }
            }

            // Comparison Card
            item { MediaPlayerComparisonCard() }

            // Code Reference
            item { Media3CodeReferenceCard() }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ── Sub-Composables ────────────────────────────────────────────────────

@Composable
private fun Media3OverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media3_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_media3_overview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge(stringResource(R.string.app_media3_badge_adaptive))
                InfoBadge(stringResource(R.string.app_media3_badge_drm))
                InfoBadge(stringResource(R.string.app_media3_badge_custom))
                InfoBadge(stringResource(R.string.app_media3_badge_compose))
            }
        }
    }
}

@Composable
private fun InfoBadge(label: String) {
    Badge(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun NowPlayingCard(
    trackName: String,
    uiState: MediaUiState,
    onPlayPause: () -> Unit,
    onSeekBack: () -> Unit,
    onSeekForward: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Album art placeholder
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.large,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(56.dp),
                )
                if (uiState.playerState == PlayerState.BUFFERING) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = trackName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))

            // Progress bar
            val progress = if (uiState.duration > 0) {
                (uiState.currentPosition.toFloat() / uiState.duration.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Slider(
                value = progress,
                onValueChange = { fraction ->
                    if (uiState.duration > 0) {
                        onSeekTo((fraction * uiState.duration).toLong())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // Time labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDuration(uiState.currentPosition),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                )
                Text(
                    text = formatDuration(uiState.duration),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Playback controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onSeekBack) {
                    Icon(Icons.Filled.Replay10, contentDescription = "Rewind 10s", modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onPlayPause,
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                ) {
                    Icon(
                        if (uiState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onNext) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next", modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onSeekForward) {
                    Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
private fun VolumeControlCard(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media3_volume),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(volume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.width(40.dp),
                )
            }
        }
    }
}

@Composable
private fun SpeedControlCard(
    speed: Float,
    onSpeedChange: (Float) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media3_playback_speed),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { spd ->
                    FilledTonalButton(
                        onClick = { onSpeedChange(spd) },
                        colors = if (speed == spd) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            ButtonDefaults.filledTonalButtonColors()
                        },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (spd == spd.toInt().toFloat()) "${spd.toInt()}x" else "${spd}x",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerStateCard(playerState: PlayerState) {
    val stateColor = when (playerState) {
        PlayerState.IDLE -> MaterialTheme.colorScheme.outline
        PlayerState.BUFFERING -> Color(0xFFFF9800)
        PlayerState.READY -> Color(0xFF4CAF50)
        PlayerState.ENDED -> MaterialTheme.colorScheme.primary
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media3_player_state),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                PlayerState.entries.forEach { state ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    if (playerState == state) stateColor else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape,
                                ),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (playerState == state) FontWeight.Bold else FontWeight.Normal,
                            color = if (playerState == state) stateColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackListCard(
    tracks: List<Pair<String, String>>,
    currentIndex: Int,
    onTrackSelect: (Int) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media3_track_list),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            tracks.forEachIndexed { index, (name, _) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                if (index == currentIndex) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHighest,
                                shape = MaterialTheme.shapes.small,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (index == currentIndex) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (index == currentIndex) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f),
                    )
                    if (index == currentIndex) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = "Now Playing",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    FilledTonalButton(
                        onClick = { onTrackSelect(index) },
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    ) {
                        Text(stringResource(R.string.app_media3_play), style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (index < tracks.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun MediaPlayerComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media3_comparison_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            val comparisons = listOf(
                "Streaming" to Pair("Basic only", "DASH, HLS, SmoothStreaming"),
                "Adaptive Quality" to Pair("Not supported", "Auto quality switching"),
                "DRM" to Pair("Not supported", "Widevine, ClearKey"),
                "Customization" to Pair("Very limited", "Custom renderers & sources"),
                "Background Play" to Pair("Manual handling", "MediaSessionService"),
                "Compose Support" to Pair("None", "Official Compose integration"),
                "Error Handling" to Pair("Basic", "Detailed error codes"),
                "Testing" to Pair("Hard to test", "Testable architecture"),
            )
            comparisons.forEach { (feature, comparison) ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = comparison.first,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = comparison.second,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun Media3CodeReferenceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_code_reference),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Create ExoPlayer\n" +
                    "val player = ExoPlayer.Builder(context).build()\n" +
                    "\n" +
                    "// Set media item\n" +
                    "val mediaItem = MediaItem.fromUri(\n" +
                    "  \"https://example.com/audio.mp3\"\n" +
                    ")\n" +
                    "player.setMediaItem(mediaItem)\n" +
                    "player.prepare()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Playback controls\n" +
                    "player.play()       // Start playback\n" +
                    "player.pause()      // Pause playback\n" +
                    "player.seekTo(pos)  // Seek to position (ms)\n" +
                    "player.volume = 0.5f  // Set volume (0-1)\n" +
                    "player.setPlaybackSpeed(1.5f)  // Set speed",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Observe player state\n" +
                    "player.addListener(object : Player.Listener {\n" +
                    "  override fun onPlaybackStateChanged(state: Int) {\n" +
                    "    when (state) {\n" +
                    "      Player.STATE_IDLE -> { /* No media loaded */ }\n" +
                    "      Player.STATE_BUFFERING -> { /* Buffering */ }\n" +
                    "      Player.STATE_READY -> { /* Ready to play */ }\n" +
                    "      Player.STATE_ENDED -> { /* Playback complete */ }\n" +
                    "    }\n" +
                    "  }\n" +
                    "  override fun onIsPlayingChanged(isPlaying: Boolean) {\n" +
                    "    // Update play/pause button\n" +
                    "  }\n" +
                    "})",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Lifecycle management\n" +
                    "override fun onPause() {\n" +
                    "  super.onPause()\n" +
                    "  player.pause()\n" +
                    "}\n" +
                    "override fun onDestroy() {\n" +
                    "  super.onDestroy()\n" +
                    "  player.release()  // Free resources\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippet(code: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF263238),
        ),
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFFECEFF1),
            modifier = Modifier.padding(10.dp),
        )
    }
}

private fun formatDuration(ms: Long): String {
    if (ms < 0) return "0:00"
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
