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

/**
 * A Slide game (PLANNING.md §5; version 3): its mode, its level, its puzzle, and its pushes as the
 * line stands, a letter each. The puzzle is stored with its game, as `games`' are: a Problem or a
 * board whole with its place in its file, or the seed the classic's and Make the 256's tiles are
 * drawn from.
 *
 * [level] is 0 for the classic and Make the 256, which have none, so that the unique index holds: a
 * NULL would let two of a day stand side by side. [practice] is `games`'. [score] and [top] follow
 * from the pushes and are written with them, so the records need not play a classic of a thousand
 * pushes again. [left] is the one fact the pushes cannot say: a free Problem or board left is lost,
 * and so is one whose way was seen.
 */
@Entity(
    tableName = "slide_games",
    indices = [Index(value = ["mode", "level", "daily_date", "practice"], unique = true)],
)
data class SlideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** `classic`, `day`, `problem` or `quotients`. */
    val mode: String,
    /** 1, 2 or 3 for a Problem and a board; 0 for the other two. */
    val level: Int,
    /** Make the 256's date and a day's Problem's or board's, as an epoch day; NULL for the classic and a free one. */
    @ColumnInfo(name = "daily_date") val dailyDate: Long?,
    /** A Problem's or a board's place in its level's file, as it was given; NULL for drawn tiles. */
    val puzzle: Int?,
    /** Its sixteen cells at the start, a space between, 0 for an empty one; NULL for drawn tiles. */
    val board: String?,
    /** A Problem's tiles to come, a space between; NULL else. */
    val queue: String?,
    /** A Problem's tile to make; NULL else. */
    val goal: Int?,
    /** A Problem's or a board's fewest pushes; NULL for drawn tiles. */
    val fewest: Int?,
    /** The file's way, a letter a push; NULL for drawn tiles. */
    val way: String?,
    /** The seed the tiles are drawn from; NULL for a Problem and a board. */
    val seed: Long?,
    /** The pushes as the line stands, `l`, `u`, `r`, `d`: an undo shortens it. */
    val pushes: String,
    /** `playing`, `won`, `lost` or `ended`. */
    val status: String,
    val left: Boolean,
    /** The sum of the tiles made. */
    val score: Int,
    /** The highest tile the game has stood on. */
    val top: Int,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "started_on") val startedOn: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
    val practice: Int,
)

/**
 * A game of the Lattice (PLANNING.md §5; version 4): its number, its level and its place on the ladder,
 * the grid itself, and its moves as the line stands, notes among them. The grid is stored with its
 * game, as the other games' puzzles are: a game begun keeps it if its file is made again. Its signs
 * are never stored: they follow from the solution.
 *
 * It has no day, and is never lost: one counted game a grid, whatever becomes of it, so the unique
 * index is on the grid's place. [practice] is 0 for it, and 1, 2… for the replays of a grid solved.
 */
@Entity(
    tableName = "lattice_games",
    indices = [Index(value = ["number", "level", "place", "practice"], unique = true)],
)
data class LatticeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** The number whose divisors fill it. */
    val number: Int,
    /** 1, 2 or 3. */
    val level: Int,
    /** The grid's among its number's and level's, from 0. */
    val place: Int,
    /** The solution, a digit a cell: the divisor's place among the number's, from 0. */
    val grid: String,
    /** The given cells, a space between; empty with none. */
    val given: String,
    /** The moves as the line stands, four characters each: an undo shortens it. */
    val moves: String,
    /** How many helps it asked for: an undo and a start again keep them. */
    val helps: Int,
    /** `playing` or `solved`. */
    val status: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "started_on") val startedOn: Long,
    /** The last move's instant; NULL while no move stands on it. */
    @ColumnInfo(name = "played_at") val playedAt: Long?,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
    val practice: Int,
)
