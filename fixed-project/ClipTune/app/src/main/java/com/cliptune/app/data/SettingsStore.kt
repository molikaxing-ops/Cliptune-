package com.cliptune.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class SavedPlayback(
    val songId: Long,
    val positionMs: Long,
    val shuffle: Boolean,
    val repeatMode: Int,
)

class SettingsStore(private val context: Context) {
    private val theme = stringPreferencesKey("theme")
    private val lastSong = longPreferencesKey("last_song")
    private val lastPosition = longPreferencesKey("last_position")
    private val shuffle = booleanPreferencesKey("shuffle")
    private val repeat = intPreferencesKey("repeat")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        ThemeMode.entries.firstOrNull { it.name == prefs[theme] } ?: ThemeMode.SYSTEM
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[theme] = mode.name }
    }

    suspend fun savePosition(songId: Long, positionMs: Long) {
        context.dataStore.edit {
            it[lastSong] = songId
            it[lastPosition] = positionMs
        }
    }

    suspend fun saveModes(shuffleOn: Boolean, repeatMode: Int) {
        context.dataStore.edit {
            it[shuffle] = shuffleOn
            it[repeat] = repeatMode
        }
    }

    suspend fun savedPlayback(): SavedPlayback {
        val prefs = context.dataStore.data.first()
        return SavedPlayback(
            songId = prefs[lastSong] ?: -1L,
            positionMs = prefs[lastPosition] ?: 0L,
            shuffle = prefs[shuffle] ?: false,
            repeatMode = prefs[repeat] ?: 0,
        )
    }
}
