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
    suspend fun insertRow(row: RowEntity)

    @Transaction
    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun game(id: Long): GameWithRows?

    @Transaction
    @Query("SELECT * FROM games WHERE id = :id")
    fun observeGame(id: Long): Flow<GameWithRows?>

    /** The id of a script's counted game of a date, if it was started. */
    @Query("SELECT id FROM games WHERE script = :script AND daily_date = :date AND practice = 0")
    suspend fun countedDailyId(script: String, date: Long): Long?

    @Transaction
    @Query("SELECT * FROM games WHERE script = :script AND daily_date = :date AND practice = 0")
    fun observeCountedDaily(script: String, date: Long): Flow<GameWithRows?>

    /** A date's counted games, one a script at the most. */
    @Transaction
    @Query("SELECT * FROM games WHERE daily_date = :date AND practice = 0")
    fun observeCountedDailies(date: Long): Flow<List<GameWithRows>>

    @Query("UPDATE games SET status = :status, finished_at = :finishedAt WHERE id = :id")
    suspend fun finish(id: Long, status: String, finishedAt: Long)

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COUNT(*) FROM `rows` WHERE game_id = :id")
    suspend fun rowCount(id: Long): Int

    /** A game with no row takes the Hard setting as it is now; one with a row keeps its own. */
    @Query("UPDATE games SET hard = :hard WHERE id = :id AND NOT EXISTS (SELECT 1 FROM `rows` WHERE game_id = :id)")
    suspend fun takeUp(id: Long, hard: Boolean): Int

    /** A script's free game under way, if there is one: there is one at the most. */
    @Query(
        "SELECT id FROM games WHERE script = :script AND mode = :free AND status = :playing ORDER BY id DESC LIMIT 1",
    )
    suspend fun freeUnderWayId(script: String, free: String, playing: String): Long?

    /** How many free games of a script at a level are kept, begun or ended, left ones included. */
    @Query("SELECT COUNT(*) FROM games WHERE script = :script AND mode = :free AND level = :level")
    suspend fun freeCount(script: String, free: String, level: Int): Int

    /** Every script's free game under way. */
    @Transaction
    @Query("SELECT * FROM games WHERE mode = :free AND status = :playing")
    fun observeFreeUnderWay(free: String, playing: String): Flow<List<GameWithRows>>

    /** The script of the free game begun last, whatever became of it; null before the first. */
    @Query("SELECT script FROM games WHERE mode = :free ORDER BY started_at DESC, id DESC LIMIT 1")
    fun observeLatestFreeScript(free: String): Flow<String?>

    /** A script's counted game of a date, with its rows. */
    @Transaction
    @Query("SELECT * FROM games WHERE script = :script AND daily_date = :date AND practice = 0")
    suspend fun countedDaily(script: String, date: Long): GameWithRows?

    /** The highest replay's number of a script's date; null when it has none. */
    @Query("SELECT MAX(practice) FROM games WHERE script = :script AND daily_date = :date")
    suspend fun lastPractice(script: String, date: Long): Int?

    /** A replay of a script's date still under way, the latest if ever there were two. */
    @Query(
        "SELECT id FROM games WHERE script = :script AND daily_date = :date AND practice > 0 AND status = :playing " +
            "ORDER BY practice DESC LIMIT 1",
    )
    suspend fun practiceUnderWayId(script: String, date: Long, playing: String): Long?

    /** The counted games of the dates from [from] to [to], each with how many rows it has. */
    @Query(
        "SELECT script, daily_date AS dailyDate, started_on AS startedOn, status, " +
            "(SELECT COUNT(*) FROM `rows` WHERE game_id = games.id) AS rowCount " +
            "FROM games WHERE practice = 0 AND daily_date BETWEEN :from AND :to ORDER BY daily_date, id",
    )
    fun observeCounted(from: Long, to: Long): Flow<List<CountedRow>>
}

/** A counted game as the calendar and the streaks read it: no rows, only how many there are. */
data class CountedRow(
    val script: String,
    val dailyDate: Long,
    val startedOn: Long,
    val status: String,
    val rowCount: Int,
)
