package com.callbackdev.thatsthenumber.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.scripts.Script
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
 * What the player chose (PLANNING.md §5), in the `settings` file: the look, the phone's light or
 * dark, the dress and the typeface; from Phase 2 free play's level, a script each, and Hard. What
 * was never chosen reads as its default, and the defaults are [UserSettings]'s own.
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
            themeMode = preferences.text(THEME)?.let(Stored::themeMode) ?: defaults.themeMode,
            palette = preferences.text(PALETTE)?.let(Stored::palette) ?: defaults.palette,
            font = preferences.text(FONT)?.let(Stored::font) ?: defaults.font,
            levels = Script.entries.associateWith { script ->
                preferences.text(LEVELS.getValue(script))?.let(Stored::levelSetting) ?: defaults.level(script)
            },
            hard = preferences.asMap()[HARD] as? Boolean ?: defaults.hard,
        )
    }

    /**
     * A key's text, read by its value's type: a key holding a value of another kind (a later
     * version's, a file mended by hand) is nothing chosen, not a cast that stops the app.
     */
    private fun Preferences.text(key: Preferences.Key<String>): String? = asMap()[key] as? String

    suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[THEME] = Stored.of(mode) }
    }

    suspend fun setPalette(palette: AppPalette) {
        store.edit { it[PALETTE] = Stored.of(palette) }
    }

    suspend fun setFont(font: AppFont) {
        store.edit { it[FONT] = Stored.of(font) }
    }

    /** The level free play of [script] is played at from now on; the daily ignores it. */
    suspend fun setLevel(script: Script, level: Level) {
        store.edit { it[LEVELS.getValue(script)] = Stored.setting(level) }
    }

    /** Hard for every game not yet begun, in every script and mode (PLANNING.md §4.4). */
    suspend fun setHard(hard: Boolean) {
        store.edit { it[HARD] = hard }
    }

    private companion object {
        // The keys are the file's format, read back after an update and from a backup: never renamed.
        val THEME = stringPreferencesKey("theme")
        val PALETTE = stringPreferencesKey("palette")
        val FONT = stringPreferencesKey("font")
        val LEVELS = Script.entries.associateWith { stringPreferencesKey(Stored.levelKey(it)) }
        val HARD = booleanPreferencesKey("hard")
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
