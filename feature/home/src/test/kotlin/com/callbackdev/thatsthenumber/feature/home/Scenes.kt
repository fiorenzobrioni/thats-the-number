package com.callbackdev.thatsthenumber.feature.home

import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate
import java.time.YearMonth

/** How a scene's game went. */
internal enum class Outcome { WON, LOST, UNDER_WAY, OPENED }

/**
 * The start page's moments, for the tests that draw it and those that read its state: every game
 * of a scene is played by the real engine, so a row says what a game kept would say.
 */
internal object Scenes {
    val FIRST: LocalDate = Dailies.FIRST

    /** A day well into the archive: Tuesday 19 January 2027, #33, a month behind it. */
    val TODAY: LocalDate = LocalDate.of(2027, 1, 19)

    private var ids = 0L

    /**
     * [kind]'s counted game of [date] at [level], begun on [on], played to [outcome]: Target along a
     * shortest way ([steps] of it when under way, given up after them when lost), with a help first
     * when [help]; the Riddle with [misses] numbers missed, then the number when won, and missed to
     * its last attempt when lost.
     */
    fun game(
        kind: GameKind,
        date: LocalDate,
        outcome: Outcome,
        level: Level = Level.INTERMEDIATE,
        steps: Int = 1,
        misses: Int = 1,
        help: Boolean = false,
        on: LocalDate = date,
    ): SavedGame {
        val setup = checkNotNull(Dailies.of(kind, level, date)) { "no daily on $date" }
        val state = when (kind) {
            GameKind.TARGET -> target(setup, outcome, steps, help)
            GameKind.RIDDLE -> riddle(setup, outcome, misses)
        }
        return SavedGame(++ids, state, on)
    }

    fun target(setup: GameSetup, outcome: Outcome, steps: Int = 1, help: Boolean = false): TargetState {
        val start = Target.start(setup).let { if (help) Target.help(it).first else it }
        val way = checkNotNull(Target.shortestWay(setup)) { "$setup has no way" }
        fun along(n: Int) = way.take(n).fold(start) { state, equation ->
            val larger = state.table.indexOf(equation.larger)
            val smaller = state.table.indices.first { it != larger && state.table[it] == equation.smaller }
            val play = Target.play(state, TargetStep(larger, equation.operation, smaller))
            (play as? TargetPlay.Accepted)?.state ?: error("$equation refused: $play")
        }
        return when (outcome) {
            Outcome.WON -> along(way.size)
            Outcome.LOST -> Target.giveUp(along(steps))
            Outcome.UNDER_WAY -> along(steps).also { check(it.steps.size == steps && steps < way.size) }
            Outcome.OPENED -> start
        }
    }

    fun riddle(setup: GameSetup, outcome: Outcome, misses: Int = 1): RiddleState {
        val start = Riddle.start(setup)
        fun miss(state: RiddleState): RiddleState {
            val x = Riddle.bounds(state).first { it != state.puzzle.number && it !in state.attempts }
            return (Riddle.play(state, x) as RiddlePlay.Accepted).state
        }
        fun missed(n: Int) = (1..n).fold(start) { state, _ -> miss(state) }
        return when (outcome) {
            Outcome.WON -> (Riddle.play(missed(misses), start.puzzle.number) as RiddlePlay.Accepted).state
            Outcome.LOST -> generateSequence(start) { if (it.status.finished) null else miss(it) }.last()
            Outcome.UNDER_WAY -> missed(misses)
            Outcome.OPENED -> start
        }
    }

    /** What the calendar and the streaks read of [games]. */
    fun counted(games: List<SavedGame>): List<CountedGame> = games.map {
        val setup = it.state.setup
        CountedGame(setup.kind, setup.level, checkNotNull(setup.date), it.startedOn, it.state.status, it.state.moves)
    }

    /**
     * A month with every result (January 2027 to the 19th), each at the intermediate level unless
     * said: a run won in both games; a day with Target won and the Riddle lost; a day caught up later,
     * won and lost; a Riddle under way; Target won day after day from the 12th; the Riddle won from the
     * 15th, and on the 14th lost at the intermediate level and won at the base, which counts; today,
     * Target won with help and the Riddle under way, two attempts made.
     */
    val january: List<SavedGame> = buildList {
        for (day in 1..18) {
            val date = LocalDate.of(2027, 1, day)
            when {
                day <= 4 -> GameKind.entries.forEach { add(game(it, date, Outcome.WON)) }

                day == 5 -> {
                    add(game(GameKind.TARGET, date, Outcome.WON))
                    add(game(GameKind.RIDDLE, date, Outcome.LOST))
                }

                day == 7 -> {
                    add(game(GameKind.TARGET, date, Outcome.WON, on = date.plusDays(2)))
                    add(game(GameKind.RIDDLE, date, Outcome.LOST, on = date.plusDays(3)))
                }

                day == 9 -> add(game(GameKind.RIDDLE, date, Outcome.UNDER_WAY, misses = 2))

                day in 12..18 -> {
                    add(game(GameKind.TARGET, date, Outcome.WON))
                    if (day >= 15) add(game(GameKind.RIDDLE, date, Outcome.WON, misses = day % 3))
                    if (day == 14) {
                        add(game(GameKind.RIDDLE, date, Outcome.LOST))
                        add(game(GameKind.RIDDLE, date, Outcome.WON, level = Level.BASE))
                    }
                }
            }
        }
        add(game(GameKind.TARGET, TODAY, Outcome.WON, help = true))
        add(game(GameKind.RIDDLE, TODAY, Outcome.UNDER_WAY, misses = 2))
    }

    /** A free game of [kind] at [level], the first of its level, with [moves] played. */
    fun free(kind: GameKind, level: Level, moves: Int): GameState {
        val setup = FreePlay.setup(kind, level, 0)
        check(setup.mode == GameMode.FREE)
        return when (kind) {
            GameKind.TARGET -> target(setup, Outcome.UNDER_WAY, steps = moves)
            GameKind.RIDDLE -> riddle(setup, Outcome.UNDER_WAY, misses = moves)
        }
    }

    fun state(
        date: LocalDate = TODAY,
        games: List<SavedGame> = january,
        settings: UserSettings = UserSettings(),
        free: Map<GameKind, GameState> = emptyMap(),
        latestFree: GameKind? = null,
        month: YearMonth? = null,
        opened: LocalDate? = null,
        notebook: Notebook? = null,
        slides: List<SlideState> = emptyList(),
        ladder: List<LatticeStanding> = emptyList(),
    ): HomeUiState = HomeUiState.of(
        date = date,
        counted = counted(games.filter { checkNotNull(it.state.setup.date) <= date }),
        todays = games.filter { it.state.setup.date == date },
        settings = settings,
        freeUnderWay = free,
        latestFree = latestFree,
        month = month,
        opened = opened,
        openedGames = games.filter { opened != null && it.state.setup.date == opened },
        notebook = notebook,
        slides = slides,
        ladder = ladder,
    )

    /** The Lattice's ladder with [solved] grids of 8 solved, and the seventh of 12 Intermediate under way if [underWay]. */
    fun ladder(solved: Int, underWay: Boolean = false): List<LatticeStanding> =
        List(solved) { LatticeStanding(it + 1L, 8, Level.BASE, it, 0, LatticeStatus.SOLVED, it + 1L) } +
            listOf(
                LatticeStanding(900, 12, Level.BASE, 3, 0, LatticeStatus.PLAYING, 1_000),
                LatticeStanding(901, 12, Level.INTERMEDIATE, 6, 1, LatticeStatus.PLAYING, 2_000),
            ).filter { underWay } +
            // Opened and not played, the last of all: it is not under way.
            LatticeStanding(902, 36, Level.ADVANCED, 0, 0, LatticeStatus.PLAYING, null)

    private fun moved(state: SlideState, push: Push): SlideState = (Slide.push(state, push) as SlidePlay.Moved).state

    /**
     * Slide's day half played, as the approved picture has it: Make the 256 under way, one Problem of
     * three over, two boards of Quotients of three, one of them its way seen.
     */
    fun slides(date: LocalDate = TODAY): List<SlideState> {
        fun solved(mode: SlideMode, level: Level): SlideState {
            val start = Slide.start(SlideGames.daily(mode, level, date))
            return checkNotNull(start.setup.way).fold(start) { state, push -> moved(state, push) }
        }
        val make = Slide.start(SlideGames.day(date))
        return listOf(
            moved(make, Push.entries.first { Slide.push(make, it) is SlidePlay.Moved }),
            solved(SlideMode.PROBLEM, Level.BASE),
            solved(SlideMode.QUOTIENTS, Level.BASE),
            Slide.seeTheWay(Slide.start(SlideGames.daily(SlideMode.QUOTIENTS, Level.ADVANCED, date))),
        )
    }

    /** Slide's day whole, its seven over: Make the 256 played till it ends, every puzzle's way seen. */
    fun wholeDay(date: LocalDate = TODAY): List<SlideState> {
        val make = generateSequence(Slide.start(SlideGames.day(date))) { state ->
            if (state.status.finished) {
                null
            } else {
                moved(
                    state,
                    Push.entries.first {
                        Slide.push(state, it) is SlidePlay.Moved
                    },
                )
            }
        }.last()
        val puzzles = listOf(SlideMode.PROBLEM, SlideMode.QUOTIENTS).flatMap { mode ->
            Level.entries.map { Slide.seeTheWay(Slide.start(SlideGames.daily(mode, it, date))) }
        }
        return puzzles + make
    }

    /**
     * The Notebook of [games]' counted dailies (PLANNING.md §4.14), those over, each ended a second
     * after the one listed before it.
     */
    fun notebook(games: List<SavedGame> = january): Notebook = Notebook.of(
        games.filter { it.state.status.finished }.mapIndexed { i, game ->
            val state = game.state
            val setup = state.setup
            GameRecord(
                id = game.id,
                kind = setup.kind,
                mode = setup.mode,
                level = setup.level,
                date = setup.date,
                startedOn = game.startedOn,
                number = when (state) {
                    is TargetState -> state.puzzle.target
                    is RiddleState -> state.puzzle.number
                },
                numbers = (state as? TargetState)?.puzzle?.numbers,
                status = state.status,
                left = false,
                moves = state.moves,
                helps = (state as? TargetState)?.helps ?: 0,
                finishedAt = i * 1_000L,
            )
        },
    )

    /** Today's settings with [kind] at [level]. */
    fun at(kind: GameKind, level: Level) = UserSettings(levels = UserSettings().levels + (kind to level))

    /** The first week of the dailies played, today half done: the README's start page. */
    val firstWeek: HomeUiState by lazy {
        val d = { day: Int -> LocalDate.of(2026, 12, day) }
        state(
            date = d(23),
            games = listOf(
                game(GameKind.TARGET, d(18), Outcome.WON),
                game(GameKind.RIDDLE, d(18), Outcome.WON, misses = 2),
                game(GameKind.TARGET, d(19), Outcome.WON),
                game(GameKind.RIDDLE, d(19), Outcome.LOST),
                game(GameKind.TARGET, d(20), Outcome.WON, help = true),
                game(GameKind.RIDDLE, d(20), Outcome.WON, misses = 3),
                game(GameKind.TARGET, d(21), Outcome.WON),
                game(GameKind.RIDDLE, d(21), Outcome.WON, misses = 1, on = d(22)),
                game(GameKind.TARGET, d(22), Outcome.WON),
                game(GameKind.RIDDLE, d(22), Outcome.WON, misses = 2),
                game(GameKind.TARGET, d(23), Outcome.WON),
                game(GameKind.RIDDLE, d(23), Outcome.UNDER_WAY, misses = 2),
            ),
            slides = slides(d(23)),
            ladder = ladder(31),
        )
    }
}
