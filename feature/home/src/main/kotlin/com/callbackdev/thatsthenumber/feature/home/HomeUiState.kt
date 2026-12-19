package com.callbackdev.thatsthenumber.feature.home

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.ArchiveMonth
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Streaks
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate
import java.time.YearMonth

/**
 * A script's game of one day, as a row draws it (PLANNING.md §7.12, §7.13): today's card, or a day
 * opened under the calendar.
 *
 * @property setup the day's number as the daily gives it: its script, its tiles, its attempts and,
 *   in Digits, its family. What the row says of it is what the game page says before a row.
 * @property used the rows played.
 * @property caughtUp begun on a later date than its own, from the archive.
 * @property today a row of today, whose game not yet played is "to play"; another day's is "not
 *   played".
 */
data class DayRowUi(
    val setup: GameSetup,
    val result: DayResult,
    val used: Int,
    val caughtUp: Boolean,
    val today: Boolean,
) {
    val script: Script get() = setup.script

    /** What a touch does to the day's game, in words: play it, take it up, or see how it went. */
    val action: DayAction
        get() = when (result) {
            DayResult.NOT_PLAYED -> DayAction.PLAY
            DayResult.UNDER_WAY -> DayAction.TAKE_UP
            DayResult.FOUND, DayResult.MISSED -> DayAction.SEE
        }
}

/** What a day's row opens (PLANNING.md §7.13): a game to play, one to take up, one over to see. */
enum class DayAction { PLAY, TAKE_UP, SEE }

/**
 * Today's card (PLANNING.md §7.12): the day's number (#n), its three rows, and whether Hard holds
 * for one of them ([hard]: the setting is on and a number of today is not yet begun).
 */
data class TodayUi(val date: LocalDate, val number: Int, val rows: List<DayRowUi>, val hard: Boolean) {
    /**
     * The thing to do today, the card's one button: the first script in the rows' order with a
     * game under way, else the first still to play; none once the three are over.
     */
    val next: DayRowUi?
        get() = rows.firstOrNull { it.result == DayResult.UNDER_WAY }
            ?: rows.firstOrNull { it.result == DayResult.NOT_PLAYED }
}

/** A day opened under the calendar (PLANNING.md §7.13): its date, its number and its three rows. */
data class OpenedDayUi(val date: LocalDate, val number: Int, val rows: List<DayRowUi>)

/** A free game of a script under way, with a row played (PLANNING.md §4.14): its level and how far it went. */
data class FreeUnderWayUi(val level: Level, val used: Int, val attempts: Int)

/**
 * Free play (PLANNING.md §7.12): each script's level as it is set, the free games under way with a
 * row, the script shown first, and whether Hard holds for the next number ([hard]).
 *
 * A free game begun and never tried is not shown as under way: "Play a number" draws it again, the
 * same number at the same level ([com.callbackdev.thatsthenumber.core.data.GameRepository.newFreeGame]).
 */
data class FreeUi(
    val levels: Map<Script, Level>,
    val underWay: Map<Script, FreeUnderWayUi>,
    val first: Script,
    val hard: Boolean,
) {
    fun level(script: Script): Level = levels[script] ?: Level.INTERMEDIATE
}

/**
 * The start page, from what is kept and the settings (PLANNING.md §7.12, §7.13): drawn from this one
 * state, so a test draws any moment of it without a database.
 *
 * @property date today, as the phone says it.
 * @property today today's card; null on a date before the first daily, which has none.
 * @property streaks each script's streak (§4.8), Factors, Digits and Numerals in this order.
 * @property month the calendar's month.
 * @property opened the day opened under the month, if one is.
 */
data class HomeUiState(
    val date: LocalDate,
    val today: TodayUi?,
    val streaks: List<Int>,
    val month: ArchiveMonth,
    val opened: OpenedDayUi?,
    val free: FreeUi,
    val hard: Boolean,
) {
    /** Whether a streak runs. */
    val streakRunning: Boolean get() = streaks.any { it > 0 }

    /** A streak runs and today's number of its script is not found yet: the foot says to keep it going. */
    val keepGoing: Boolean
        get() = Script.entries.indices.any { i ->
            streaks[i] > 0 && today?.rows?.getOrNull(i)?.result != DayResult.FOUND
        }

    companion object {
        /**
         * The page on [date]: [counted] is every script's counted games from the first daily to
         * [date] (the calendar's months and the streaks are read from it); [month] the month turned
         * to, today's when null; [opened] the day opened, kept only when it is a playable day of the
         * month shown; [freeUnderWay] the free games under way by their script.
         */
        fun of(
            date: LocalDate,
            counted: Collection<CountedGame>,
            settings: UserSettings,
            freeUnderWay: Map<Script, GameState> = emptyMap(),
            latestFree: Script? = null,
            month: YearMonth? = null,
            opened: LocalDate? = null,
        ): HomeUiState {
            val byDay = counted.associateBy { it.script to it.date }
            fun rowsOf(day: LocalDate): List<DayRowUi> = Dailies.on(day).map { setup ->
                val game = byDay[setup.script to day]
                DayRowUi(
                    setup = setup,
                    result = game?.result ?: DayResult.NOT_PLAYED,
                    used = game?.attemptsUsed ?: 0,
                    caughtUp = game?.caughtUp ?: false,
                    today = day == date,
                )
            }
            val today = if (Dailies.has(date)) {
                val rows = rowsOf(date)
                TodayUi(
                    date = date,
                    number = Dailies.number(date),
                    rows = rows,
                    hard = settings.hard && rows.any { it.result == DayResult.NOT_PLAYED },
                )
            } else {
                null
            }
            val shown = ArchiveMonth.of(month ?: ArchiveMonth.last(date), counted, date)
            val openedDay = opened?.let { day -> shown.days.firstOrNull { it.date == day && it.playable } }
            val underWay = freeUnderWay
                .filterValues { it.status == GameStatus.PLAYING && it.rows.isNotEmpty() }
                .mapValues { (_, game) -> FreeUnderWayUi(game.setup.level, game.attemptsUsed, game.setup.attempts) }
            return HomeUiState(
                date = date,
                today = today,
                streaks = Script.entries.map { Streaks.current(it, counted, date) },
                month = shown,
                opened = openedDay?.let { OpenedDayUi(it.date, checkNotNull(it.number), rowsOf(it.date)) },
                free = FreeUi(
                    levels = settings.levels,
                    underWay = underWay,
                    first = Script.entries.firstOrNull { it in underWay } ?: latestFree ?: Script.FACTORS,
                    hard = settings.hard,
                ),
                hard = settings.hard,
            )
        }
    }
}
