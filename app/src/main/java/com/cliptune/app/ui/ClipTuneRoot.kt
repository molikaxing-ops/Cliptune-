package com.cliptune.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cliptune.app.R
import com.cliptune.app.data.Song
import com.cliptune.app.ui.components.MiniPlayer
import com.cliptune.app.ui.screens.HomeScreen
import com.cliptune.app.ui.screens.LibraryScreen
import com.cliptune.app.ui.screens.NowPlayingScreen
import com.cliptune.app.ui.screens.SettingsScreen

private enum class Tab(val label: String, val icon: Int) {
    HOME("Home", R.drawable.ic_home),
    LIBRARY("Library", R.drawable.ic_library),
    SETTINGS("Settings", R.drawable.ic_settings),
}

@Composable
fun ClipTuneRoot(viewModel: MainViewModel) {
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val playerState by viewModel.player.state.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val importing by viewModel.importing.collectAsStateWithLifecycle()
    val storageBytes by viewModel.storageBytes.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Song?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val current = songs.firstOrNull { it.id == playerState.songId }

    // The system file picker needs no storage permission.
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        viewModel.import(uris)
    }
    val onImport = { picker.launch(arrayOf("audio/*")) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbar.showSnackbar(it) }
    }

    Box {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                Column {
                    if (current != null) {
                        MiniPlayer(
                            song = current,
                            isPlaying = playerState.isPlaying,
                            onOpen = { showPlayer = true },
                            onPlayPause = viewModel.player::togglePlayPause,
                            onNext = viewModel.player::next,
                        )
                    }
                    NavigationBar {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                icon = { Icon(painterResource(item.icon), contentDescription = null) },
                                label = { Text(item.label) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                Crossfade(targetState = tab, label = "tab") { selected ->
                    when (selected) {
                        Tab.HOME -> HomeScreen(songs, onImport, viewModel.player::play)
                        Tab.LIBRARY -> LibraryScreen(
                            songs = songs,
                            currentSongId = playerState.songId,
                            onImport = onImport,
                            onPlay = viewModel.player::play,
                            onShuffle = viewModel.player::shuffleAll,
                            onFavorite = viewModel::toggleFavorite,
                            onDelete = { pendingDelete = it },
                        )
                        Tab.SETTINGS -> SettingsScreen(
                            themeMode = themeMode,
                            songCount = songs.size,
                            storageBytes = storageBytes,
                            onThemeMode = viewModel::setThemeMode,
                            onDeleteAll = viewModel::deleteAll,
                        )
                    }
                }
                if (importing) {
                    LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
                }
            }
        }

        AnimatedVisibility(
            visible = showPlayer && current != null,
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            // Remembers the song so the closing animation still has something to draw.
            var last by remember { mutableStateOf(current) }
            if (current != null) last = current
            last?.let { song ->
                NowPlayingScreen(
                    song = song,
                    state = playerState,
                    player = viewModel.player,
                    onClose = { showPlayer = false },
                    onFavorite = { viewModel.toggleFavorite(song) },
                )
            }
        }
    }

    BackHandler(enabled = showPlayer && current != null) { showPlayer = false }

    pendingDelete?.let { song ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete \"${song.title}\"?") },
            text = { Text("This removes the app's copy. Your original file is not touched.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(song)
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } },
        )
    }
}
