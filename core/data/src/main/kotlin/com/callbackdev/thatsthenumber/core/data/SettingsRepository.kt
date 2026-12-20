package com.callbackdev.thatsthenumber.core.data

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.callbackdev.thatsthenumber.core.domain.backup.BackupSettings
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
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
 * What the player chose (PLANNING.md §5), in the `settings` file: the look, the phone's light or
 * dark, the dress and the typeface; and the player's level, one a game (Open 37). What was never
 * chosen reads as its default, and the defaults are [UserSettings]'s own.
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
            levels = GameKind.entries.associateWith { kind ->
                preferences.text(LEVELS.getValue(kind))?.let(Stored::levelSetting) ?: defaults.level(kind)
            },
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

    /** The player's level at [kind] from now on: today's game opens at it, and free play is played at it. */
    suspend fun setLevel(kind: GameKind, level: Level) {
        store.edit { it[LEVELS.getValue(kind)] = Stored.setting(level) }
    }

    /** The choices as a copy carries them (PLANNING.md §4.15): the look and a level a game, by their stored names. */
    suspend fun backup(): BackupSettings {
        val current = current()
        return BackupSettings(
            theme = Stored.of(current.themeMode),
            palette = Stored.of(current.palette),
            font = Stored.of(current.font),
            levels = GameKind.entries.associate { Stored.of(it) to Stored.setting(current.level(it)) },
        )
    }

    /**
     * The choices a copy brings back, in place of these. A name this version does not know is not
     * written: its setting reads as its default, as it would from the file itself.
     */
    suspend fun restore(settings: BackupSettings) {
        store.edit { preferences ->
            fun put(key: Preferences.Key<String>, name: String?, known: (String) -> Boolean) {
                if (name != null && known(name)) preferences[key] = name else preferences.remove(key)
            }
            put(THEME, settings.theme) { Stored.themeMode(it) != null }
            put(PALETTE, settings.palette) { Stored.palette(it) != null }
            put(FONT, settings.font) { Stored.font(it) != null }
            for (kind in GameKind.entries) {
                put(LEVELS.getValue(kind), settings.levels[Stored.of(kind)]) { Stored.levelSetting(it) != null }
            }
        }
    }

    private companion object {
        // The keys are the file's format, read back after an update and from a backup: never renamed.
        val THEME = stringPreferencesKey("theme")
        val PALETTE = stringPreferencesKey("palette")
        val FONT = stringPreferencesKey("font")
        val LEVELS = GameKind.entries.associateWith { stringPreferencesKey(Stored.levelKey(it)) }
    }
}

/**
 * The first plan's keys (PLANNING.md §5), a level a script and Hard, written by trial builds that
 * were never released: no longer read, and taken out of a file that has them the first time it is
 * opened, so the file holds only what this version reads.
 */
internal val RETIRED_SETTINGS = listOf("level_factors", "level_digits", "level_numerals", "hard")

/** The migration that takes [RETIRED_SETTINGS] out of a file, once. */
internal object RetiredSettings : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        currentData.asMap().keys.any { it.name in RETIRED_SETTINGS }

    override suspend fun migrate(currentData: Preferences): Preferences {
        val kept = currentData.toMutablePreferences()
        for (key in currentData.asMap().keys) if (key.name in RETIRED_SETTINGS) kept.remove(key)
        return kept.toPreferences()
    }

    override suspend fun cleanUp() = Unit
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
    migrations = listOf(RetiredSettings),
    scope = scope,
    produceFile = file,
)
