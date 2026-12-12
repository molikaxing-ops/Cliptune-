package com.cliptune.app.playback

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.cliptune.app.data.Song
import java.io.File

/** Converts a database song into the object the player understands. */
fun Song.toMediaItem(): MediaItem {
    val uri = Uri.fromFile(File(filePath))
    return MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setRequestMetadata(MediaItem.RequestMetadata.Builder().setMediaUri(uri).build())
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setArtworkUri(artworkPath?.let { Uri.fromFile(File(it)) })
                .build()
        )
        .build()
}
