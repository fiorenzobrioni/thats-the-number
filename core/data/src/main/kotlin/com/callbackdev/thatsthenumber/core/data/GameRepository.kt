package com.callbackdev.thatsthenumber.core.data

import androidx.room.withTransaction
import com.callbackdev.thatsthenumber.core.data.db.CountedRow
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.GameWithRows
import com.callbackdev.thatsthenumber.core.data.db.RowEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.level.FreePlay
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Provider

/**
 * The games (PLANNING.md §4.3, §5): a game is saved after every row and taken up where it was
 * left, on any page, after any restart, by playing its rows again. The marks are never stored, and
 * neither is a game's state: what is kept is what was done.
 *
 * The time is read afresh at every call ([calendar]), so a phone carried across a time zone, or a
 * night that passes with the app open, gives the date it is now.
 *
 * Hard is the settings', and is given to the calls that begin or take up a game: the repository
 * keeps what was chosen for each game, never the setting itself.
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

    /**
     * [script]'s free game under way, whatever its level, or, with none, the next number of
     * [level] begun, in Hard or not (PLANNING.md §4.14). One free game is under way a script.
     */
    suspend fun freeGame(script: Script, level: Level, hard: Boolean): Free = database.withTransaction {
        dao.freeUnderWayId(Stored.of(script), FREE, PLAYING)?.let { Free.UnderWay(it) }
            ?: Free.Begun(beginFree(script, level, hard))
    }

    /**
     * A new number of [script] at [level] (PLANNING.md §4.14). The game under way gives way when it
     * has no row: it is deleted, so its number comes again as the next. One with a row is not
     * touched: its page asks whether to leave it ([NewFree.Tried]), and [leave] does.
     */
    suspend fun newFreeGame(script: Script, level: Level, hard: Boolean): NewFree = database.withTransaction {
        val underWay = dao.freeUnderWayId(Stored.of(script), FREE, PLAYING)
        if (underWay != null && dao.rowCount(underWay) > 0) {
            NewFree.Tried(underWay)
        } else {
            underWay?.let { dao.delete(it) }
            NewFree.Drawn(beginFree(script, level, hard))
        }
    }

    /**
     * A free game under way with a row, left (PLANNING.md §4.3, §4.14): kept as lost, its rows as
     * they were, with attempts still to play. A daily is never left, nor a game with no row.
     */
    suspend fun leave(id: Long) = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no game $id to leave" }
        val left = Game.leave(savedOf(kept).state)
        dao.finish(id, Stored.of(left.status), calendar.get().now().toEpochMilli())
    }

    /**
     * A replay of [script]'s game of [date], as practice (PLANNING.md §4.15): the one under way is
     * taken up; otherwise one is begun, numbered after the day's others, with the counted game's
     * own number, tiles, attempts and family, in Hard or not. A replay counts nowhere.
     *
     * Refused for a day whose counted game is not over: a day with no result has nothing to replay.
     */
    suspend fun practiceGame(script: Script, date: LocalDate, hard: Boolean): Long = database.withTransaction {
        val day = date.toEpochDay()
        val counted = dao.countedDaily(Stored.of(script), day)?.game
        require(counted != null && Stored.status(counted.status).finished) { "$script on $date has no result yet" }
        dao.practiceUnderWayId(Stored.of(script), day, PLAYING) ?: run {
            val calendar = calendar.get()
            dao.insertGame(
                counted.copy(
                    id = 0,
                    hard = hard,
                    status = PLAYING,
                    startedAt = calendar.now().toEpochMilli(),
                    startedOn = calendar.today().toEpochDay(),
                    finishedAt = null,
                    practice = (dao.lastPractice(Stored.of(script), day) ?: 0) + 1,
                ),
            )
        }
    }

    /**
     * Hard written into game [id] as it is opened, when it has no row yet (PLANNING.md §4.4): a
     * game begun keeps the rule it began with, one not yet tried takes the setting as it is now.
     */
    suspend fun takeUp(id: Long, hard: Boolean) {
        dao.takeUp(id, hard)
    }

    /** The counted games of [month]'s dates, every script's, as they are played: for the calendar. */
    fun month(month: YearMonth): Flow<List<CountedGame>> = counted(month.atDay(1), month.atEndOfMonth())

    /**
     * The counted games of the dates from [from] to [to], every script's: for the streaks, whose
     * run can reach back past a month. A replay is never among them, and a free game has no date.
     */
    fun counted(from: LocalDate, to: LocalDate): Flow<List<CountedGame>> =
        dao.observeCounted(from.toEpochDay(), to.toEpochDay()).distinctUntilChanged().map { rows ->
            rows.map(::countedOf)
        }

    /** Every script's free game under way, by its script. */
    fun freeUnderWay(): Flow<Map<Script, SavedGame>> = dao.observeFreeUnderWay(FREE, PLAYING)
        .distinctUntilChanged()
        .map { games -> games.map(::savedOf).associateBy { it.state.setup.script } }

    /** The script of the free game begun last; null before the first (PLANNING.md §7.12). */
    fun latestFreeScript(): Flow<Script?> =
        dao.observeLatestFreeScript(FREE).distinctUntilChanged().map { it?.let(Stored::script) }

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

    /** The [level]'s next free number of [script] begun: its n is counted in the caller's transaction. */
    private suspend fun beginFree(script: Script, level: Level, hard: Boolean): Long {
        val calendar = calendar.get()
        val n = dao.freeCount(Stored.of(script), FREE, Stored.of(level))
        val setup = FreePlay.setup(script, level, n, hard)
        return dao.insertGame(
            GameEntity(
                script = Stored.of(script),
                mode = FREE,
                dailyDate = null,
                level = Stored.of(level),
                family = setup.family?.let(Stored::of),
                hidden = setup.hidden,
                tiles = setup.tiles,
                attempts = setup.attempts,
                hard = hard,
                status = PLAYING,
                startedAt = calendar.now().toEpochMilli(),
                startedOn = calendar.today().toEpochDay(),
                finishedAt = null,
                practice = 0,
            ),
        )
    }

    /**
     * A game played again from its kept rows. Lost with fewer rows than attempts is the one thing
     * rows cannot say, a free game left (PLANNING.md §5): on any other game it is an error, which
     * [Game.resume] says.
     */
    private fun savedOf(kept: GameWithRows): SavedGame {
        val rows = kept.rows.sortedBy { it.position }.map { Stored.row(it.tiles) }
        val left = Stored.status(kept.game.status) == GameStatus.LOST && rows.size < kept.game.attempts
        return SavedGame(
            id = kept.game.id,
            state = Game.resume(setupOf(kept.game), rows, left),
            startedOn = LocalDate.ofEpochDay(kept.game.startedOn),
            practice = kept.game.practice,
        )
    }

    private fun countedOf(row: CountedRow): CountedGame = CountedGame(
        script = Stored.script(row.script),
        date = LocalDate.ofEpochDay(row.dailyDate),
        startedOn = LocalDate.ofEpochDay(row.startedOn),
        status = Stored.status(row.status),
        attemptsUsed = row.rowCount,
    )

    /**
     * The setup a game was begun with, from what was kept of it: the hidden number, the tiles and
     * the attempts are the game's own, never asked again of the daily's order or of its rules.
     */
    private fun setupOf(game: GameEntity): GameSetup {
        val mode = Stored.mode(game.mode)
        val date = when (mode) {
            GameMode.DAILY -> LocalDate.ofEpochDay(checkNotNull(game.dailyDate) { "a daily without its date" })
            GameMode.FREE -> null
        }
        val level = when (mode) {
            // A daily keeps no level, the games of 1.0.0 among them: it is the intermediate one.
            GameMode.DAILY -> game.level?.let(Stored::level) ?: Level.INTERMEDIATE

            GameMode.FREE -> Stored.level(checkNotNull(game.level) { "a free game without its level" })
        }
        return GameSetup(
            script = Stored.script(game.script),
            mode = mode,
            date = date,
            dailyNumber = date?.let(Dailies::number),
            hidden = game.hidden,
            tiles = game.tiles,
            attempts = game.attempts,
            family = game.family?.let(Stored::family),
            level = level,
            hard = game.hard,
        )
    }

    private companion object {
        val FREE = Stored.of(GameMode.FREE)
        val PLAYING = Stored.of(GameStatus.PLAYING)
    }
}
