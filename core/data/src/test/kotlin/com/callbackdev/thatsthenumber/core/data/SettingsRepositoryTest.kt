package com.callbackdev.thatsthenumber.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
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
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The settings file (PLANNING.md §5): what was never chosen reads as its default, and what was is kept. */
class SettingsRepositoryTest {
    @get:Rule val folder = TemporaryFolder()

    private val file: File get() = folder.root.resolve("settings.preferences_pb")

    /** The settings opened on the file, used, and let go of: an app's whole life in a block. */
    private suspend fun <T> opened(use: suspend (SettingsRepository, DataStore<Preferences>) -> T): T {
        val job = Job()
        val store = settingsStore(CoroutineScope(Dispatchers.IO + job)) { file }
        try {
            return use(SettingsRepository(store), store)
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `a new player finds the phone's theme, the vivid dress and Google Sans`() = runTest {
        opened { settings, _ ->
            assertThat(settings.current()).isEqualTo(UserSettings())
            assertThat(settings.current().themeMode).isEqualTo(ThemeMode.SYSTEM)
            assertThat(settings.current().palette).isEqualTo(AppPalette.VIVID)
            assertThat(settings.current().font).isEqualTo(AppFont.GOOGLE_SANS)
        }
    }

    @Test
    fun `what is chosen is there when the app is opened again`() = runTest {
        opened { settings, _ ->
            settings.setThemeMode(ThemeMode.DARK)
            settings.setPalette(AppPalette.PAPER)
            settings.setFont(AppFont.INTER)
        }
        opened { settings, _ ->
            assertThat(settings.current()).isEqualTo(UserSettings(ThemeMode.DARK, AppPalette.PAPER, AppFont.INTER))
        }
    }

    @Test
    fun `the file holds each choice under its own key, by its stored name`() = runTest {
        opened { settings, store ->
            settings.setThemeMode(ThemeMode.LIGHT)
            settings.setPalette(AppPalette.PAPER)
            settings.setFont(AppFont.SYSTEM)
            assertThat(store.data.first().asMap().mapKeys { it.key.name }).containsExactly(
                "theme",
                "light",
                "palette",
                "paper",
                "font",
                "system",
            )
        }
    }

    @Test
    fun `the feel - the sounds and the vibration on, the motion as the phone's, until chosen`() = runTest {
        opened { settings, _ ->
            val fresh = settings.current()
            assertThat(fresh.sound).isTrue()
            assertThat(fresh.haptics).isTrue()
            assertThat(fresh.motion).isEqualTo(Motion.SYSTEM)
            assertThat(fresh.firstRunDone).isFalse()
            assertThat(fresh.riddleLessonsDone).isFalse()
            settings.setSound(false)
            settings.setHaptics(false)
            settings.setMotion(Motion.LESS)
            settings.setFirstRunDone()
            settings.setRiddleLessonsDone()
        }
        opened { settings, store ->
            val kept = settings.current()
            assertThat(kept.sound).isFalse()
            assertThat(kept.haptics).isFalse()
            assertThat(kept.motion).isEqualTo(Motion.LESS)
            assertThat(kept.firstRunDone).isTrue()
            assertThat(kept.riddleLessonsDone).isTrue()
            assertThat(store.data.first().asMap().mapKeys { it.key.name }).containsExactly(
                "sound",
                false,
                "haptics",
                false,
                "motion",
                "less",
                "first_run_done",
                true,
                "riddle_lessons_done",
                true,
            )
        }
    }

    @Test
    fun `a motion this version does not know, or a flag of another kind, is nothing chosen`() = runTest {
        opened { settings, store ->
            store.edit {
                it[stringPreferencesKey("motion")] = "reduced"
                it[stringPreferencesKey("sound")] = "off"
            }
            assertThat(settings.current().motion).isEqualTo(Motion.SYSTEM)
            assertThat(settings.current().sound).isTrue()
        }
    }

    @Test
    fun `a copy carries the feel, never the phone's two flags, and a copy without the feel reads its defaults`() =
        runTest {
            opened { settings, _ ->
                settings.setSound(false)
                settings.setMotion(Motion.FULL)
                settings.setFirstRunDone()
                val copy = settings.backup()
                assertThat(copy.sound).isFalse()
                assertThat(copy.haptics).isTrue()
                assertThat(copy.motion).isEqualTo("full")
                settings.restore(BackupSettings(theme = "dark"))
                val back = settings.current()
                assertThat(back.sound).isTrue()
                assertThat(back.motion).isEqualTo(Motion.SYSTEM)
                assertThat(back.firstRunDone).isTrue()
                settings.restore(copy.copy(motion = "reduced"))
                assertThat(settings.current().sound).isFalse()
                assertThat(settings.current().motion).isEqualTo(Motion.SYSTEM)
            }
        }

    @Test
    fun `a choice is seen as it is made, and not again when nothing changed`() = runTest {
        opened { settings, _ ->
            settings.settings.test {
                assertThat(awaitItem()).isEqualTo(UserSettings())
                settings.setPalette(AppPalette.PAPER)
                assertThat(awaitItem().palette).isEqualTo(AppPalette.PAPER)
                settings.setPalette(AppPalette.PAPER)
                settings.setFont(AppFont.INTER)
                assertThat(awaitItem()).isEqualTo(UserSettings(palette = AppPalette.PAPER, font = AppFont.INTER))
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun `a name this version does not know reads as nothing chosen, and the rest is kept`() = runTest {
        opened { settings, store ->
            store.edit {
                it[stringPreferencesKey("palette")] = "plaid"
                it[stringPreferencesKey("font")] = "inter"
                it[stringPreferencesKey("lens")] = "a later version's"
            }
            assertThat(settings.current()).isEqualTo(UserSettings(font = AppFont.INTER))
        }
    }

    @Test
    fun `a file that is not a settings file any more gives the defaults, and is written again`() = runTest {
        file.writeBytes(ByteArray(64) { 0xFF.toByte() })
        opened { settings, _ ->
            assertThat(settings.current()).isEqualTo(UserSettings())
            settings.setThemeMode(ThemeMode.DARK)
        }
        opened { settings, _ -> assertThat(settings.current().themeMode).isEqualTo(ThemeMode.DARK) }
    }

    @Test
    fun `each game is at the intermediate level until chosen`() = runTest {
        opened { settings, _ ->
            for (kind in GameKind.entries) assertThat(settings.current().level(kind)).isEqualTo(Level.INTERMEDIATE)
        }
    }

    @Test
    fun `a game's level is kept under its own key`() = runTest {
        opened { settings, store ->
            settings.setLevel(GameKind.TARGET, Level.ADVANCED)
            settings.setLevel(GameKind.RIDDLE, Level.BASE)
            assertThat(store.data.first().asMap().mapKeys { it.key.name })
                .containsExactly("level_target", "advanced", "level_riddle", "base")
        }
        opened { settings, _ ->
            assertThat(settings.current().level(GameKind.TARGET)).isEqualTo(Level.ADVANCED)
            assertThat(settings.current().level(GameKind.RIDDLE)).isEqualTo(Level.BASE)
            settings.setLevel(GameKind.TARGET, Level.INTERMEDIATE)
            assertThat(settings.current().level(GameKind.TARGET)).isEqualTo(Level.INTERMEDIATE)
            assertThat(settings.current().level(GameKind.RIDDLE)).isEqualTo(Level.BASE)
        }
    }

    @Test
    fun `Slide's Problems and Quotients have a level each, kept, copied and brought back`() = runTest {
        opened { settings, store ->
            assertThat(settings.current().level(SlideMode.PROBLEM)).isEqualTo(Level.INTERMEDIATE)
            assertThat(settings.current().level(SlideMode.QUOTIENTS)).isEqualTo(Level.INTERMEDIATE)
            settings.setLevel(SlideMode.PROBLEM, Level.ADVANCED)
            settings.setLevel(SlideMode.QUOTIENTS, Level.BASE)
            assertThat(store.data.first().asMap().mapKeys { it.key.name })
                .containsExactly("level_slide_problems", "advanced", "level_slide_quotients", "base")
        }
        opened { settings, store ->
            assertThat(settings.current().level(SlideMode.PROBLEM)).isEqualTo(Level.ADVANCED)
            assertThat(settings.current().level(SlideMode.QUOTIENTS)).isEqualTo(Level.BASE)
            assertThat(settings.current().level(GameKind.TARGET)).isEqualTo(Level.INTERMEDIATE)
            val copy = settings.backup()
            assertThat(copy.levels).containsExactly(
                "target",
                "intermediate",
                "riddle",
                "intermediate",
                "slide_problems",
                "advanced",
                "slide_quotients",
                "base",
            )
            // A copy saved before Slide has neither: both read as their default.
            settings.restore(BackupSettings(levels = mapOf("target" to "base")))
            assertThat(settings.current().level(SlideMode.PROBLEM)).isEqualTo(Level.INTERMEDIATE)
            assertThat(settings.current().level(SlideMode.QUOTIENTS)).isEqualTo(Level.INTERMEDIATE)
            settings.restore(copy)
            assertThat(settings.current().level(SlideMode.PROBLEM)).isEqualTo(Level.ADVANCED)
            assertThat(settings.current().level(SlideMode.QUOTIENTS)).isEqualTo(Level.BASE)
            store.edit { it[stringPreferencesKey("level_slide_problems")] = "expert" }
            assertThat(settings.current().level(SlideMode.PROBLEM)).isEqualTo(Level.INTERMEDIATE)
            for (mode in listOf(SlideMode.CLASSIC, SlideMode.DAY)) {
                assertThat(runCatching { settings.setLevel(mode, Level.BASE) }.exceptionOrNull())
                    .isInstanceOf(IllegalArgumentException::class.java)
            }
        }
    }

    @Test
    fun `the Lattice's notes are by hand until the app is asked for, kept, copied and brought back`() = runTest {
        opened { settings, store ->
            assertThat(settings.current().latticeNotes).isEqualTo(LatticeNotes.HAND)
            settings.setLatticeNotes(LatticeNotes.APP)
            assertThat(store.data.first().asMap().mapKeys { it.key.name }).containsExactly("lattice_notes", "app")
        }
        opened { settings, store ->
            assertThat(settings.current().latticeNotes).isEqualTo(LatticeNotes.APP)
            val copy = settings.backup()
            assertThat(copy.latticeNotes).isEqualTo("app")
            // A copy saved before the Lattice has none, and one of a later version may have another.
            for (other in listOf(copy.copy(latticeNotes = null), copy.copy(latticeNotes = "both"))) {
                settings.restore(copy)
                assertThat(settings.current().latticeNotes).isEqualTo(LatticeNotes.APP)
                settings.restore(other)
                assertThat(settings.current().latticeNotes).isEqualTo(LatticeNotes.HAND)
            }
            store.edit { it[stringPreferencesKey("lattice_notes")] = "both" }
            assertThat(settings.current().latticeNotes).isEqualTo(LatticeNotes.HAND)
        }
    }

    @Test
    fun `a level this version does not know, or a value of another kind, is nothing chosen`() = runTest {
        opened { settings, store ->
            store.edit {
                it[stringPreferencesKey("level_target")] = "expert"
                it[intPreferencesKey("level_riddle")] = 3
                it[booleanPreferencesKey("theme")] = true
            }
            val current = settings.current()
            assertThat(current.level(GameKind.TARGET)).isEqualTo(Level.INTERMEDIATE)
            assertThat(current.level(GameKind.RIDDLE)).isEqualTo(Level.INTERMEDIATE)
            assertThat(current.themeMode).isEqualTo(ThemeMode.SYSTEM)
        }
    }

    @Test
    fun `the first plan's keys are taken out of a file that has them, and the rest is kept`() = runTest {
        // A file written by a trial build of the three scripts, before this version.
        opened { _, store ->
            store.edit {
                it[stringPreferencesKey("theme")] = "dark"
                it[stringPreferencesKey("level_factors")] = "advanced"
                it[stringPreferencesKey("level_digits")] = "base"
                it[stringPreferencesKey("level_numerals")] = "base"
                it[booleanPreferencesKey("hard")] = true
            }
        }
        opened { settings, store ->
            assertThat(settings.current()).isEqualTo(UserSettings(themeMode = ThemeMode.DARK))
            assertThat(store.data.first().asMap().mapKeys { it.key.name }).containsExactly("theme", "dark")
        }
        assertThat(RETIRED_SETTINGS).containsExactly("level_factors", "level_digits", "level_numerals", "hard")
    }
}
