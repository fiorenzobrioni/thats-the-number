package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import java.time.LocalDate

/** A day's result in one game (PLANNING.md §4.13), in the order one level's result beats another's. */
enum class DayResult {
    WON,
    UNDER_WAY,
    LOST,

    /** Never opened, or opened with no move played. */
    NOT_PLAYED,
}

/**
 * A date's counted game of one kind at one level, as it is kept (PLANNING.md §4.8, §4.13): the game
 * that is that level's result, never a practice replay. What the streak and the calendar are
 * computed from, every time, and never stored as a count that could drift.
 *
 * @property startedOn the local date the game was begun on: its own date, or a later one when it
 *   was caught up from the archive.
 * @property moves the moves played: Target's steps on the line, the Riddle's attempts.
 */
data class CountedGame(
    val kind: GameKind,
    val level: Level,
    val date: LocalDate,
    val startedOn: LocalDate,
    val status: GameStatus,
    val moves: Int,
) {
    init {
        require(moves >= 0) { "moves are counted from none" }
    }

    /** What the level came to: a Target given up with no step is lost all the same. */
    val result: DayResult
        get() = when {
            status == GameStatus.WON -> DayResult.WON
            status == GameStatus.LOST -> DayResult.LOST
            moves > 0 -> DayResult.UNDER_WAY
            else -> DayResult.NOT_PLAYED
        }

    /** Whether the level was played: won, lost, or under way. */
    val played: Boolean get() = result != DayResult.NOT_PLAYED

    /** Begun on a later date than its own, from the archive. */
    val lateStart: Boolean get() = startedOn.isAfter(date)

    /**
     * Whether the level makes its day count for the streak (PLANNING.md §4.8): won, help or none,
     * and begun on its own date. A game begun at 23:58 and won at 00:03 counts for its day; one
     * caught up never does.
     */
    val counts: Boolean get() = status == GameStatus.WON && startedOn == date
}

/**
 * A game's result on a day, the best of its three levels (PLANNING.md §4.13; Open 38): won if any
 * level was won, then under way if any is, then lost if a level played was lost, else not played.
 *
 * @property caughtUp whether the result came from the archive, later than its day: won on levels
 *   all begun later, or, not won, with every level played begun later.
 */
data class GameDay(val kind: GameKind, val result: DayResult, val caughtUp: Boolean) {
    companion object {
        /**
         * The day of [kind] from its counted [games] of one date (games of other kinds are passed over).
         *
         * @throws IllegalArgumentException when a level has two counted games, or the games are of
         *   several dates.
         */
        fun of(kind: GameKind, games: Collection<CountedGame>): GameDay {
            val mine = games.filter { it.kind == kind }
            require(mine.map { it.date }.distinct().size <= 1) { "one date's games" }
            require(mine.map { it.level }.distinct().size == mine.size) { "a level has one counted game a day" }
            val result =
                DayResult.entries.firstOrNull { result -> mine.any { it.result == result } } ?: DayResult.NOT_PLAYED
            val caughtUp = when (result) {
                DayResult.WON -> mine.filter { it.result == DayResult.WON }.all { it.lateStart }
                DayResult.NOT_PLAYED -> false
                else -> mine.filter { it.played }.all { it.lateStart }
            }
            return GameDay(kind, result, caughtUp)
        }
    }
}

/**
 * The streak of each game (PLANNING.md §4.8; Open 24, 38): the days in a row that count, a day
 * counting when one of its levels was won on its own day.
 */
object Streaks {
    /**
     * The run of consecutive days that count, ending today or yesterday, of [kind] among the counted
     * [games] (games of the other kind are passed over).
     *
     * Today still to win (to play, opened, under way, or one level lost with another to play) leaves
     * the run ending yesterday standing; today ends it at once only when every level of the day is
     * lost. A practice replay and a free game are not counted games, and are never among [games].
     *
     * @throws IllegalArgumentException when a level of a date has two counted games.
     */
    fun current(kind: GameKind, games: Collection<CountedGame>, today: LocalDate): Int {
        val mine = games.filter { it.kind == kind }
        require(mine.map { it.date to it.level }.distinct().size == mine.size) { "a level has one counted game a day" }
        val byDate = mine.groupBy { it.date }
        fun counts(day: LocalDate): Boolean = byDate[day].orEmpty().any { it.counts }
        val todays = byDate[today].orEmpty()
        val allLost = todays.size == Level.entries.size && todays.all { it.status == GameStatus.LOST }
        if (allLost) return 0
        var day = if (counts(today)) today else today.minusDays(1)
        var run = 0
        while (counts(day)) {
            run++
            day = day.minusDays(1)
        }
        return run
    }

    /**
     * The longest run of consecutive days that count (PLANNING.md §4.8), of [kind] among the counted
     * [games], wherever it lies: running today, or ended long ago. A day caught up never counts, so
     * it never joins two runs.
     */
    fun longest(kind: GameKind, games: Collection<CountedGame>): Int {
        val days = games.filter { it.kind == kind && it.counts }.map { it.date }.toSortedSet()
        var longest = 0
        var run = 0
        var previous: LocalDate? = null
        for (day in days) {
            run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
            longest = maxOf(longest, run)
            previous = day
        }
        return longest
    }
}
