package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * The names things have on disk, in the database and in the settings file: written out one by one
 * and never an enum's own name, so that a name changed in the code cannot change what a phone has
 * already saved, or what a backup carries. Each is a contract from 1.0.0 (`StoredTest` pins them):
 * a new value takes a new name, and a name once given is never given to another.
 */
internal object Stored {
    /** A row that is an attempt; a hint's kinds come with Phase 3. */
    const val ATTEMPT = "attempt"

    fun of(script: Script): String = when (script) {
        Script.FACTORS -> "factors"
        Script.DIGITS -> "digits"
        Script.NUMERALS -> "numerals"
    }

    fun of(mode: GameMode): String = when (mode) {
        GameMode.DAILY -> "daily"
        GameMode.FREE -> "free"
    }

    /**
     * A game's level, as the database keeps it (PLANNING.md §5): a number written out, never the
     * enum's place. A daily keeps none, and is read as the intermediate level.
     */
    fun of(level: Level): Int = when (level) {
        Level.BASE -> 1
        Level.INTERMEDIATE -> 2
        Level.ADVANCED -> 3
    }

    /** A level as the settings file keeps it, one a script (PLANNING.md §5). */
    fun setting(level: Level): String = when (level) {
        Level.BASE -> "base"
        Level.INTERMEDIATE -> "intermediate"
        Level.ADVANCED -> "advanced"
    }

    /** The settings file's key for [script]'s level in free play. */
    fun levelKey(script: Script): String = "level_${of(script)}"

    fun of(status: GameStatus): String = when (status) {
        GameStatus.PLAYING -> "playing"
        GameStatus.WON -> "won"
        GameStatus.LOST -> "lost"
    }

    fun of(family: Family): String = when (family) {
        Family.MULTIPLES_OF_9 -> "multiples_of_9"
        Family.MULTIPLES_OF_11 -> "multiples_of_11"
        Family.MULTIPLES_OF_7 -> "multiples_of_7"
        Family.TRIANGULAR -> "triangular"
        Family.SQUARES -> "squares"
        Family.MULTIPLES_OF_13 -> "multiples_of_13"
        Family.PRIMES -> "primes"
    }

    fun of(mode: ThemeMode): String = when (mode) {
        ThemeMode.SYSTEM -> "system"
        ThemeMode.LIGHT -> "light"
        ThemeMode.DARK -> "dark"
    }

    fun of(palette: AppPalette): String = when (palette) {
        AppPalette.PAPER -> "paper"
        AppPalette.VIVID -> "vivid"
    }

    fun of(font: AppFont): String = when (font) {
        AppFont.GOOGLE_SANS -> "google_sans"
        AppFont.INTER -> "inter"
        AppFont.SYSTEM -> "system"
    }

    fun script(name: String): Script = Script.entries.firstOrNull { of(it) == name } ?: unknown("script", name)

    fun mode(name: String): GameMode = GameMode.entries.firstOrNull { of(it) == name } ?: unknown("mode", name)

    fun status(name: String): GameStatus = GameStatus.entries.firstOrNull { of(it) == name } ?: unknown("status", name)

    fun level(number: Int): Level = Level.entries.firstOrNull { of(it) == number } ?: unknown("level", "$number")

    fun family(name: String): Family = Family.entries.firstOrNull { of(it) == name } ?: unknown("family", name)

    /** A setting read back: null when the file holds a name this version does not know. */
    fun themeMode(name: String): ThemeMode? = ThemeMode.entries.firstOrNull { of(it) == name }

    fun palette(name: String): AppPalette? = AppPalette.entries.firstOrNull { of(it) == name }

    fun font(name: String): AppFont? = AppFont.entries.firstOrNull { of(it) == name }

    fun levelSetting(name: String): Level? = Level.entries.firstOrNull { setting(it) == name }

    /** A row as it is kept: its tiles as numbers, a space between. */
    fun tiles(row: List<Int>): String = row.joinToString(" ")

    fun row(tiles: String): List<Int> = tiles.split(' ').map { tile ->
        tile.toIntOrNull() ?: error("a row was stored as «$tiles»")
    }

    // A game's own words are never guessed at: a database this version cannot read says so.
    private fun unknown(what: String, name: String): Nothing = error("no $what is stored as «$name»")
}
