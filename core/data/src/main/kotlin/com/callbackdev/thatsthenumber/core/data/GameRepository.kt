package com.callbackdev.thatsthenumber.core.data

import androidx.room.withTransaction
import com.callbackdev.thatsthenumber.core.data.db.AttemptEntity
import com.callbackdev.thatsthenumber.core.data.db.CountedRow
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.GameWithMoves
import com.callbackdev.thatsthenumber.core.data.db.MilestoneEntity
import com.callbackdev.thatsthenumber.core.data.db.StepEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Games
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Provider

/**
 * The games (PLANNING.md §4.4, §5): a game is saved after every move and taken up where it was
 * left, on any page, after any restart, by playing its moves again. A game's state is never
 * stored: what is kept is the puzzle, what was done, and the two facts the moves cannot say, a
 * Target given up and a free game left.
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
     * The id of [kind]'s counted game of [level] on [date], begun now if it was not: one a game, a
     * level and a date, whoever asks and however many times. Its puzzle is the one [Dailies] gives
     * that date, and from then on the game's own.
     *
     * A game already begun is given back whatever the clock says now. A new one is begun only for
     * a date that has a daily and has come: never before the first daily, never for tomorrow.
     */
    suspend fun dailyGame(kind: GameKind, level: Level, date: LocalDate): Long = database.withTransaction {
        dao.countedDailyId(Stored.of(kind), Stored.of(level), date.toEpochDay()) ?: run {
            val calendar = calendar.get()
            val today = calendar.today()
            require(!date.isAfter(today)) { "the daily of $date has not come: today is $today" }
            val setup = requireNotNull(Dailies.of(kind, level, date)) { "there is no daily on $date" }
            dao.insertGame(entityOf(setup, calendar, practice = 0))
        }
    }

    /**
     * [kind]'s free game under way, whatever its level, or, with none, the next game of [level]
     * begun (PLANNING.md §4.6). One free game is under way a kind.
     */
    suspend fun freeGame(kind: GameKind, level: Level): Free = database.withTransaction {
        dao.freeUnderWayId(Stored.of(kind), FREE, PLAYING)?.let { Free.UnderWay(it) }
            ?: Free.Begun(beginFree(kind, level))
    }

    /**
     * A new free game of [kind] at [level] (PLANNING.md §4.6). The game under way gives way when it
     * has no move: it is deleted, so its puzzle comes again as the next. One with a move is not
     * touched: its page asks whether to leave it ([NewFree.Tried]), and [leave] does.
     */
    suspend fun newFreeGame(kind: GameKind, level: Level): NewFree = database.withTransaction {
        val underWay = dao.freeUnderWayId(Stored.of(kind), FREE, PLAYING)
        if (underWay != null && dao.moveCount(underWay) > 0) {
            NewFree.Tried(underWay)
        } else {
            underWay?.let { dao.delete(it) }
            NewFree.Drawn(beginFree(kind, level))
        }
    }

    /**
     * A free game under way with a move, left (PLANNING.md §4.4): kept as lost, its moves as they
     * were, and marked as left. A daily is never left, nor a game with no move ([Games.leave]).
     */
    suspend fun leave(id: Long) = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no game $id to leave" }
        val left = Games.leave(savedOf(kept).state)
        dao.finish(id, Stored.of(left.status), calendar.get().now().toEpochMilli(), left = true)
    }

    /**
     * A replay of [kind]'s game of [level] on [date], as practice (PLANNING.md §4.13): the one under
     * way is taken up; otherwise one is begun, numbered after the level's others of that date, with
     * the counted game's own puzzle. A replay counts nowhere.
     *
     * Refused for a level of a day whose counted game is not over: it has no result to replay.
     */
    suspend fun practiceGame(kind: GameKind, level: Level, date: LocalDate): Long = database.withTransaction {
        val day = date.toEpochDay()
        val counted = dao.countedDaily(Stored.of(kind), Stored.of(level), day)?.game
        require(counted != null && Stored.status(counted.status).finished) {
            "$kind at $level on $date has no result yet"
        }
        dao.practiceUnderWayId(Stored.of(kind), Stored.of(level), day, PLAYING) ?: run {
            val calendar = calendar.get()
            dao.insertGame(
                counted.copy(
                    id = 0,
                    helps = 0,
                    status = PLAYING,
                    startedAt = calendar.now().toEpochMilli(),
                    startedOn = calendar.today().toEpochDay(),
                    finishedAt = null,
                    left = false,
                    practice = (dao.lastPractice(Stored.of(kind), Stored.of(level), day) ?: 0) + 1,
                ),
            )
        }
    }

    /**
     * The guided first game (PLANNING.md §4.17): the one under way, taken up; with none, begun anew
     * on its fixed puzzle, also after one is over. It counts nowhere: no streak, statistic, Notebook
     * entry or milestone reads it.
     */
    suspend fun guidedGame(): Long = database.withTransaction {
        dao.guidedUnderWayId(GUIDED, PLAYING) ?: dao.insertGame(entityOf(Guided.setup, calendar.get(), practice = 0))
    }

    /** Whether any game is kept: a phone that has one is past the first run (PLANNING.md §4.17). */
    suspend fun hasGames(): Boolean = dao.hasGames()

    /** Whether a game of [kind] has ended on this phone, in any mode. */
    suspend fun hasEnded(kind: GameKind): Boolean = dao.hasEnded(Stored.of(kind), PLAYING)

    /** The counted games of [month]'s dates, both games' at every level, as they are played: for the calendar. */
    fun month(month: YearMonth): Flow<List<CountedGame>> = counted(month.atDay(1), month.atEndOfMonth())

    /**
     * The counted games of the dates from [from] to [to], both games' at every level: for the
     * streaks, whose run can reach back past a month. A replay is never among them, and a free game
     * has no date.
     */
    fun counted(from: LocalDate, to: LocalDate): Flow<List<CountedGame>> =
        dao.observeCounted(from.toEpochDay(), to.toEpochDay()).distinctUntilChanged().map { rows ->
            rows.map(::countedOf)
        }

    /** Each game's free game under way, by its kind. */
    fun freeUnderWay(): Flow<Map<GameKind, SavedGame>> = dao.observeFreeUnderWay(FREE, PLAYING)
        .distinctUntilChanged()
        .map { games -> games.map(::savedOf).associateBy { it.state.setup.kind } }

    /** The kind of the free game begun last; null before the first (PLANNING.md §7.11). */
    fun latestFreeKind(): Flow<GameKind?> =
        dao.observeLatestFreeKind(FREE).distinctUntilChanged().map { it?.let(Stored::kind) }

    /** A game, played again from its moves, each time a move is saved; null when there is none. */
    fun game(id: Long): Flow<SavedGame?> = dao.observeGame(id).distinctUntilChanged().map { it?.let(::savedOf) }

    /** A game as it is now. */
    suspend fun load(id: Long): SavedGame? = dao.game(id)?.let(::savedOf)

    /**
     * The counted games of [date] that were begun, both games' at every level: what the start page
     * and a day opened in the calendar show of it.
     */
    fun dailies(date: LocalDate): Flow<List<SavedGame>> = dao.observeCountedDailies(date.toEpochDay())
        .distinctUntilChanged()
        .map { games -> games.map(::savedOf).sortedWith(compareBy({ it.state.setup.kind }, { it.state.setup.level })) }

    /**
     * Saves [state], game [id] played on, in one transaction: the moves not kept yet are added; a
     * Target's steps undone (taken back, or all of them by starting again) are deleted; its helps
     * are written; and how the game ended, when it has, with the move that ended it. A crash between
     * two moves loses nothing that was played, and a game is never kept as over without its last
     * move. Saving the same state twice changes nothing.
     *
     * [state] must be game [id]'s: the same setup; for a riddle the attempts kept as its first; a
     * Target's helps never fewer; and a game kept as over is not played on.
     *
     * When [state] ends a counted game (PLANNING.md §4.8: not a practice, not the guided game), the
     * milestones its games now reach are unlocked in the same transaction, once each with their
     * instant, and answered, so the page that made the move says them (§7.5). Any other save
     * answers none.
     */
    suspend fun save(id: Long, state: GameState): Set<Milestone> = database.withTransaction {
        val kept = checkNotNull(dao.game(id)) { "there is no game $id to save" }
        val before = savedOf(kept).state
        require(before.setup == state.setup) { "game $id is another game: ${state.setup}" }
        if (before.status.finished) {
            require(before == state) { "game $id is over: it is not played on" }
            return@withTransaction emptySet()
        }
        when (state) {
            is TargetState -> saveSteps(id, before as TargetState, state)
            is RiddleState -> saveAttempts(id, before as RiddleState, state)
        }
        if (!state.status.finished) return@withTransaction emptySet()
        val now = calendar.get().now().toEpochMilli()
        dao.finish(id, Stored.of(state.status), now, state.left)
        if (kept.game.practice > 0 || state.setup.mode == GameMode.GUIDED) return@withTransaction emptySet()
        val unlocked = dao.milestones().map { Stored.milestone(it.id) }.toSet()
        // A Target or a Riddle that ends reaches none of Slide's milestones nor of the Lattice's, which
        // read their own games alone.
        val reached =
            Milestones.newlyReached(dao.records().map(::recordOf), emptyList(), emptyList(), unlocked)
        dao.insertMilestones(reached.map { MilestoneEntity(Stored.of(it), now) })
        reached
    }

    private suspend fun saveSteps(id: Long, before: TargetState, state: TargetState) {
        require(state.helps >= before.helps) { "game $id asked for ${before.helps} helps: they are not taken back" }
        val kept = before.steps.zip(state.steps).takeWhile { (old, new) -> old == new }.size
        if (kept < before.steps.size) dao.deleteSteps(id, kept)
        dao.insertSteps(
            state.steps.drop(kept).mapIndexed { index, step ->
                StepEntity(id, kept + index, step.first, Stored.of(step.operation), step.second)
            },
        )
        if (state.helps != before.helps) dao.setHelps(id, state.helps)
    }

    private suspend fun saveAttempts(id: Long, before: RiddleState, state: RiddleState) {
        val kept = before.attempts
        require(state.attempts.size >= kept.size && state.attempts.subList(0, kept.size) == kept) {
            "game $id was kept with other attempts than these"
        }
        dao.insertAttempts(
            state.attempts.drop(kept.size).mapIndexed { index, value -> AttemptEntity(id, kept.size + index, value) },
        )
    }

    /** The [level]'s next free game of [kind] begun: its n is counted in the caller's transaction. */
    private suspend fun beginFree(kind: GameKind, level: Level): Long {
        val n = dao.freeCount(Stored.of(kind), FREE, Stored.of(level))
        return dao.insertGame(entityOf(FreePlay.setup(kind, level, n), calendar.get(), practice = 0))
    }

    private fun entityOf(setup: GameSetup, calendar: DailyCalendar, practice: Int): GameEntity {
        val puzzle = setup.puzzle
        return GameEntity(
            kind = Stored.of(setup.kind),
            mode = Stored.of(setup.mode),
            level = Stored.of(setup.level),
            dailyDate = setup.date?.toEpochDay(),
            numbers = (puzzle as? TargetPuzzle)?.let { Stored.numbers(it.numbers) },
            number = when (puzzle) {
                is TargetPuzzle -> puzzle.target
                is RiddlePuzzle -> puzzle.number
            },
            clues = (puzzle as? RiddlePuzzle)?.let { Stored.clues(it.clues) },
            helps = 0,
            status = PLAYING,
            startedAt = calendar.now().toEpochMilli(),
            startedOn = calendar.today().toEpochDay(),
            finishedAt = null,
            left = false,
            practice = practice,
        )
    }

    /**
     * A game played again from its kept moves, given up or left as it was kept. Moves that cannot
     * be the game's own, or a status they do not lead to, are an error, never a game made up.
     */
    private fun savedOf(kept: GameWithMoves): SavedGame {
        val game = kept.game
        val setup = setupOf(game)
        val status = Stored.status(game.status)
        val state: GameState = when (setup.kind) {
            GameKind.TARGET -> {
                check(kept.attempts.isEmpty()) { "Target ${game.id} was kept with attempts" }
                val steps = kept.steps.sortedBy { it.position }.map {
                    TargetStep(it.first, Stored.operation(it.operation), it.second)
                }
                val givenUp = status == GameStatus.LOST && !game.left
                Target.resume(setup, steps, game.helps, givenUp = givenUp, left = game.left)
            }

            GameKind.RIDDLE -> {
                check(kept.steps.isEmpty() && game.helps == 0) { "riddle ${game.id} was kept with Target's moves" }
                Riddle.resume(setup, kept.attempts.sortedBy { it.position }.map { it.value }, game.left)
            }
        }
        check(state.status == status) { "game ${game.id} was kept as $status, and its moves say ${state.status}" }
        return SavedGame(
            id = game.id,
            state = state,
            startedOn = LocalDate.ofEpochDay(game.startedOn),
            practice = game.practice,
        )
    }

    private fun countedOf(row: CountedRow): CountedGame = CountedGame(
        kind = Stored.kind(row.kind),
        level = Stored.level(row.level),
        date = LocalDate.ofEpochDay(row.dailyDate),
        startedOn = LocalDate.ofEpochDay(row.startedOn),
        status = Stored.status(row.status),
        moves = row.moves,
    )

    /** The setup a game was begun with, from what was kept of it: its puzzle is its own, never asked again. */
    private fun setupOf(game: GameEntity): GameSetup {
        val kind = Stored.kind(game.kind)
        val mode = Stored.mode(game.mode)
        val date = when (mode) {
            GameMode.DAILY -> LocalDate.ofEpochDay(checkNotNull(game.dailyDate) { "a daily without its date" })

            GameMode.FREE, GameMode.GUIDED -> {
                check(game.dailyDate == null) { "a $mode game with a date" }
                null
            }
        }
        val puzzle = when (kind) {
            GameKind.TARGET -> {
                check(game.clues == null) { "Target ${game.id} was kept with clues" }
                TargetPuzzle(
                    Stored.numbers(
                        checkNotNull(game.numbers) {
                            "Target ${game.id} without its numbers"
                        },
                    ),
                    game.number,
                )
            }

            GameKind.RIDDLE -> {
                check(game.numbers == null) { "riddle ${game.id} was kept with numbers" }
                RiddlePuzzle(
                    game.number,
                    Stored.clues(
                        checkNotNull(game.clues) {
                            "riddle ${game.id} without its clues"
                        },
                    ),
                )
            }
        }
        return GameSetup(
            kind = kind,
            mode = mode,
            level = Stored.level(game.level),
            date = date,
            dailyNumber = date?.let(Dailies::number),
            puzzle = puzzle,
        )
    }

    private companion object {
        val FREE = Stored.of(GameMode.FREE)
        val GUIDED = Stored.of(GameMode.GUIDED)
        val PLAYING = Stored.of(GameStatus.PLAYING)
    }
}
