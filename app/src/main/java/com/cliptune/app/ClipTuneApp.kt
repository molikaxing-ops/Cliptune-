package com.cliptune.app

import android.app.Application
import com.cliptune.app.data.AppDatabase
import com.cliptune.app.data.MusicRepository
import com.cliptune.app.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Creates the objects that the whole app shares. */
class ClipTuneApp : Application() {
    /** Lives as long as the app process, so database writes are not cut off. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val repository by lazy { MusicRepository(this, AppDatabase.create(this).songDao()) }
    val settings by lazy { SettingsStore(this) }
}
