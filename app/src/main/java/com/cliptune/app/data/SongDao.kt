package com.cliptune.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<Song>>

    @Query("SELECT * FROM songs ORDER BY addedAt DESC")
    suspend fun getAll(): List<Song>

    @Insert
    suspend fun insert(song: Song): Long

    @Delete
    suspend fun delete(song: Song)

    @Query("UPDATE songs SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE songs SET lastPlayedAt = :time WHERE id = :id")
    suspend fun markPlayed(id: Long, time: Long)
}
