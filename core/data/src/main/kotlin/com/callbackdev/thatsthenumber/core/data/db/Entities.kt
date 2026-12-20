package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * A game (PLANNING.md §5): its kind, its level, where its puzzle came from, the puzzle itself, and
 * how it stands. The puzzle is stored with its game, so a game already begun keeps it if a
 * generator changes before it is pinned; a game's state is never stored, only its moves.
 *
 * [practice] is 0 for a day's counted game and 1, 2… for the replays of a day already over, so the
 * unique index on `(kind, level, daily_date, practice)` is a game's one counted game of a level a
 * date. A free game has no `daily_date`, and SQLite's unique index lets NULLs repeat. [startedOn] is
 * the local date the game was started on, kept as it was read: an instant read again in another
 * time zone would give another date.
 *
 * [status] is kept beside the moves, in the same transaction, so a query can count the games won
 * without playing them again. [left] is the one fact the moves cannot say: a free game left is
 * lost, and so is a Target given up (PLANNING.md §4.4).
 */
@Entity(
    tableName = "games",
    indices = [Index(value = ["kind", "level", "daily_date", "practice"], unique = true)],
)
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** `target` or `riddle`. */
    val kind: String,
    /** `daily` or `free`. */
    val mode: String,
    /** 1, 2 or 3. */
    val level: Int,
    /** A daily's date, as an epoch day; NULL for a free game. */
    @ColumnInfo(name = "daily_date") val dailyDate: Long?,
    /** Target's numbers in the order shown, a space between; NULL for a riddle. */
    val numbers: String?,
    /** Target's target; the riddle's hidden number. */
    val number: Int,
    /** The riddle's clues by their ids, in the order given, a space between; NULL for Target. */
    val clues: String?,
    /** How many helps a Target asked for; 0 for a riddle. */
    val helps: Int,
    /** `playing`, `won`, `lost`. */
    val status: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "started_on") val startedOn: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
    val left: Boolean,
    val practice: Int,
)

/**
 * A step of a Target on the line, at its [position]: the two places of the table as it stood
 * then, counted from 0, and the operation by its stored sign. Undo deletes the last; start again
 * deletes them all.
 */
@Entity(
    tableName = "steps",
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
data class StepEntity(
    @ColumnInfo(name = "game_id") val gameId: Long,
    val position: Int,
    val first: Int,
    val operation: String,
    val second: Int,
)

/** A riddle's attempt, at its [position]: the number tried. */
@Entity(
    tableName = "attempts",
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
data class AttemptEntity(@ColumnInfo(name = "game_id") val gameId: Long, val position: Int, val value: Int)

/** A game with its moves, in no promised order: read together, so a watcher sees a move arrive. */
data class GameWithMoves(
    @Embedded val game: GameEntity,
    @Relation(parentColumn = "id", entityColumn = "game_id") val steps: List<StepEntity>,
    @Relation(parentColumn = "id", entityColumn = "game_id") val attempts: List<AttemptEntity>,
)

/**
 * A milestone reached (PLANNING.md §4.8, §5; version 2): its stored name and when, written in the
 * transaction that ends the game that reached it. Never deleted but by a restore, which writes the
 * file's in its place.
 */
@Entity(tableName = "milestones")
data class MilestoneEntity(@PrimaryKey val id: String, @ColumnInfo(name = "unlocked_at") val unlockedAt: Long)
