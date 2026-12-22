package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** The Lattice's games (PLANNING.md §5), each a row whole: its moves are a column, not a table. */
@Dao
interface LatticeDao {
    @Insert
    suspend fun insert(game: LatticeEntity): Long

    @Query("SELECT * FROM lattice_games WHERE id = :id")
    suspend fun game(id: Long): LatticeEntity?

    /** A move, an undo, a start again or a help: the line as it stands now, and when it was last played. */
    @Query("UPDATE lattice_games SET moves = :moves, helps = :helps, played_at = :playedAt WHERE id = :id")
    suspend fun setLine(id: Long, moves: String, helps: Int, playedAt: Long?)

    @Query("UPDATE lattice_games SET status = :status, finished_at = :finishedAt WHERE id = :id")
    suspend fun finish(id: Long, status: String, finishedAt: Long)

    /** A grid's counted game, if it was begun. */
    @Query(
        "SELECT * FROM lattice_games WHERE number = :number AND level = :level AND place = :place AND practice = 0",
    )
    suspend fun counted(number: Int, level: Int, place: Int): LatticeEntity?

    /** The highest replay's number of a grid; null when it has none, not even its counted game. */
    @Query("SELECT MAX(practice) FROM lattice_games WHERE number = :number AND level = :level AND place = :place")
    suspend fun lastPractice(number: Int, level: Int, place: Int): Int?

    /** A replay of a grid still under way, the latest if ever there were two. */
    @Query(
        "SELECT id FROM lattice_games WHERE number = :number AND level = :level AND place = :place " +
            "AND practice > 0 AND status = :playing ORDER BY practice DESC LIMIT 1",
    )
    suspend fun practiceUnderWayId(number: Int, level: Int, place: Int, playing: String): Long?

    /** Every counted game, solved or not, without its grid and its moves: how the ladder stands. */
    @Query(
        "SELECT id, number, level, place, helps, status, played_at AS playedAt " +
            "FROM lattice_games WHERE practice = 0 ORDER BY id",
    )
    fun observeLadder(): Flow<List<LatticeStandingRow>>

    /** The numbers with a counted grid solved (PLANNING.md §4.17). */
    @Query("SELECT DISTINCT number FROM lattice_games WHERE practice = 0 AND status != :playing")
    suspend fun solvedNumbers(playing: String): List<Int>

    /** Every counted grid (PLANNING.md §4.8, §4.11): solved, and not a practice. */
    @Query("$LATTICE_RECORDS ORDER BY id")
    suspend fun records(): List<LatticeRecordRow>

    /** Every counted grid, as they change. */
    @Query("$LATTICE_RECORDS ORDER BY id")
    fun observeRecords(): Flow<List<LatticeRecordRow>>

    /** How many games under way have a move, practices among them: one with none still waits. */
    @Query("SELECT COUNT(*) FROM lattice_games WHERE status = :playing AND moves != ''")
    fun observeUnderWayCount(playing: String): Flow<Int>

    /** Every game kept, practices and games under way among them: what a copy holds. */
    @Query("SELECT * FROM lattice_games ORDER BY id")
    suspend fun everything(): List<LatticeEntity>

    @Query("DELETE FROM lattice_games")
    suspend fun deleteAll()
}

/** The counted grids' query: solved (a status that is not `Stored`'s "playing"), and not a practice. */
private const val LATTICE_RECORDS = "SELECT id, number, level, place, helps, finished_at AS finishedAt " +
    "FROM lattice_games WHERE practice = 0 AND status != 'playing'"

/** A counted grid as the Lattice's records and the milestones read it. */
data class LatticeRecordRow(
    val id: Long,
    val number: Int,
    val level: Int,
    val place: Int,
    val helps: Int,
    val finishedAt: Long?,
)

/** A grid opened, as the Lattice's page and the start page's card read it. */
data class LatticeStandingRow(
    val id: Long,
    val number: Int,
    val level: Int,
    val place: Int,
    val helps: Int,
    val status: String,
    val playedAt: Long?,
)
