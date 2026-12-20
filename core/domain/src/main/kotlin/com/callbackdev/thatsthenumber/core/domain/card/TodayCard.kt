package com.callbackdev.thatsthenumber.core.domain.card

import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DayGame
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate

/**
 * What the home-screen card «Today's numbers» says (PLANNING.md §4.18, §8): the date and its daily's
 * number, a row a game at the player's level, the two streaks. Never a number of the day: the card
 * stands on a home screen anyone can see, and the day's numbers are the same for everyone (Open 63).
 *
 * @property rows Target's, then the Riddle's.
 * @property streaks each game's streak (§4.8), by its kind.
 */
data class TodayCard(val date: LocalDate, val number: Int, val rows: List<DayRow>, val streaks: Map<GameKind, Int>) {
    fun streak(kind: GameKind): Int = streaks[kind] ?: 0
}

/** Today's card from what is kept (PLANNING.md §4.18): the start page's rows, read by one rule. */
object TodayCards {
    /**
     * The card of [date]: its rows from [todays], the date's counted games begun (any level; a row
     * reads the player's), its streaks from [counted], the counted games of the dates a streak can
     * reach. Null on a date before the first daily, which has none.
     */
    fun of(
        date: LocalDate,
        settings: UserSettings,
        todays: Collection<DayGame>,
        counted: Collection<CountedGame>,
    ): TodayCard? {
        if (!Dailies.has(date)) return null
        val rows = GameKind.entries.map { kind ->
            val level = settings.level(kind)
            val game = todays.firstOrNull {
                val setup = it.state.setup
                setup.kind == kind && setup.level == level && setup.mode == GameMode.DAILY && setup.date == date
            }
            DayRow.of(kind, level, date, game, today = true)
        }
        return TodayCard(
            date = date,
            number = Dailies.number(date),
            rows = rows,
            streaks = GameKind.entries.associateWith { Streaks.current(it, counted, date) },
        )
    }
}
