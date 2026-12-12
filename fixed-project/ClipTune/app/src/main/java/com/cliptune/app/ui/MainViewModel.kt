package com.cliptune.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cliptune.app.ClipTuneApp
import com.cliptune.app.data.Song
import com.cliptune.app.data.ThemeMode
import com.cliptune.app.playback.PlayerConnection
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ClipTuneApp
    val player = PlayerConnection(application)

    val songs = app.repository.songs
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val themeMode = app.settings.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    private val _importing = MutableStateFlow(false)
    val importing = _importing.asStateFlow()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes = _storageBytes.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            player.state.first { it.connected }
            player.restore(app.repository.allSongs(), app.settings.savedPlayback())
        }
        viewModelScope.launch {
            app.repository.songs.collect { _storageBytes.value = app.repository.storageBytes() }
        }
    }

    fun import(uris: List<Uri>) {
        if (uris.isEmpty()) return
        // appScope: the import finishes even if the screen is closed.
        app.appScope.launch {
            _importing.value = true
            var added = 0
            var failed = 0
            for (uri in uris) {
                try {
                    app.repository.importAudio(uri)
                    added++
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failed++
                }
            }
            _importing.value = false
            _messages.send(
                if (failed == 0) "Imported $added song(s)"
                else "Imported $added, could not import $failed"
            )
        }
    }

    fun toggleFavorite(song: Song) {
        app.appScope.launch { app.repository.setFavorite(song.id, !song.isFavorite) }
    }

    fun delete(song: Song) {
        player.remove(song.id)
        app.appScope.launch { app.repository.delete(song) }
    }

    fun deleteAll() {
        songs.value.forEach(::delete)
    }

    fun setThemeMode(mode: ThemeMode) {
        app.appScope.launch { app.settings.setThemeMode(mode) }
    }

    override fun onCleared() {
        player.release()
    }
}
