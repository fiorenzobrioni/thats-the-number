package com.callbackdev.thatsthenumber.core.data

import androidx.room.withTransaction
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.GameWithRows
import com.callbackdev.thatsthenumber.core.data.db.RowEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Game
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.Script
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Provider

/**
 * The games (PLANNING.md §4.3, §5): a game is saved after every row and taken up where it was
 * left, on any page, after any restart, by playing its rows again. The marks are never stored, and
 * neither is a game's state: what is kept is what was done.
 *
 * The time is read afresh at every call ([calendar]), so a phone carried across a time zone, or a
 * night that passes with the app open, gives the date it is now.
 */
class GameRepository @Inject constructor(
    private val database: ThatsTheNumberDatabase,
    private val calendar: Provider<DailyCalendar>,
) {
    private val dao = database.games()

    /**
     * The id of [script]'s counted game of [date], started now if it was not: a script has one
     * counted game a date, whoever asks and however many times. Its hidden number is the daily's
     * as it is today, and from then on the game's own.
     *
     * A game already begun is given back whatever the clock says now. A new one is begun only for
     * a date that has a daily and has come: never before the first daily, never for tomorrow.
     */
    suspend fun dailyGame(script: Script, date: LocalDate): Long = database.withTransaction {
        dao.countedDailyId(Stored.of(script), date.toEpochDay()) ?: run {
            val calendar = calendar.get()
            val today = calendar.today()
            require(!date.isAfter(today)) { "the daily of $date has not come: today is $today" }
            val setup = requireNotNull(Dailies.of(script, date)) { "there is no daily on $date" }
            dao.insertGame(
                GameEntity(
                    script = Stored.of(setup.script),
                    mode = Stored.of(setup.mode),
                    dailyDate = date.toEpochDay(),
                    level = null,
                    family = setup.family?.let(Stored::of),
                    hidden = setup.hidden,
                    tiles = setup.tiles,
                    attempts = setup.attempts,
                    hard = false,
                    status = Stored.of(Game.start(setup).status),
                    startedAt = calendar.now().toEpochMilli(),
                    startedOn = today.toEpochDay(),
                    finishedAt = null,
                    practice = 0,
                ),
            )
        }
    }

    /** A game, played again from its rows, each time a row is added to it; null when there is none. */
    fun game(id: Long): Flow<SavedGame?> = dao.observeGame(id).distinctUntilChanged().map { it?.let(::savedOf) }

    /** A game as it is now. */
    suspend fun load(id: Long): SavedGame? = dao.game(id)?.let(::savedOf)

    /** [script]'s counted game of [date], as it is played; null until it is started. */
    fun daily(script: Script, date: LocalDate): Flow<SavedGame?> =
        dao.observeCountedDaily(Stored.of(script), date.toEpochDay()).distinctUntilChanged().map { it?.let(::savedOf) }

    /** The counted games of [date] that were started, by their script: what a start page shows of a day. */
    fun dailies(date: LocalDate): Flow<Map<Script, SavedGame>> = dao.observeCountedDailies(date.toEpochDay())
        .distinctUntilChanged()
        .map { games -> games.map(::savedOf).associateBy { it.state.setup.script } }

    /**
     * Saves the rows of [state] that are not saved yet, and how the game ended when it has, in one
     * transaction: a crash between two rows loses nothing that was played, and a game is never
     * kept as over without its last row. Saving the same state twice changes nothing.
     *
     * [state] must be game [id] played on: the same setup, and the rows already kept as its first.
     */
    suspend fun save(id: Long, state: GameState) = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no game $id to save" }
        val rows = savedOf(kept).state.rows
        require(setupOf(kept.game) == state.setup) { "game $id is another game: ${state.setup}" }
        require(state.rows.size >= rows.size && state.rows.subList(0, rows.size) == rows) {
            "game $id was kept with other rows than these"
        }
        for (position in rows.size until state.rows.size) {
            dao.insertRow(RowEntity(id, position, Stored.ATTEMPT, Stored.tiles(state.rows[position])))
        }
        if (state.status.finished && kept.game.finishedAt == null) {
            dao.finish(id, Stored.of(state.status), calendar.get().now().toEpochMilli())
        }
    }

    private fun savedOf(kept: GameWithRows): SavedGame {
        val rows = kept.rows.sortedBy { it.position }.map { Stored.row(it.tiles) }
        return SavedGame(
            id = kept.game.id,
            state = Game.resume(setupOf(kept.game), rows),
            startedOn = LocalDate.ofEpochDay(kept.game.startedOn),
        )
    }

    /**
     * The setup a game was begun with, from what was kept of it: the hidden number, the tiles and
     * the attempts are the game's own, never asked again of the daily's order or of its rules.
     */
    private fun setupOf(game: GameEntity): GameSetup {
        val mode = Stored.mode(game.mode)
        val date = when (mode) {
            GameMode.DAILY -> LocalDate.ofEpochDay(checkNotNull(game.dailyDate) { "a daily without its date" })

            // Nothing writes a free game before its level is kept (PLANNING.md §11, Phase 2, step 2):
            // one read now would be a game made up.
            GameMode.FREE -> error("a free game is not kept yet")
        }
        return GameSetup(
            script = Stored.script(game.script),
            mode = mode,
            date = date,
            dailyNumber = Dailies.number(date),
            hidden = game.hidden,
            tiles = game.tiles,
            attempts = game.attempts,
            family = game.family?.let(Stored::family),
        )
    }
}
