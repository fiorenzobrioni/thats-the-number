package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.domain.riddle.Clues
import com.callbackdev.thatsthenumber.core.domain.slide.WayLetters
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideStatus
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

    /** Slide's modes, as the `slide_games` table and a copy keep them (PLANNING.md §5). */
    fun of(mode: SlideMode): String = when (mode) {
        SlideMode.CLASSIC -> "classic"
        SlideMode.DAY -> "day"
        SlideMode.PROBLEM -> "problem"
        SlideMode.QUOTIENTS -> "quotients"
    }

    fun of(status: SlideStatus): String = when (status) {
        SlideStatus.PLAYING -> "playing"
        SlideStatus.WON -> "won"
        SlideStatus.LOST -> "lost"
        SlideStatus.ENDED -> "ended"
    }

    /** A Slide game's level: a game's, or 0 for the classic and Make the 256, which have none. */
    fun slideLevel(level: Level?): Int = level?.let(::of) ?: 0

    /** What Slide's [mode] is called where the choices are kept, one that is played at a level. */
    fun choice(mode: SlideMode): String = when (mode) {
        SlideMode.PROBLEM -> "slide_problems"
        SlideMode.QUOTIENTS -> "slide_quotients"
        SlideMode.CLASSIC, SlideMode.DAY -> throw IllegalArgumentException("$mode has no level to choose")
    }

    /** The settings file's key for the player's level at Slide's [mode]. */
    fun levelKey(mode: SlideMode): String = "level_${choice(mode)}"

    /** A grid of the Lattice's status, as the `lattice_games` table and a copy keep it: it is never lost. */
    fun of(status: LatticeStatus): String = when (status) {
        LatticeStatus.PLAYING -> "playing"
        LatticeStatus.SOLVED -> "solved"
    }

    /** Who writes the Lattice's notes, as the settings file and a copy keep it. */
    fun of(notes: LatticeNotes): String = when (notes) {
        LatticeNotes.HAND -> "hand"
        LatticeNotes.APP -> "app"
    }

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
        Milestone.EVERY_SHAPE -> "every_shape"
        Milestone.GREAT_LATTICE -> "great_lattice"
        Milestone.HUNDRED_GRIDS -> "hundred_grids"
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

    fun slideMode(name: String): SlideMode =
        SlideMode.entries.firstOrNull { of(it) == name } ?: unknown("Slide mode", name)

    fun slideStatus(name: String): SlideStatus =
        SlideStatus.entries.firstOrNull { of(it) == name } ?: unknown("Slide status", name)

    fun latticeStatus(name: String): LatticeStatus =
        LatticeStatus.entries.firstOrNull { of(it) == name } ?: unknown("Lattice status", name)

    /** A Slide game's level read back: null for 0. */
    fun slideLevel(number: Int): Level? = if (number == 0) null else level(number)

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

    fun latticeNotes(name: String): LatticeNotes? = LatticeNotes.entries.firstOrNull { of(it) == name }

    fun levelSetting(name: String): Level? = Level.entries.firstOrNull { setting(it) == name }

    /**
     * Target's numbers as they are kept: in the order shown, a space between. A Slide board's cells
     * and a Problem's tiles to come are written the same way.
     */
    fun numbers(numbers: List<Int>): String = numbers.joinToString(" ")

    fun numbers(text: String): List<Int> = text.split(' ').map { number ->
        number.toIntOrNull() ?: unknown("list of numbers", text)
    }

    /** A riddle's clues as they are kept: their ids (PLANNING.md §4.3), in the order given, a space between. */
    fun clues(clues: List<Clue>): String = clues.joinToString(" ") { Clues.id(it) }

    fun clues(text: String): List<Clue> = text.split(' ').map { id ->
        runCatching { Clues.parse(id) }.getOrNull() ?: unknown("clue", id)
    }

    /** Slide's pushes as they are kept, a letter each: `l`, `u`, `r`, `d`, as in the files' ways. */
    fun pushes(pushes: List<Push>): String = pushes.joinToString("") { WayLetters.of(it).toString() }

    fun pushes(text: String): List<Push> = text.map { WayLetters.push(it) ?: unknown("push", it.toString()) }

    /** A grid of [number] as it is kept: a digit a cell, the divisor's place among the number's, as in its file. */
    fun solution(number: Int, solution: List<Int>): String {
        val divisors = Lattices.of(number).divisors
        return solution.joinToString("") { "${divisors.indexOf(it).also { place -> check(place in 0..9) }}" }
    }

    fun solution(number: Int, text: String): List<Int> {
        val divisors = Lattices.of(number).divisors
        return text.map { divisors.getOrNull(it - '0') ?: unknown("divisor of $number", it.toString()) }
    }

    /** A grid's given cells, a space between; nothing with none. */
    fun given(cells: Collection<Int>): String = numbers(cells.sorted())

    fun given(text: String): Set<Int> = if (text.isEmpty()) emptySet() else numbers(text).toSet()

    /**
     * The Lattice's moves on a grid of [number], as they are kept, four characters each (PLANNING.md
     * §5): `p` a number put, `c` a cell cleared, `n` a note, `s` a strike; then the row, the column and
     * the divisor's place among the number's, a digit each, `0` where a clear has none.
     */
    fun latticeMoves(number: Int, moves: List<LatticeMove>): String {
        val frame = Lattices.of(number)
        return moves.joinToString("") { move ->
            val (letter, divisor) = when (move) {
                is LatticeMove.Put -> 'p' to move.divisor
                is LatticeMove.Clear -> 'c' to frame.divisors.first()
                is LatticeMove.Note -> 'n' to move.divisor
                is LatticeMove.Strike -> 's' to move.divisor
            }
            "$letter${frame.row(move.cell)}${frame.column(move.cell)}${frame.divisors.indexOf(divisor)}"
        }
    }

    fun latticeMoves(number: Int, text: String): List<LatticeMove> {
        val frame = Lattices.of(number)
        return text.chunked(4).map { move ->
            // The row, the column and the divisor's place all count from 0 to the side.
            val places = move.drop(1).map { it - '0' }
            if (places.size != 3 || places.any { it !in 0 until frame.side }) unknown("move", move)
            val (row, column, place) = places
            val cell = row * frame.side + column
            val divisor = frame.divisors[place]
            when (move.first()) {
                'p' -> LatticeMove.Put(cell, divisor)
                'c' -> if (place == 0) LatticeMove.Clear(cell) else unknown("move", move)
                'n' -> LatticeMove.Note(cell, divisor)
                's' -> LatticeMove.Strike(cell, divisor)
                else -> unknown("move", move)
            }
        }
    }

    // A game's own words are never guessed at: a database this version cannot read says so.
    private fun unknown(what: String, name: String): Nothing = error("no $what is stored as «$name»")
}
