package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Slide's games (PLANNING.md §5), each a row whole: its pushes are a column, not a table. */
@Dao
interface SlideDao {
    @Insert
    suspend fun insert(game: SlideEntity): Long

    @Query("SELECT * FROM slide_games WHERE id = :id")
    suspend fun game(id: Long): SlideEntity?

    /** A push, an undo or a start again: the line as it stands now, with what follows from it. */
    @Query("UPDATE slide_games SET pushes = :pushes, score = :score, top = :top WHERE id = :id")
    suspend fun setLine(id: Long, pushes: String, score: Int, top: Int)

    @Query("UPDATE slide_games SET status = :status, finished_at = :finishedAt, `left` = :left WHERE id = :id")
    suspend fun finish(id: Long, status: String, finishedAt: Long, left: Boolean)

    @Query("DELETE FROM slide_games WHERE id = :id")
    suspend fun delete(id: Long)

    /** The counted game of a mode, a level (0 for none) and a date, if it was begun. */
    @Query("SELECT * FROM slide_games WHERE mode = :mode AND level = :level AND daily_date = :date AND practice = 0")
    suspend fun counted(mode: String, level: Int, date: Long): SlideEntity?

    /** A mode's game of no day under way, the classic or a free one, whatever its level: there is one at the most. */
    @Query(
        "SELECT * FROM slide_games WHERE mode = :mode AND daily_date IS NULL AND status = :playing " +
            "ORDER BY id DESC LIMIT 1",
    )
    suspend fun underWay(mode: String, playing: String): SlideEntity?

    /** How many free games of a mode at a level are kept, begun or ended, left ones included. */
    @Query("SELECT COUNT(*) FROM slide_games WHERE mode = :mode AND level = :level AND daily_date IS NULL")
    suspend fun freeCount(mode: String, level: Int): Int

    /** The highest replay's number of a mode, a level and a date; null when it has none. */
    @Query("SELECT MAX(practice) FROM slide_games WHERE mode = :mode AND level = :level AND daily_date = :date")
    suspend fun lastPractice(mode: String, level: Int, date: Long): Int?

    /** A replay of a mode's level and date still under way, the latest if ever there were two. */
    @Query(
        "SELECT id FROM slide_games WHERE mode = :mode AND level = :level AND daily_date = :date AND practice > 0 " +
            "AND status = :playing ORDER BY practice DESC LIMIT 1",
    )
    suspend fun practiceUnderWayId(mode: String, level: Int, date: Long, playing: String): Long?

    /** Whether a counted game of one of [modes] is over, won, lost or left (PLANNING.md §4.17). */
    @Query(
        "SELECT EXISTS(SELECT 1 FROM slide_games WHERE mode IN (:modes) AND practice = 0 AND status != :playing)",
    )
    suspend fun hasEnded(modes: List<String>, playing: String): Boolean

    /** Every counted game (PLANNING.md §4.8, §4.10): over, and not a practice. */
    @Query("$SLIDE_RECORDS ORDER BY id")
    suspend fun records(): List<SlideRecordRow>

    /** Every counted game, as it changes. */
    @Query("$SLIDE_RECORDS ORDER BY id")
    fun observeRecords(): Flow<List<SlideRecordRow>>

    /** The counted games of a date that were begun, over or not, as they change. */
    @Query("SELECT * FROM slide_games WHERE daily_date = :date AND practice = 0 ORDER BY id")
    fun observeDay(date: Long): Flow<List<SlideEntity>>

    /** The games of no day under way, one a mode at the most, as they change: the classic, a free Problem, a free board. */
    @Query("SELECT * FROM slide_games WHERE daily_date IS NULL AND status = :playing ORDER BY id")
    fun observeUnderWay(playing: String): Flow<List<SlideEntity>>

    /** How many games under way have a push, whatever their mode: one with none still waits. */
    @Query("SELECT COUNT(*) FROM slide_games WHERE status = :playing AND pushes != ''")
    fun observeUnderWayCount(playing: String): Flow<Int>

    /** Every game kept, practices and games under way among them: what a copy holds. */
    @Query("SELECT * FROM slide_games ORDER BY id")
    suspend fun everything(): List<SlideEntity>

    @Query("DELETE FROM slide_games")
    suspend fun deleteAll()
}

/** The counted games' query: over (a status that is not `Stored`'s "playing"), and not a practice. */
private const val SLIDE_RECORDS = "SELECT id, mode, level, daily_date AS dailyDate, started_on AS startedOn, status, " +
    "`left`, LENGTH(pushes) AS moves, fewest, score, top, finished_at AS finishedAt " +
    "FROM slide_games WHERE practice = 0 AND status != 'playing'"

/** A counted game as Slide's records and the milestones read it: how many pushes, never which. */
data class SlideRecordRow(
    val id: Long,
    val mode: String,
    val level: Int,
    val dailyDate: Long?,
    val startedOn: Long,
    val status: String,
    val left: Boolean,
    val moves: Int,
    val fewest: Int?,
    val score: Int,
    val top: Int,
    val finishedAt: Long?,
)
