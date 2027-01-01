package com.joe2w1.onnlauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persistent storage for [LauncherConfig]. Abstracted so the ViewModel can be tested with a fake. */
interface LauncherPrefs {
    val config: Flow<LauncherConfig>

    /** Atomically reads, transforms, and writes the config. */
    suspend fun update(transform: (LauncherConfig) -> LauncherConfig)
}

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_prefs")

/** DataStore-backed [LauncherPrefs]. Favorites keep their order as a newline-joined string. */
class DataStoreLauncherPrefs(context: Context) : LauncherPrefs {
    private val store = context.applicationContext.launcherDataStore

    override val config: Flow<LauncherConfig> = store.data.map { it.toConfig() }

    override suspend fun update(transform: (LauncherConfig) -> LauncherConfig) {
        store.edit { prefs ->
            val next = transform(prefs.toConfig())
            prefs[KEY_FAVORITES] = next.favorites.joinToString(SEPARATOR)
            prefs[KEY_HIDDEN] = next.hidden
            prefs[KEY_SEEDED] = next.seeded
        }
    }

    private fun Preferences.toConfig() = LauncherConfig(
        favorites = this[KEY_FAVORITES].orEmpty().split(SEPARATOR).filter { it.isNotBlank() },
        hidden = this[KEY_HIDDEN].orEmpty(),
        seeded = this[KEY_SEEDED] ?: false,
    )

    private companion object {
        const val SEPARATOR = "\n" // package names can never contain a newline
        val KEY_FAVORITES = stringPreferencesKey("favorites")
        val KEY_HIDDEN = stringSetPreferencesKey("hidden")
        val KEY_SEEDED = booleanPreferencesKey("seeded")
    }
}
