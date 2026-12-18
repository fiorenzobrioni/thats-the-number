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
}
