package com.callbackdev.thatsthenumber.core.data

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.callbackdev.thatsthenumber.core.domain.backup.BackupSettings
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.SlideMode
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
 * dark, the dress and the typeface; the player's level, one a game (Open 37), and Slide's two
 * (Phase 4); who writes the Lattice's notes (Phase 5); the feel, the sounds, the vibration and the
 * motion (Phase 3); and the phone's two flags, the first run done and the
 * first Riddle's lines said (§4.17). What was never chosen reads as its default, and the defaults
 * are [UserSettings]'s own.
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
            slideLevels = SLIDE_LEVELS.mapValues { (mode, key) ->
                preferences.text(key)?.let(Stored::levelSetting) ?: defaults.level(mode)
            },
            latticeNotes = preferences.text(LATTICE_NOTES)?.let(Stored::latticeNotes) ?: defaults.latticeNotes,
            sound = preferences.flag(SOUND) ?: defaults.sound,
            haptics = preferences.flag(HAPTICS) ?: defaults.haptics,
            motion = preferences.text(MOTION)?.let(Stored::motion) ?: defaults.motion,
            firstRunDone = preferences.flag(FIRST_RUN_DONE) ?: defaults.firstRunDone,
            riddleLessonsDone = preferences.flag(RIDDLE_LESSONS_DONE) ?: defaults.riddleLessonsDone,
        )
    }

    /**
     * A key's text, read by its value's type: a key holding a value of another kind (a later
     * version's, a file mended by hand) is nothing chosen, not a cast that stops the app.
     */
    private fun Preferences.text(key: Preferences.Key<String>): String? = asMap()[key] as? String

    private fun Preferences.flag(key: Preferences.Key<Boolean>): Boolean? = asMap()[key] as? Boolean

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

    /** The player's level at Slide's [mode] from now on, its Problems or its Quotients (PLANNING.md §4.10). */
    suspend fun setLevel(mode: SlideMode, level: Level) {
        require(mode.leveled) { "$mode has no level" }
        store.edit { it[SLIDE_LEVELS.getValue(mode)] = Stored.setting(level) }
    }

    /** Who writes the notes in the Lattice's cells (PLANNING.md §4.11): changing it loses neither's. */
    suspend fun setLatticeNotes(notes: LatticeNotes) {
        store.edit { it[LATTICE_NOTES] = Stored.of(notes) }
    }

    /** The game's sounds (PLANNING.md §6.6), on or off. */
    suspend fun setSound(on: Boolean) {
        store.edit { it[SOUND] = on }
    }

    /** The touch under a number, a key and a refusal (PLANNING.md §7.7), on or off. */
    suspend fun setHaptics(on: Boolean) {
        store.edit { it[HAPTICS] = on }
    }

    suspend fun setMotion(motion: Motion) {
        store.edit { it[MOTION] = Stored.of(motion) }
    }

    /** The first run seen or skipped (PLANNING.md §4.17): from now on the app opens on the start page. */
    suspend fun setFirstRunDone() {
        store.edit { it[FIRST_RUN_DONE] = true }
    }

    /** The first Riddle played to its end (PLANNING.md §4.17): no Riddle says its lines again. */
    suspend fun setRiddleLessonsDone() {
        store.edit { it[RIDDLE_LESSONS_DONE] = true }
    }

    /**
     * The choices as a copy carries them (PLANNING.md §4.15): the look, a level a game, Slide's two,
     * the Lattice's notes and the feel, by their stored names. The phone's two flags stay the phone's.
     */
    suspend fun backup(): BackupSettings {
        val current = current()
        return BackupSettings(
            theme = Stored.of(current.themeMode),
            palette = Stored.of(current.palette),
            font = Stored.of(current.font),
            levels = GameKind.entries.associate { Stored.of(it) to Stored.setting(current.level(it)) } +
                SLIDE_LEVELS.keys.associate { Stored.choice(it) to Stored.setting(current.level(it)) },
            sound = current.sound,
            haptics = current.haptics,
            motion = Stored.of(current.motion),
            latticeNotes = Stored.of(current.latticeNotes),
        )
    }

    /**
     * The choices a copy brings back, in place of these. A name this version does not know is not
     * written: its setting reads as its default, as it would from the file itself; and so does a
     * choice the copy does not carry (a copy of 0.20.0 has no feel). The phone's two flags are left
     * as they are.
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
            for ((mode, key) in SLIDE_LEVELS) {
                put(key, settings.levels[Stored.choice(mode)]) { Stored.levelSetting(it) != null }
            }
            put(MOTION, settings.motion) { Stored.motion(it) != null }
            put(LATTICE_NOTES, settings.latticeNotes) { Stored.latticeNotes(it) != null }
            fun flag(key: Preferences.Key<Boolean>, on: Boolean?) {
                if (on != null) preferences[key] = on else preferences.remove(key)
            }
            flag(SOUND, settings.sound)
            flag(HAPTICS, settings.haptics)
        }
    }

    private companion object {
        // The keys are the file's format, read back after an update and from a backup: never renamed.
        val THEME = stringPreferencesKey("theme")
        val PALETTE = stringPreferencesKey("palette")
        val FONT = stringPreferencesKey("font")
        val LEVELS = GameKind.entries.associateWith { stringPreferencesKey(Stored.levelKey(it)) }
        val SLIDE_LEVELS = SlideMode.entries.filter { it.leveled }
            .associateWith { stringPreferencesKey(Stored.levelKey(it)) }
        val LATTICE_NOTES = stringPreferencesKey("lattice_notes")
        val SOUND = booleanPreferencesKey("sound")
        val HAPTICS = booleanPreferencesKey("haptics")
        val MOTION = stringPreferencesKey("motion")
        val FIRST_RUN_DONE = booleanPreferencesKey("first_run_done")
        val RIDDLE_LESSONS_DONE = booleanPreferencesKey("riddle_lessons_done")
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
