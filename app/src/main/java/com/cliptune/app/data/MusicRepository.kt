package com.cliptune.app.data

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MusicRepository(private val context: Context, private val dao: SongDao) {

    val songs: Flow<List<Song>> = dao.observeAll()

    suspend fun allSongs(): List<Song> = dao.getAll()

    /**
     * Copies an audio file chosen by the user into the app's private storage.
     * The original file is only read. It is never changed or deleted.
     */
    suspend fun importAudio(uri: Uri): Unit = withContext(Dispatchers.IO) {
        val name = displayName(uri) ?: "Unknown"
        val extension = name.substringAfterLast('.', "").lowercase()
            .takeIf { it.length in 1..5 && it.all(Char::isLetterOrDigit) } ?: "mp3"
        val id = UUID.randomUUID().toString()
        val audio = File(folder("music"), "$id.$extension")
        var artwork: File? = null
        var saved = false
        try {
            val input = context.contentResolver.openInputStream(uri) ?: error("Cannot open the file")
            input.use { source -> audio.outputStream().use { source.copyTo(it) } }

            val reader = MediaMetadataRetriever()
            try {
                reader.setDataSource(audio.absolutePath)
                val hasAudio = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
                val duration = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 0L
                require(hasAudio != null && duration > 0) { "This is not a playable audio file" }

                reader.embeddedPicture?.let { bytes ->
                    artwork = File(folder("artwork"), "$id.img").apply { writeBytes(bytes) }
                }
                dao.insert(
                    Song(
                        title = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                            ?.takeIf { it.isNotBlank() } ?: name.substringBeforeLast('.'),
                        artist = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                            ?.takeIf { it.isNotBlank() } ?: "Unknown artist",
                        durationMs = duration,
                        filePath = audio.absolutePath,
                        artworkPath = artwork?.absolutePath,
                        addedAt = System.currentTimeMillis(),
                    )
                )
                saved = true
            } finally {
                reader.release()
            }
        } finally {
            // Do not leave half-imported files behind.
            if (!saved) {
                audio.delete()
                artwork?.delete()
            }
        }
    }

    /** Removes the app's own copy of a song. */
    suspend fun delete(song: Song): Unit = withContext(Dispatchers.IO) {
        dao.delete(song)
        File(song.filePath).delete()
        song.artworkPath?.let { File(it).delete() }
    }

    suspend fun setFavorite(id: Long, favorite: Boolean) = dao.setFavorite(id, favorite)

    suspend fun markPlayed(id: Long) = dao.markPlayed(id, System.currentTimeMillis())

    suspend fun storageBytes(): Long = withContext(Dispatchers.IO) {
        listOf("music", "artwork").sumOf { name ->
            folder(name).listFiles()?.sumOf { it.length() } ?: 0L
        }
    }

    private fun folder(name: String) = File(context.filesDir, name).apply { mkdirs() }

    private fun displayName(uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
}
