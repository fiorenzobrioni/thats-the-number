package com.callbackdev.thatsthenumber.feature.home

import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.domain.daily.ArchiveMonth
import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DayGame
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.slide.SlideDay
import com.callbackdev.thatsthenumber.core.domain.slide.SlideStanding
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate
import java.time.YearMonth

/**
 * A game of one day at the player's level, as a row draws it (PLANNING.md §7.11, §7.12): the
 * domain's [DayRow], the rule the home-screen card reads too (§4.18).
 */
typealias DayRowUi = DayRow

/** What a touch does to the day's game, in words: play it, take it up, or see how it went. */
val DayRowUi.action: DayAction
    get() = when (result) {
        DayResult.NOT_PLAYED -> DayAction.PLAY
        DayResult.UNDER_WAY -> DayAction.TAKE_UP
        DayResult.WON, DayResult.LOST -> DayAction.SEE
    }

/** What a day's row opens (PLANNING.md §7.12): a game to play, one to take up, one over to see. */
enum class DayAction { PLAY, TAKE_UP, SEE }

/** Today's card (PLANNING.md §7.11): the day's number (#n) and its two rows, Target then the Riddle. */
data class TodayUi(val date: LocalDate, val number: Int, val rows: List<DayRowUi>) {
    /**
     * The thing to do today, the card's one button: the first game in the rows' order under way at
     * the player's level, else the first still to play there; none once both are over.
     */
    val next: DayRowUi?
        get() = rows.firstOrNull { it.result == DayResult.UNDER_WAY }
            ?: rows.firstOrNull { it.result == DayResult.NOT_PLAYED }
}

/** A day opened under the calendar (PLANNING.md §7.12): its date, its number and its two rows. */
data class OpenedDayUi(val date: LocalDate, val number: Int, val rows: List<DayRowUi>)

/**
 * A free game of a kind under way, with a move played (PLANNING.md §4.6, §7.11): its level and how
 * far it went, Target's steps made or the Riddle's attempts used of [attempts].
 */
data class FreeUnderWayUi(val level: Level, val moves: Int, val attempts: Int = 0)

/**
 * Free play (PLANNING.md §7.11): each game's level as it is set, the free games under way with a
 * move, and the game shown first.
 *
 * A free game begun and never played is not shown as under way: "Play" draws it again, the same
 * puzzle at the level chosen ([com.callbackdev.thatsthenumber.core.data.GameRepository.newFreeGame]).
 */
data class FreeUi(val levels: Map<GameKind, Level>, val underWay: Map<GameKind, FreeUnderWayUi>, val first: GameKind) {
    fun level(kind: GameKind): Level = levels[kind] ?: Level.INTERMEDIATE
}

/**
 * The Notebook's card on the start page (PLANNING.md §7.11): how many numbers it holds, and the
 * number met last with its standing, which the notebook opens on.
 */
data class NotebookCardUi(val size: Int, val latest: Int, val standing: NumberStanding)

/**
 * Slide's card (PLANNING.md §7.11): how Make the 256 stands today, and how many of the day's three
 * [problems] and three [quotients] are over. Null on a date before the first daily, whose card is a
 * door alone.
 */
data class SlideCardUi(val make: SlideStanding, val problems: Int, val quotients: Int) {
    companion object {
        fun of(day: SlideDay) = SlideCardUi(
            make = SlideStanding.of(day.make),
            problems = day.over(SlideMode.PROBLEM),
            quotients = day.over(SlideMode.QUOTIENTS),
        )
    }
}

/**
 * The Lattice's card (PLANNING.md §7.11): how many of the ladder's [grids] are [solved], and the grid
 * [underWay] that was played last, if there is one.
 */
data class LatticeCardUi(val solved: Int, val grids: Int, val underWay: LatticeSpot?) {
    companion object {
        fun of(ladder: Collection<LatticeStanding>) = LatticeCardUi(
            solved = ladder.count { it.solved },
            grids = LatticeLadder.GRIDS,
            underWay = ladder.filter { it.underWay }
                .maxWithOrNull(compareBy({ it.playedAt }, { it.id }))
                ?.let { LatticeSpot(it.number, it.level, it.place) },
        )
    }
}

/**
 * The start page, from what is kept and the settings (PLANNING.md §7.11, §7.12): drawn from this one
 * state, so a test draws any moment of it without a database.
 *
 * @property date today, as the phone says it.
 * @property today today's card; null on a date before the first daily, which has none.
 * @property streaks each game's streak (§4.8), Target then the Riddle.
 * @property keepGoing a streak runs, and its game is not won today yet: the foot says to keep it going.
 * @property month the calendar's month.
 * @property opened the day opened under the month, if one is.
 * @property notebook the Notebook's card; none until a number is in it (no dead door).
 * @property slide how Slide's day stands, on its card; null before the first daily.
 * @property lattice how the Lattice's ladder stands, on its card, always there: it has no day.
 */
data class HomeUiState(
    val date: LocalDate,
    val today: TodayUi?,
    val streaks: List<Int>,
    val keepGoing: Boolean,
    val month: ArchiveMonth,
    val opened: OpenedDayUi?,
    val free: FreeUi,
    val notebook: NotebookCardUi? = null,
    val slide: SlideCardUi? = null,
    val lattice: LatticeCardUi = LatticeCardUi.of(emptyList()),
) {
    /** Whether a streak runs. */
    val streakRunning: Boolean get() = streaks.any { it > 0 }

    companion object {
        /**
         * The page on [date].
         *
         * @param counted both games' counted games, at every level, from the first daily to [date]:
         *   the calendar's months and the streaks are read from them.
         * @param todays the counted games of [date] that were begun, which today's rows draw.
         * @param freeUnderWay the free game under way of each kind.
         * @param latestFree the kind of the free game begun last.
         * @param month the month turned to; today's when null.
         * @param opened the day opened, kept only when it is a playable day of the month shown, and
         *   [openedGames] its counted games that were begun.
         * @param notebook the Notebook of every counted game (PLANNING.md §4.14).
         * @param slides Slide's counted games of [date] that were begun.
         * @param ladder the Lattice's grids that were opened.
         */
        fun of(
            date: LocalDate,
            counted: Collection<CountedGame>,
            todays: Collection<SavedGame>,
            settings: UserSettings,
            freeUnderWay: Map<GameKind, GameState> = emptyMap(),
            latestFree: GameKind? = null,
            month: YearMonth? = null,
            opened: LocalDate? = null,
            openedGames: Collection<SavedGame> = emptyList(),
            notebook: Notebook? = null,
            slides: List<SlideState> = emptyList(),
            ladder: List<LatticeStanding> = emptyList(),
        ): HomeUiState {
            fun rowsOf(day: LocalDate, games: Collection<SavedGame>, today: Boolean): List<DayRowUi> =
                GameKind.entries.map { kind ->
                    val level = settings.level(kind)
                    val game = games.firstOrNull {
                        val setup = it.state.setup
                        setup.kind == kind && setup.level == level && setup.mode == GameMode.DAILY &&
                            setup.date == day && it.practice == 0
                    }
                    DayRow.of(kind, level, day, game?.let { DayGame(it.state, it.startedOn) }, today)
                }
            val shown = ArchiveMonth.of(month ?: ArchiveMonth.last(date), counted, date)
            val openedDay = opened?.let { day -> shown.days.firstOrNull { it.date == day && it.playable } }
            val streaks = GameKind.entries.map { Streaks.current(it, counted, date) }
            val wonToday = GameKind.entries.map { kind ->
                counted.any { it.kind == kind && it.date == date && it.counts }
            }
            val underWay = freeUnderWay
                .filterValues { it.status == GameStatus.PLAYING && it.moves > 0 }
                .mapValues { (kind, game) ->
                    val level = game.setup.level
                    FreeUnderWayUi(
                        level,
                        game.moves,
                        if (kind ==
                            GameKind.RIDDLE
                        ) {
                            RiddleLevel.of(level).attempts
                        } else {
                            0
                        },
                    )
                }
            return HomeUiState(
                date = date,
                today = if (Dailies.has(date)) {
                    TodayUi(date, Dailies.number(date), rowsOf(date, todays, today = true))
                } else {
                    null
                },
                streaks = streaks,
                keepGoing = streaks.indices.any { streaks[it] > 0 && !wonToday[it] },
                month = shown,
                opened = openedDay?.let {
                    OpenedDayUi(it.date, checkNotNull(it.number), rowsOf(it.date, openedGames, today = false))
                },
                free = FreeUi(
                    levels = settings.levels,
                    underWay = underWay,
                    first = GameKind.entries.firstOrNull { it in underWay } ?: latestFree ?: GameKind.TARGET,
                ),
                notebook = notebook?.latest?.let { latest ->
                    NotebookCardUi(notebook.size, latest, notebook.entries.getValue(latest).standing)
                },
                slide = if (Dailies.has(date)) SlideCardUi.of(SlideDay(slides)) else null,
                lattice = LatticeCardUi.of(ladder),
            )
        }
    }
}
