package com.callbackdev.thatsthenumber.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException
import javax.inject.Inject

/**
 * What the player chose (PLANNING.md §5), in the `settings` file: in Phase 1 the look, the phone's
 * light or dark, the dress and the typeface. What was never chosen reads as its default, and the
 * defaults are [UserSettings]'s own.
 *
 * A setting is never a reason to stop: a name this version does not know reads as its default, and
 * so does a file that cannot be read.
 */
class SettingsRepository @Inject constructor(private val store: DataStore<Preferences>) {
    val settings: Flow<UserSettings> = store.data
        .catch { failure -> if (failure is IOException) emit(emptyPreferences()) else throw failure }
        .map(::settingsOf)
        .distinctUntilChanged()

    suspend fun current(): UserSettings = settings.first()

    private fun settingsOf(preferences: Preferences): UserSettings {
        val defaults = UserSettings()
        return UserSettings(
            themeMode = preferences[THEME]?.let(Stored::themeMode) ?: defaults.themeMode,
            palette = preferences[PALETTE]?.let(Stored::palette) ?: defaults.palette,
            font = preferences[FONT]?.let(Stored::font) ?: defaults.font,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[THEME] = Stored.of(mode) }
    }

    suspend fun setPalette(palette: AppPalette) {
        store.edit { it[PALETTE] = Stored.of(palette) }
    }

    suspend fun setFont(font: AppFont) {
        store.edit { it[FONT] = Stored.of(font) }
    }

    private companion object {
        // The keys are the file's format, read back after an update and from a backup: never renamed.
        val THEME = stringPreferencesKey("theme")
        val PALETTE = stringPreferencesKey("palette")
        val FONT = stringPreferencesKey("font")
    }
}

/** The settings file's name: `files/datastore/settings.preferences_pb`, the one the backup's allowlist carries. */
const val SETTINGS_FILE = "settings"

/**
 * The settings' store on [file]. A file that is not a settings file any more (a write cut short,
 * a disk's fault) is replaced by an empty one, and the player finds the defaults: the alternative
 * is an app that no longer opens.
 */
internal fun settingsStore(
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
    file: () -> File,
): DataStore<Preferences> = PreferenceDataStoreFactory.create(
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    scope = scope,
    produceFile = file,
)
