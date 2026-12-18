package com.callbackdev.thatsthenumber.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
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
}
