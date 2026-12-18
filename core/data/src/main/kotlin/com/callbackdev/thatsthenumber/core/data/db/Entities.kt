package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * A game (PLANNING.md §5). The marks are never stored: they follow from the hidden number and the
 * rows. The [hidden] number is stored with its game, so a game already played keeps its number if
 * an order changes before it is pinned. [status] is kept beside the rows, in the same transaction,
 * so a query can count the games found without playing them again.
 *
 * [practice] is 0 for a daily's counted game and 1, 2… for the replays of a day already finished
 * (Phase 2), so the unique index on `(script, daily_date, practice)` is a script's one counted
 * game of a date. A game that is no daily has no `daily_date`, and SQLite's unique index lets
 * NULLs repeat. [startedOn] is the local date the game was started on, kept as it was read: an
 * instant read again in another time zone would give another date.
 *
 * [level], [hard] and [practice] are written from Phase 2: they are in the first schema so that
 * none of them costs a migration.
 */
@Entity(
    tableName = "games",
    indices = [Index(value = ["script", "daily_date", "practice"], unique = true)],
)
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** `factors`, `digits` or `numerals`. */
    val script: String,
    /** `daily`; the archive's and free play's from Phase 2. */
    val mode: String,
    /** A daily's date, as an epoch day. */
    @ColumnInfo(name = "daily_date") val dailyDate: Long?,
    /** Free play's level, from Phase 2. */
    val level: Int?,
    /** The family of a game of Digits, by its stored name. */
    val family: String?,
    /** The hidden number. */
    val hidden: Long,
    val tiles: Int,
    val attempts: Int,
    val hard: Boolean,
    /** `playing`, `won`, `lost`. */
    val status: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "started_on") val startedOn: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
    val practice: Int,
)

/**
 * A row of a game, at its [position] among the game's rows. [tiles] is the row as the engine holds
 * it, its tiles as numbers with a space between: a prime, a digit, or a numeral's letter by its
 * place in `IVXLCDM`. [kind] is `attempt`; a hint's kinds come with Phase 3.
 */
@Entity(
    tableName = "rows",
    primaryKeys = ["game_id", "position"],
    foreignKeys = [
        ForeignKey(
            entity = GameEntity::class,
            parentColumns = ["id"],
            childColumns = ["game_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class RowEntity(
    @ColumnInfo(name = "game_id") val gameId: Long,
    val position: Int,
    val kind: String,
    val tiles: String,
)

/** A game with its rows, in no promised order: read together, so a watcher sees a row arrive. */
data class GameWithRows(
    @Embedded val game: GameEntity,
    @Relation(parentColumn = "id", entityColumn = "game_id") val rows: List<RowEntity>,
)
