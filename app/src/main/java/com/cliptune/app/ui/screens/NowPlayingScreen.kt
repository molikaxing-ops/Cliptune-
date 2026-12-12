package com.cliptune.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.media3.common.Player
import com.cliptune.app.R
import com.cliptune.app.data.Song
import com.cliptune.app.playback.PlayerConnection
import com.cliptune.app.playback.PlayerState
import com.cliptune.app.ui.components.AppIconButton
import com.cliptune.app.ui.components.Artwork
import com.cliptune.app.ui.components.formatTime
import com.cliptune.app.ui.components.rememberArtwork
import kotlinx.coroutines.delay

@Composable
fun NowPlayingScreen(
    song: Song,
    state: PlayerState,
    player: PlayerConnection,
    onClose: () -> Unit,
    onFavorite: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val bitmap = rememberArtwork(song.artworkPath, 64)
    val accent = remember(bitmap) { bitmap?.let(::averageColor) }
    val top by animateColorAsState(
        targetValue = (accent ?: colors.primary).copy(alpha = 0.45f),
        animationSpec = tween(600),
        label = "background",
    )

    val position by produceState(0L, song.id, state.isPlaying) {
        while (true) {
            value = player.positionMs()
            delay(300)
        }
    }
    var dragged by remember(song.id) { mutableStateOf<Float?>(null) }
    val duration = state.durationMs.takeIf { it > 0 } ?: song.durationMs
    val shownPosition = dragged?.toLong() ?: position

    // Surface also stops touches from reaching the screen underneath.
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(top, colors.background)))
        ) {
            val artSize = min(maxWidth - 64.dp, maxHeight * 0.42f)
            Column(
                modifier = Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth()) {
                    AppIconButton(R.drawable.ic_collapse, "Close player", onClose, Modifier.align(Alignment.CenterStart))
                    Text("Now playing", style = MaterialTheme.typography.titleSmall, modifier = Modifier.align(Alignment.Center))
                    AppIconButton(
                        if (song.isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border,
                        if (song.isFavorite) "Remove from favorites" else "Add to favorites",
                        onFavorite,
                        Modifier.align(Alignment.CenterEnd),
                        tint = if (song.isFavorite) colors.primary else colors.onSurface,
                    )
                }
                Spacer(Modifier.weight(1f))
                Artwork(song.artworkPath, Modifier.size(artSize), shape = MaterialTheme.shapes.large, targetSize = 1000)
                Spacer(Modifier.weight(1f))
                Text(
                    song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(song.artist, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(16.dp))
                Slider(
                    value = shownPosition.coerceIn(0, duration).toFloat(),
                    onValueChange = { dragged = it },
                    onValueChangeFinished = {
                        dragged?.let { player.seekTo(it.toLong()) }
                        dragged = null
                    },
                    valueRange = 0f..duration.coerceAtLeast(1).toFloat(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatTime(shownPosition), style = MaterialTheme.typography.labelMedium)
                    Text(formatTime(duration), style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIconButton(
                        R.drawable.ic_shuffle,
                        if (state.shuffle) "Turn shuffle off" else "Turn shuffle on",
                        player::toggleShuffle,
                        tint = if (state.shuffle) colors.primary else colors.onSurface.copy(alpha = 0.45f),
                    )
                    AppIconButton(R.drawable.ic_previous, "Previous", player::previous, Modifier.size(56.dp))
                    FilledIconButton(onClick = player::togglePlayPause, modifier = Modifier.size(76.dp)) {
                        Icon(
                            painterResource(if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    AppIconButton(R.drawable.ic_next, "Next", player::next, Modifier.size(56.dp))
                    AppIconButton(
                        if (state.repeatMode == Player.REPEAT_MODE_ONE) R.drawable.ic_repeat_one else R.drawable.ic_repeat,
                        "Change repeat mode",
                        player::cycleRepeat,
                        tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) colors.primary else colors.onSurface.copy(alpha = 0.45f),
                    )
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

private fun averageColor(bitmap: Bitmap): Color {
    var red = 0L
    var green = 0L
    var blue = 0L
    var count = 0
    val stepX = (bitmap.width / 16).coerceAtLeast(1)
    val stepY = (bitmap.height / 16).coerceAtLeast(1)
    for (x in 0 until bitmap.width step stepX) {
        for (y in 0 until bitmap.height step stepY) {
            val pixel = bitmap.getPixel(x, y)
            red += android.graphics.Color.red(pixel)
            green += android.graphics.Color.green(pixel)
            blue += android.graphics.Color.blue(pixel)
            count++
        }
    }
    return Color((red / count).toInt(), (green / count).toInt(), (blue / count).toInt())
}
