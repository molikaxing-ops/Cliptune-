package com.cliptune.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val filePath: String,
    val artworkPath: String?,
    val addedAt: Long,
    val lastPlayedAt: Long = 0,
    val isFavorite: Boolean = false,
)
