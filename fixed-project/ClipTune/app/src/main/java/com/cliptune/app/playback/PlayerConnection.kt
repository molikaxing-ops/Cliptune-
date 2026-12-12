package com.cliptune.app.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.cliptune.app.data.SavedPlayback
import com.cliptune.app.data.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlayerState(
    val connected: Boolean = false,
    val songId: Long? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0,
    val shuffle: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
)

/** The screen's remote control for PlaybackService. */
class PlayerConnection(context: Context) {

    private val _state = MutableStateFlow(PlayerState())
    val state = _state.asStateFlow()

    private var controller: MediaController? = null

    private val future = MediaController.Builder(
        context,
        SessionToken(context, ComponentName(context, PlaybackService::class.java)),
    ).buildAsync()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) = publish(player)
    }

    init {
        future.addListener(
            {
                runCatching { future.get() }.onSuccess {
                    controller = it
                    it.addListener(listener)
                    publish(it)
                }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun publish(player: Player) {
        _state.value = PlayerState(
            connected = true,
            songId = player.currentMediaItem?.mediaId?.toLongOrNull(),
            isPlaying = player.playWhenReady &&
                player.playbackState != Player.STATE_IDLE &&
                player.playbackState != Player.STATE_ENDED,
            durationMs = player.duration.coerceAtLeast(0),
            shuffle = player.shuffleModeEnabled,
            repeatMode = player.repeatMode,
        )
    }

    fun positionMs(): Long = controller?.currentPosition ?: 0

    fun play(songs: List<Song>, startIndex: Int) {
        val player = controller ?: return
        player.setMediaItems(songs.map { it.toMediaItem() }, startIndex, 0L)
        player.prepare()
        player.play()
    }

    fun shuffleAll(songs: List<Song>) {
        if (songs.isEmpty()) return
        controller?.shuffleModeEnabled = true
        play(songs, songs.indices.random())
    }

    /** Loads the last song (paused) if the player is empty. */
    fun restore(songs: List<Song>, saved: SavedPlayback) {
        val player = controller ?: return
        if (player.mediaItemCount > 0) return
        player.shuffleModeEnabled = saved.shuffle
        player.repeatMode = saved.repeatMode
        val index = songs.indexOfFirst { it.id == saved.songId }
        if (index >= 0) {
            player.setMediaItems(songs.map { it.toMediaItem() }, index, saved.positionMs)
            player.prepare()
        }
    }

    fun togglePlayPause() {
        val player = controller ?: return
        if (state.value.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            if (player.playbackState == Player.STATE_ENDED) player.seekToDefaultPosition()
            player.play()
        }
    }

    fun next() {
        controller?.seekToNext()
    }

    fun previous() {
        controller?.seekToPrevious()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
    }

    fun toggleShuffle() {
        controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    }

    fun cycleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun remove(songId: Long) {
        val player = controller ?: return
        for (index in player.mediaItemCount - 1 downTo 0) {
            if (player.getMediaItemAt(index).mediaId == songId.toString()) player.removeMediaItem(index)
        }
    }

    fun release() {
        controller?.removeListener(listener)
        MediaController.releaseFuture(future)
    }
}
