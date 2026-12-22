package com.callbackdev.thatsthenumber.core.domain.backup

import kotlinx.serialization.Serializable

/**
 * The backup file (PLANNING.md §4.15): what a phone holds, in a file of the app's own, the twin's
 * shape. The games as the database keeps them, with their moves in order; the milestones; the
 * settings. The Notebook and the statistics are not in it: they follow from the games.
 *
 * Every name is the one the database keeps (`Stored`, `:core:data`): a kind `target`, a level `1`,
 * an operation `+`, a clue its id. This file reads and writes the frame; whether its games can be
 * a phone's games is the data's to check (`BackupRepository.fits`), with the engine, before anything
 * is replaced.
 *
 * @property exportedAtMillis when the copy was saved, in milliseconds from the epoch, in [zone].
 * @property slide Slide's games (Phase 4): a field added, so a copy saved before has none.
 * @property lattice the Lattice's (Phase 5), a field added too.
 * @property app the version name of the app that saved it.
 */
@Serializable
data class Backup(
    val format: String = BackupCodec.FORMAT,
    val version: Int = BackupCodec.VERSION,
    val exportedAtMillis: Long,
    val zone: String,
    val app: String,
    val settings: BackupSettings = BackupSettings(),
    val games: List<BackupGame> = emptyList(),
    val milestones: List<BackupMilestone> = emptyList(),
    val slide: List<BackupSlide> = emptyList(),
    val lattice: List<BackupLattice> = emptyList(),
)

/**
 * The choices the copy carries: the look, a level a game and the feel, by their stored names. Phase
 * 3's feel came as fields added, not a version raised: a copy of 0.20.0 has none, and reads them as
 * their defaults (PLANNING.md §5). The phone's own flags, the first run and the first Riddle's
 * lines, are never in a copy.
 *
 * @property levels a game's level by its kind, `target` to `intermediate`, say; and Slide's two,
 *   `slide_problems` and `slide_quotients`.
 * @property motion `system`, `less` or `full`.
 * @property latticeNotes `hand` or `app`: who writes the Lattice's notes (Phase 5).
 */
@Serializable
data class BackupSettings(
    val theme: String? = null,
    val palette: String? = null,
    val font: String? = null,
    val levels: Map<String, String> = emptyMap(),
    val sound: Boolean? = null,
    val haptics: Boolean? = null,
    val motion: String? = null,
    val latticeNotes: String? = null,
)

/**
 * A game, as the `games` table keeps it, with its moves (PLANNING.md §5). Dates are ISO, local.
 *
 * @property numbers Target's puzzle in the order shown; null for a riddle.
 * @property clues the riddle's clue ids in the order given; null for Target.
 * @property steps Target's line: the places on the table as it stood, and the operation's sign.
 * @property attempts the riddle's numbers tried, in order.
 */
@Serializable
data class BackupGame(
    val kind: String,
    val mode: String,
    val level: Int,
    val dailyDate: String? = null,
    val numbers: List<Int>? = null,
    val number: Int,
    val clues: List<String>? = null,
    val helps: Int = 0,
    val status: String,
    val startedAtMillis: Long,
    val startedOn: String,
    val finishedAtMillis: Long? = null,
    val left: Boolean = false,
    val practice: Int = 0,
    val steps: List<BackupStep> = emptyList(),
    val attempts: List<Int> = emptyList(),
)

/** A step of Target's line: two places on the table as it stood, and the operation's stored sign. */
@Serializable
data class BackupStep(val first: Int, val operation: String, val second: Int)

/**
 * A Slide game, as the `slide_games` table keeps it (PLANNING.md §5). Dates are ISO, local; a way and
 * the pushes are a letter each, `l`, `u`, `r`, `d`.
 *
 * @property level 1, 2 or 3 for a Problem and a Quotients board; 0 for the classic and Make the 256.
 * @property puzzle a Problem's or a board's place in its file, with the puzzle itself: [board],
 *   [fewest] and [way], and a Problem's [queue] and [goal]; all null for drawn tiles.
 * @property seed the classic's and Make the 256's; null for a Problem and a board.
 */
@Serializable
data class BackupSlide(
    val mode: String,
    val level: Int = 0,
    val dailyDate: String? = null,
    val puzzle: Int? = null,
    val board: List<Int>? = null,
    val queue: List<Int>? = null,
    val goal: Int? = null,
    val fewest: Int? = null,
    val way: String? = null,
    val seed: Long? = null,
    val pushes: String = "",
    val status: String,
    val left: Boolean = false,
    val score: Int,
    val top: Int,
    val startedAtMillis: Long,
    val startedOn: String,
    val finishedAtMillis: Long? = null,
    val practice: Int = 0,
)

/**
 * A game of the Lattice, as the `lattice_games` table keeps it (PLANNING.md §5). Dates are ISO, local.
 *
 * @property number the number whose divisors fill it, with its [level] and its [place] among that
 *   level's grids, from 0.
 * @property grid its solution, a digit a cell: the divisor's place among the number's, from 0.
 * @property given the cells whose number is given.
 * @property moves four characters a move: `p`, `c`, `n` or `s`, then the row, the column and the
 *   divisor's place, `0` where a clear has none.
 * @property playedAtMillis the last move's instant; null while no move stands on it.
 */
@Serializable
data class BackupLattice(
    val number: Int,
    val level: Int,
    val place: Int,
    val grid: String,
    val given: List<Int> = emptyList(),
    val moves: String = "",
    val helps: Int = 0,
    val status: String,
    val startedAtMillis: Long,
    val startedOn: String,
    val playedAtMillis: Long? = null,
    val finishedAtMillis: Long? = null,
    val practice: Int = 0,
)

/** A milestone reached: its stored name and when. */
@Serializable
data class BackupMilestone(val id: String, val unlockedAtMillis: Long)
