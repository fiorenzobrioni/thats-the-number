package com.callbackdev.thatsthenumber.widget

import com.callbackdev.thatsthenumber.core.domain.card.TodayCard
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import java.time.LocalDate

/** The days the card's tests draw, besides [WidgetSamples.today]. */
internal object WidgetDays {
    private fun row(kind: GameKind, level: Level, result: DayResult, moves: Int = 0, helped: Boolean = false) = DayRow(
        kind,
        level,
        result,
        moves = moves,
        attempts = if (kind ==
            GameKind.RIDDLE
        ) {
            5
        } else {
            0
        },
        helped = helped,
        today = true,
    )

    /** A long date ("Wednesday 29 September"), a three-digit day, the longest words a row says. */
    private val LongDay: LocalDate = LocalDate.of(2027, 9, 29)

    /** Every state but one at once, the widest standings, and three-digit streaks. */
    val longest = TodayCard(
        date = LongDay,
        number = Dailies.number(LongDay),
        rows = listOf(
            row(GameKind.TARGET, Level.INTERMEDIATE, DayResult.WON, moves = 4, helped = true),
            row(GameKind.RIDDLE, Level.INTERMEDIATE, DayResult.UNDER_WAY, moves = 4),
        ),
        streaks = mapOf(GameKind.TARGET to 128, GameKind.RIDDLE to 365),
    )

    /** A Target under way with many steps, a Riddle missed, one streak only. */
    val mixed = TodayCard(
        date = LongDay,
        number = Dailies.number(LongDay),
        rows = listOf(
            row(GameKind.TARGET, Level.ADVANCED, DayResult.UNDER_WAY, moves = 12),
            row(GameKind.RIDDLE, Level.BASE, DayResult.LOST, moves = 5),
        ),
        streaks = mapOf(GameKind.TARGET to 0, GameKind.RIDDLE to 14),
    )

    /** Nothing played yet today, and no streak running: the card a new player first sees. */
    val waiting = WidgetSamples.today.copy(
        rows = WidgetSamples.today.rows.map { it.copy(result = DayResult.NOT_PLAYED, moves = 0, helped = false) },
        streaks = mapOf(GameKind.TARGET to 0, GameKind.RIDDLE to 0),
    )

    /** Both found: the day done. */
    val done = WidgetSamples.today.copy(
        rows = WidgetSamples.today.rows.map { it.copy(result = DayResult.WON, moves = 3, helped = false) },
        streaks = mapOf(GameKind.TARGET to 7, GameKind.RIDDLE to 3),
    )
}
