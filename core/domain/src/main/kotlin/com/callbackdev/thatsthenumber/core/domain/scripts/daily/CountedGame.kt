package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate

/** A day's result in one script (PLANNING.md §4.15): what its counted game came to. */
enum class DayResult {
    FOUND,
    MISSED,
    UNDER_WAY,

    /** Never opened, or opened with no row played. */
    NOT_PLAYED,
}

/**
 * A date's counted game of one script, as it is kept (PLANNING.md §4.8, §4.15): the game that is
 * the day's result, never a practice replay. What the streak and the calendar are computed from,
 * every time, and never stored as a count that could drift.
 *
 * @property date the daily's date, the day the game is the result of.
 * @property startedOn the local date the game was begun on: its own date, or a later one when it
 *   was caught up from the archive.
 * @property attemptsUsed the rows played.
 */
data class CountedGame(
    val script: Script,
    val date: LocalDate,
    val startedOn: LocalDate,
    val status: GameStatus,
    val attemptsUsed: Int,
) {
    init {
        require(attemptsUsed >= 0) { "rows are counted from none" }
        require(attemptsUsed > 0 || !status.finished) { "a game over has a row" }
    }

    val result: DayResult
        get() = when {
            status == GameStatus.WON -> DayResult.FOUND
            status == GameStatus.LOST -> DayResult.MISSED
            attemptsUsed > 0 -> DayResult.UNDER_WAY
            else -> DayResult.NOT_PLAYED
        }

    /** Begun on a later date than its own, from the archive; a game not played has nothing to catch up. */
    val caughtUp: Boolean get() = startedOn.isAfter(date) && result != DayResult.NOT_PLAYED

    /**
     * Whether the day counts for the streak (PLANNING.md §4.8): found, and begun on its own date. A
     * game begun at 23:58 and found at 00:03 counts for its day; one caught up never does.
     */
    val counts: Boolean get() = status == GameStatus.WON && startedOn == date
}
