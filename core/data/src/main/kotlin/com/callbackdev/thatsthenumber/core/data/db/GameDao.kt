package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Insert
    suspend fun insertSteps(steps: List<StepEntity>)

    @Insert
    suspend fun insertAttempts(attempts: List<AttemptEntity>)

    @Transaction
    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun game(id: Long): GameWithMoves?

    @Transaction
    @Query("SELECT * FROM games WHERE id = :id")
    fun observeGame(id: Long): Flow<GameWithMoves?>

    /** A game's steps from [from] on, the undone ones. */
    @Query("DELETE FROM steps WHERE game_id = :id AND position >= :from")
    suspend fun deleteSteps(id: Long, from: Int)

    @Query("UPDATE games SET helps = :helps WHERE id = :id")
    suspend fun setHelps(id: Long, helps: Int)

    @Query("UPDATE games SET status = :status, finished_at = :finishedAt, `left` = :left WHERE id = :id")
    suspend fun finish(id: Long, status: String, finishedAt: Long, left: Boolean)

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun delete(id: Long)

    /** How many moves a game has: its steps and its attempts, one of the two always none. */
    @Query(
        "SELECT (SELECT COUNT(*) FROM steps WHERE game_id = :id) + (SELECT COUNT(*) FROM attempts WHERE game_id = :id)",
    )
    suspend fun moveCount(id: Long): Int

    /** The id of a game's counted game of a level and a date, if it was begun. */
    @Query("SELECT id FROM games WHERE kind = :kind AND level = :level AND daily_date = :date AND practice = 0")
    suspend fun countedDailyId(kind: String, level: Int, date: Long): Long?

    /** A game's counted game of a level and a date, with its moves. */
    @Transaction
    @Query("SELECT * FROM games WHERE kind = :kind AND level = :level AND daily_date = :date AND practice = 0")
    suspend fun countedDaily(kind: String, level: Int, date: Long): GameWithMoves?

    /** A date's counted games, one a game and a level at the most. */
    @Transaction
    @Query("SELECT * FROM games WHERE daily_date = :date AND practice = 0")
    fun observeCountedDailies(date: Long): Flow<List<GameWithMoves>>

    /** A game's free game under way, whatever its level: there is one at the most. */
    @Query("SELECT id FROM games WHERE kind = :kind AND mode = :free AND status = :playing ORDER BY id DESC LIMIT 1")
    suspend fun freeUnderWayId(kind: String, free: String, playing: String): Long?

    /** How many free games of a game at a level are kept, begun or ended, left ones included. */
    @Query("SELECT COUNT(*) FROM games WHERE kind = :kind AND mode = :free AND level = :level")
    suspend fun freeCount(kind: String, free: String, level: Int): Int

    /** Every game's free game under way. */
    @Transaction
    @Query("SELECT * FROM games WHERE mode = :free AND status = :playing")
    fun observeFreeUnderWay(free: String, playing: String): Flow<List<GameWithMoves>>

    /** The kind of the free game begun last, whatever became of it; null before the first. */
    @Query("SELECT kind FROM games WHERE mode = :free ORDER BY started_at DESC, id DESC LIMIT 1")
    fun observeLatestFreeKind(free: String): Flow<String?>

    /** The highest replay's number of a game's level and date; null when it has none. */
    @Query("SELECT MAX(practice) FROM games WHERE kind = :kind AND level = :level AND daily_date = :date")
    suspend fun lastPractice(kind: String, level: Int, date: Long): Int?

    /** A replay of a game's level and date still under way, the latest if ever there were two. */
    @Query(
        "SELECT id FROM games WHERE kind = :kind AND level = :level AND daily_date = :date AND practice > 0 " +
            "AND status = :playing ORDER BY practice DESC LIMIT 1",
    )
    suspend fun practiceUnderWayId(kind: String, level: Int, date: Long, playing: String): Long?

    /** The guided game under way (PLANNING.md §4.17), the latest if a copy ever held two; null with none. */
    @Query("SELECT id FROM games WHERE mode = :guided AND status = :playing ORDER BY id DESC LIMIT 1")
    suspend fun guidedUnderWayId(guided: String, playing: String): Long?

    /** Whether any game is kept: a phone that has one is past the first run (PLANNING.md §4.17). */
    @Query("SELECT EXISTS(SELECT 1 FROM games)")
    suspend fun hasGames(): Boolean

    /**
     * Whether a game of [kind] has ended on this phone: a phone that has played a Riddle to its end
     * is past the first Riddle's lines (PLANNING.md §4.17).
     */
    @Query("SELECT EXISTS(SELECT 1 FROM games WHERE kind = :kind AND status != :playing)")
    suspend fun hasEnded(kind: String, playing: String): Boolean

    /** How many games under way have a move, whatever their mode: one with none still waits. */
    @Query(
        "SELECT COUNT(*) FROM games WHERE status = :playing AND (" +
            "EXISTS(SELECT 1 FROM steps WHERE game_id = games.id) OR " +
            "EXISTS(SELECT 1 FROM attempts WHERE game_id = games.id))",
    )
    fun observeUnderWayCount(playing: String): Flow<Int>

    /** The counted games of the dates from [from] to [to], each with how many moves it has. */
    @Query(
        "SELECT kind, level, daily_date AS dailyDate, started_on AS startedOn, status, " +
            "(SELECT COUNT(*) FROM steps WHERE game_id = games.id) + " +
            "(SELECT COUNT(*) FROM attempts WHERE game_id = games.id) AS moves " +
            "FROM games WHERE practice = 0 AND daily_date BETWEEN :from AND :to ORDER BY daily_date, id",
    )
    fun observeCounted(from: Long, to: Long): Flow<List<CountedRow>>

    /** Every counted game (PLANNING.md §4.8): over, and not a practice, dailies and free games. */
    @Query("$RECORDS ORDER BY id")
    suspend fun records(): List<RecordRow>

    /** Every counted game, as it changes: what the progress page and the Notebook read. */
    @Query("$RECORDS ORDER BY id")
    fun observeRecords(): Flow<List<RecordRow>>

    /** Every game kept, practices and games under way among them, with its moves: what a copy holds. */
    @Transaction
    @Query("SELECT * FROM games ORDER BY id")
    suspend fun everything(): List<GameWithMoves>

    @Query("DELETE FROM games")
    suspend fun deleteAll()

    @Query("SELECT * FROM milestones")
    suspend fun milestones(): List<MilestoneEntity>

    @Query("SELECT * FROM milestones")
    fun observeMilestones(): Flow<List<MilestoneEntity>>

    @Insert
    suspend fun insertMilestones(milestones: List<MilestoneEntity>)

    @Query("DELETE FROM milestones")
    suspend fun deleteMilestones()
}

/**
 * The counted games' query: over (a status that is not `Stored`'s "playing"), not a practice, and
 * not the guided game (`Stored`'s "guided", PLANNING.md §4.17), which counts nowhere.
 */
private const val RECORDS = "SELECT id, kind, mode, level, daily_date AS dailyDate, started_on AS startedOn, number, " +
    "numbers, status, `left`, helps, finished_at AS finishedAt, " +
    "(SELECT COUNT(*) FROM steps WHERE game_id = games.id) + " +
    "(SELECT COUNT(*) FROM attempts WHERE game_id = games.id) AS moves " +
    "FROM games WHERE practice = 0 AND status != 'playing' AND mode != 'guided'"

/** A counted game as the statistics, the Notebook and the milestones read it (PLANNING.md §4.8). */
data class RecordRow(
    val id: Long,
    val kind: String,
    val mode: String,
    val level: Int,
    val dailyDate: Long?,
    val startedOn: Long,
    val number: Int,
    val numbers: String?,
    val status: String,
    val left: Boolean,
    val helps: Int,
    val finishedAt: Long?,
    val moves: Int,
)

/** A counted game as the calendar and the streaks read it: no moves, only how many there are. */
data class CountedRow(
    val kind: String,
    val level: Int,
    val dailyDate: Long,
    val startedOn: Long,
    val status: String,
    val moves: Int,
)
