package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate

/**
 * The streak of each script (PLANNING.md §4.8): the days in a row whose number was found on its own
 * day. Computed every time from the counted games; the longest streak and the statistics are Phase
 * 3's.
 */
object Streaks {
    /**
     * The run of consecutive days that count (found, and begun on their own date), ending today or
     * yesterday, of [script] among the counted games in [days] (games of other scripts are passed
     * over).
     *
     * Today's number still to play, opened or under way leaves the run ending yesterday standing;
     * today's number missed ends it at once, not at midnight. A practice replay and a free game are
     * not counted games, and are never among [days]; a game in Hard counts as any other.
     *
     * @throws IllegalArgumentException when a script has two counted games of one date.
     */
    fun current(script: Script, days: Collection<CountedGame>, today: LocalDate): Int {
        val games = days.filter { it.script == script }
        val byDate = games.associateBy { it.date }
        require(byDate.size == games.size) { "a date has one counted game of $script" }
        val todays = byDate[today]
        if (todays?.status == GameStatus.LOST) return 0
        var day = if (todays?.counts == true) today else today.minusDays(1)
        var run = 0
        while (byDate[day]?.counts == true) {
            run++
            day = day.minusDays(1)
        }
        return run
    }
}
