package com.callbackdev.thatsthenumber.feature.game.riddle

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.Puzzles
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleRefusal
import com.callbackdev.thatsthenumber.core.model.RiddleState
import java.time.LocalDate

/**
 * The games the page's tests play: the days' own, through the real engine. 14 January 2027 is
 * daily #28 (`tools/reference/games.py`): Base hides 31 (odd, below 40, not a multiple of 3, nor
 * of 5, its digits adding up to 4, ending in 1), in five attempts; Intermediate 90 (a multiple of 3, two digits, a multiple of 9, above 80,
 * ends in 0); Advanced 924 (above 770, a multiple of 3, of 4, 24 divisors, tens 2). The first free
 * Intermediate hides 43, a prime.
 */
internal object Riddles {
    val DAY: LocalDate = LocalDate.of(2027, 1, 14)

    fun daily(level: Level, date: LocalDate = DAY): GameSetup =
        checkNotNull(Dailies.of(GameKind.RIDDLE, level, date)) { "no daily on $date" }

    fun free(level: Level, index: Long = 0): GameSetup = GameSetup(
        GameKind.RIDDLE,
        GameMode.FREE,
        level,
        null,
        null,
        Puzzles.of(GameKind.RIDDLE, level, GameMode.FREE, index),
    )

    fun start(level: Level): RiddleState = Riddle.start(daily(level))

    /** [numbers] tried, one after the other. */
    fun RiddleState.tried(vararg numbers: Int): RiddleState = numbers.fold(this) { state, x ->
        when (val play = Riddle.play(state, x)) {
            is RiddlePlay.Accepted -> play.state
            is RiddlePlay.Refused -> error("$x refused: ${play.refusal}")
        }
    }

    /** What trying [x] is refused with. */
    fun RiddleState.refusal(x: Int): RiddleRefusal =
        (Riddle.play(this, x) as? RiddlePlay.Refused)?.refusal ?: error("$x was played")
}
