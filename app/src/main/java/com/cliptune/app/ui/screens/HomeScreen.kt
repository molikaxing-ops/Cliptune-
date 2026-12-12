package com.cliptune.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cliptune.app.data.Song
import com.cliptune.app.ui.components.Artwork
import java.util.Calendar

@Composable
fun HomeScreen(
    songs: List<Song>,
    onImport: () -> Unit,
    onPlay: (List<Song>, Int) -> Unit,
) {
    val recentlyPlayed = remember(songs) {
        songs.filter { it.lastPlayedAt > 0 }.sortedByDescending { it.lastPlayedAt }.take(10)
    }
    val recentlyImported = remember(songs) { songs.take(10) }
    val favorites = remember(songs) { songs.filter { it.isFavorite } }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            val colors = MaterialTheme.colorScheme
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.secondaryContainer)))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(greeting, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                Text(
                    if (songs.isEmpty()) "Add audio files from your phone to start listening."
                    else "${songs.size} song(s) ready to play offline.",
                    color = colors.onPrimaryContainer,
                )
                Button(onClick = onImport) { Text("Import audio") }
            }
        }
        shelf("Recently played", recentlyPlayed, onPlay)
        shelf("Recently imported", recentlyImported, onPlay)
        shelf("Favorite songs", favorites, onPlay)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.shelf(
    title: String,
    songs: List<Song>,
    onPlay: (List<Song>, Int) -> Unit,
) {
    if (songs.isEmpty()) return
    item {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                Column(Modifier.width(136.dp).clickable { onPlay(songs, index) }) {
                    Artwork(
                        song.artworkPath,
                        Modifier.fillMaxWidth().aspectRatio(1f),
                        shape = MaterialTheme.shapes.medium,
                        targetSize = 400,
                    )
                    Text(song.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
                    Text(song.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
