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
)

/**
 * The choices the copy carries: the look, a level a game and the feel, by their stored names. Phase
 * 3's feel came as fields added, not a version raised: a copy of 0.20.0 has none, and reads them as
 * their defaults (PLANNING.md §5). The phone's own flags, the first run and the first Riddle's
 * lines, are never in a copy.
 *
 * @property levels a game's level by its kind: `target` to `intermediate`, say.
 * @property motion `system`, `less` or `full`.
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

/** A milestone reached: its stored name and when. */
@Serializable
data class BackupMilestone(val id: String, val unlockedAtMillis: Long)
