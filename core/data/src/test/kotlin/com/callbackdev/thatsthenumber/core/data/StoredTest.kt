package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The names things have on disk are a contract (PLANNING.md §5): every one is pinned here as it is
 * written in a phone's database and settings file. A test that fails here is not corrected to
 * pass: a name already given stays, and a new value takes a new one.
 */
class StoredTest {
    @Test
    fun `every script, mode, status and family by the name it is stored under`() {
        assertThat(Script.entries.associateWith { Stored.of(it) }).containsExactly(
            Script.FACTORS,
            "factors",
            Script.DIGITS,
            "digits",
            Script.NUMERALS,
            "numerals",
        )
        assertThat(
            GameMode.entries.associateWith {
                Stored.of(it)
            },
        ).containsExactly(GameMode.DAILY, "daily", GameMode.FREE, "free")
        assertThat(GameStatus.entries.associateWith { Stored.of(it) }).containsExactly(
            GameStatus.PLAYING,
            "playing",
            GameStatus.WON,
            "won",
            GameStatus.LOST,
            "lost",
        )
        assertThat(Family.entries.associateWith { Stored.of(it) }).containsExactly(
            Family.MULTIPLES_OF_9, "multiples_of_9",
            Family.MULTIPLES_OF_11, "multiples_of_11",
            Family.MULTIPLES_OF_7, "multiples_of_7",
            Family.TRIANGULAR, "triangular",
            Family.SQUARES, "squares",
            Family.MULTIPLES_OF_13, "multiples_of_13",
            Family.PRIMES, "primes",
        )
        assertThat(Stored.ATTEMPT).isEqualTo("attempt")
    }

    @Test
    fun `every setting by the name it is stored under`() {
        assertThat(ThemeMode.entries.associateWith { Stored.of(it) }).containsExactly(
            ThemeMode.SYSTEM,
            "system",
            ThemeMode.LIGHT,
            "light",
            ThemeMode.DARK,
            "dark",
        )
        assertThat(AppPalette.entries.associateWith { Stored.of(it) }).containsExactly(
            AppPalette.PAPER,
            "paper",
            AppPalette.VIVID,
            "vivid",
        )
        assertThat(AppFont.entries.associateWith { Stored.of(it) }).containsExactly(
            AppFont.GOOGLE_SANS,
            "google_sans",
            AppFont.INTER,
            "inter",
            AppFont.SYSTEM,
            "system",
        )
    }

    @Test
    fun `a level is 1, 2 or 3 in the database, and its name in the settings, under a key a script`() {
        assertThat(Level.entries.associateWith { Stored.of(it) })
            .containsExactly(Level.BASE, 1, Level.INTERMEDIATE, 2, Level.ADVANCED, 3)
        assertThat(Level.entries.associateWith { Stored.setting(it) })
            .containsExactly(Level.BASE, "base", Level.INTERMEDIATE, "intermediate", Level.ADVANCED, "advanced")
        assertThat(Script.entries.associateWith { Stored.levelKey(it) }).containsExactly(
            Script.FACTORS,
            "level_factors",
            Script.DIGITS,
            "level_digits",
            Script.NUMERALS,
            "level_numerals",
        )
        for (level in Level.entries) {
            assertThat(Stored.level(Stored.of(level))).isEqualTo(level)
            assertThat(Stored.levelSetting(Stored.setting(level))).isEqualTo(level)
        }
        assertThrows(IllegalStateException::class.java) { Stored.level(0) }
        assertThrows(IllegalStateException::class.java) { Stored.level(4) }
        assertThat(Stored.levelSetting("BASE")).isNull()
        assertThat(Stored.levelSetting("expert")).isNull()
    }

    @Test
    fun `every name is read back as what it was written for`() {
        for (script in Script.entries) assertThat(Stored.script(Stored.of(script))).isEqualTo(script)
        for (mode in GameMode.entries) assertThat(Stored.mode(Stored.of(mode))).isEqualTo(mode)
        for (status in GameStatus.entries) assertThat(Stored.status(Stored.of(status))).isEqualTo(status)
        for (family in Family.entries) assertThat(Stored.family(Stored.of(family))).isEqualTo(family)
        for (mode in ThemeMode.entries) assertThat(Stored.themeMode(Stored.of(mode))).isEqualTo(mode)
        for (palette in AppPalette.entries) assertThat(Stored.palette(Stored.of(palette))).isEqualTo(palette)
        for (font in AppFont.entries) assertThat(Stored.font(Stored.of(font))).isEqualTo(font)
    }

    @Test
    fun `a game's name that is not known is an error, a setting's is nothing chosen`() {
        assertThrows(IllegalStateException::class.java) { Stored.script("runes") }
        assertThrows(IllegalStateException::class.java) { Stored.mode("DAILY") }
        assertThrows(IllegalStateException::class.java) { Stored.status("") }
        assertThrows(IllegalStateException::class.java) { Stored.family("cubes") }
        assertThat(Stored.themeMode("sepia")).isNull()
        assertThat(Stored.palette("plaid")).isNull()
        assertThat(Stored.font("GOOGLE_SANS")).isNull()
    }

    @Test
    fun `a row is its tiles as numbers, a space between`() {
        assertThat(Stored.tiles(listOf(2, 5, 7, 11, 23))).isEqualTo("2 5 7 11 23")
        assertThat(Stored.tiles(listOf(1, 0, 0, 1))).isEqualTo("1 0 0 1")
        assertThat(Stored.row("2 5 7 11 23")).containsExactly(2, 5, 7, 11, 23).inOrder()
        assertThat(Stored.row("1 0 0 1")).containsExactly(1, 0, 0, 1).inOrder()
        assertThat(Stored.row("7")).containsExactly(7)
        for (broken in listOf("", "2  5", "2 x 5", " 2 5", "2,5")) {
            assertThrows(IllegalStateException::class.java) { Stored.row(broken) }
        }
    }
}
