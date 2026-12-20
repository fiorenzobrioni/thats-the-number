package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.TargetState
import java.time.LocalDate

/** A day's counted game as it is kept: the game, and the local date it was begun on. */
data class DayGame(val state: GameState, val startedOn: LocalDate)

/**
 * A game of one day at one level, as a row says it (PLANNING.md §7.11, §7.12, §8): today's card on
 * the start page and on the home screen, a day opened under the calendar. One rule for all of them.
 *
 * @property result how the level stands: the day's counted game at [level], not the best of the
 *   three, which is the calendar's mark.
 * @property moves the moves played: Target's steps, the Riddle's attempts.
 * @property attempts the Riddle's attempts at [level]; none for Target, which counts its steps.
 * @property helped a Target asked for help at least once.
 * @property caughtUp played, and begun on a later date than its own, from the archive.
 * @property today a row of today's card; a day opened is another day, or today seen from the calendar.
 */
data class DayRow(
    val kind: GameKind,
    val level: Level,
    val result: DayResult,
    val moves: Int = 0,
    val attempts: Int = 0,
    val helped: Boolean = false,
    val caughtUp: Boolean = false,
    val today: Boolean = false,
) {
    companion object {
        /**
         * [kind]'s row of [date] at [level], from its counted [game] of that date at that level, if
         * one was begun. A game opened with no move is still to play, as a Target given up with no
         * step is lost.
         */
        fun of(kind: GameKind, level: Level, date: LocalDate, game: DayGame?, today: Boolean): DayRow {
            val state = game?.state
            val result = when {
                state == null -> DayResult.NOT_PLAYED
                state.status == GameStatus.WON -> DayResult.WON
                state.status == GameStatus.LOST -> DayResult.LOST
                state.moves > 0 -> DayResult.UNDER_WAY
                else -> DayResult.NOT_PLAYED
            }
            return DayRow(
                kind = kind,
                level = level,
                result = result,
                moves = state?.moves ?: 0,
                attempts = if (kind == GameKind.RIDDLE) RiddleLevel.of(level).attempts else 0,
                helped = ((state as? TargetState)?.helps ?: 0) > 0,
                caughtUp = result != DayResult.NOT_PLAYED && game != null && game.startedOn.isAfter(date),
                today = today,
            )
        }
    }
}
