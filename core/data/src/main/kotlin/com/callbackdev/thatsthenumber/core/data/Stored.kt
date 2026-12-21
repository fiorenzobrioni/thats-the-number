package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.domain.riddle.Clues
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.ThemeMode

/**
 * The names things have on disk, in the database and in the settings file: written out one by one
 * and never an enum's own name, so that a name changed in the code cannot change what a phone has
 * already saved, or what a backup carries. Each is a contract from 0.10.0 (`StoredTest` pins them):
 * a new value takes a new name, and a name once given is never given to another.
 */
internal object Stored {
    fun of(kind: GameKind): String = when (kind) {
        GameKind.TARGET -> "target"
        GameKind.RIDDLE -> "riddle"
    }

    fun of(mode: GameMode): String = when (mode) {
        GameMode.DAILY -> "daily"
        GameMode.FREE -> "free"
        GameMode.GUIDED -> "guided"
    }

    /** A game's level, as the database keeps it (PLANNING.md §5): a number written out, never the enum's place. */
    fun of(level: Level): Int = when (level) {
        Level.BASE -> 1
        Level.INTERMEDIATE -> 2
        Level.ADVANCED -> 3
    }

    /** A level as the settings file keeps it, one a game (PLANNING.md §5). */
    fun setting(level: Level): String = when (level) {
        Level.BASE -> "base"
        Level.INTERMEDIATE -> "intermediate"
        Level.ADVANCED -> "advanced"
    }

    /** The settings file's key for the player's level at [kind]. */
    fun levelKey(kind: GameKind): String = "level_${of(kind)}"

    fun of(status: GameStatus): String = when (status) {
        GameStatus.PLAYING -> "playing"
        GameStatus.WON -> "won"
        GameStatus.LOST -> "lost"
    }

    /** A milestone (PLANNING.md §4.8), by the name the `milestones` table and a backup keep it under. */
    fun of(milestone: Milestone): String = when (milestone) {
        Milestone.SEVEN_IN_A_ROW -> "seven_in_a_row"
        Milestone.BOTH_IN_A_DAY -> "both_in_a_day"
        Milestone.WHOLE_DAY -> "whole_day"
        Milestone.NINETY_NUMBERS -> "ninety_numbers"
        Milestone.SHORTEST_WAY -> "shortest_way"
        Milestone.TILE_256 -> "tile_256"
        Milestone.TILE_512 -> "tile_512"
        Milestone.TILE_1024 -> "tile_1024"
        Milestone.TILE_2048 -> "tile_2048"
        Milestone.PERFECT_SHOT -> "perfect_shot"
        Milestone.CLEAN_SWEEP -> "clean_sweep"
    }

    fun of(operation: Operation): String = when (operation) {
        Operation.PLUS -> "+"
        Operation.MINUS -> "-"
        Operation.TIMES -> "*"
        Operation.DIVIDED -> "/"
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

    fun of(motion: Motion): String = when (motion) {
        Motion.SYSTEM -> "system"
        Motion.LESS -> "less"
        Motion.FULL -> "full"
    }

    fun of(font: AppFont): String = when (font) {
        AppFont.GOOGLE_SANS -> "google_sans"
        AppFont.INTER -> "inter"
        AppFont.SYSTEM -> "system"
    }

    fun kind(name: String): GameKind = GameKind.entries.firstOrNull { of(it) == name } ?: unknown("kind", name)

    fun mode(name: String): GameMode = GameMode.entries.firstOrNull { of(it) == name } ?: unknown("mode", name)

    fun status(name: String): GameStatus = GameStatus.entries.firstOrNull { of(it) == name } ?: unknown("status", name)

    fun milestone(name: String): Milestone =
        Milestone.entries.firstOrNull { of(it) == name } ?: unknown("milestone", name)

    fun level(number: Int): Level = Level.entries.firstOrNull { of(it) == number } ?: unknown("level", "$number")

    fun operation(sign: String): Operation =
        Operation.entries.firstOrNull { of(it) == sign } ?: unknown("operation", sign)

    /** A setting read back: null when the file holds a name this version does not know. */
    fun themeMode(name: String): ThemeMode? = ThemeMode.entries.firstOrNull { of(it) == name }

    fun palette(name: String): AppPalette? = AppPalette.entries.firstOrNull { of(it) == name }

    fun font(name: String): AppFont? = AppFont.entries.firstOrNull { of(it) == name }

    fun motion(name: String): Motion? = Motion.entries.firstOrNull { of(it) == name }

    fun levelSetting(name: String): Level? = Level.entries.firstOrNull { setting(it) == name }

    /** Target's numbers as they are kept: in the order shown, a space between. */
    fun numbers(numbers: List<Int>): String = numbers.joinToString(" ")

    fun numbers(text: String): List<Int> = text.split(' ').map { number ->
        number.toIntOrNull() ?: unknown("list of numbers", text)
    }

    /** A riddle's clues as they are kept: their ids (PLANNING.md §4.3), in the order given, a space between. */
    fun clues(clues: List<Clue>): String = clues.joinToString(" ") { Clues.id(it) }

    fun clues(text: String): List<Clue> = text.split(' ').map { id ->
        runCatching { Clues.parse(id) }.getOrNull() ?: unknown("clue", id)
    }

    // A game's own words are never guessed at: a database this version cannot read says so.
    private fun unknown(what: String, name: String): Nothing = error("no $what is stored as «$name»")
}
